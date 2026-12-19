package za.co.digitalfreedom.tvhome;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.SystemClock;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

final class MediaMenu {
    private final CoverLoader covers = new CoverLoader();
    private static final int HISTORY_LIMIT = 12;
    private static final long CACHE_MS = 30 * 60_000L;
    private final WelcomeActivity activity;
    private final AppLibrary library;
    private final SharedPreferences history;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private ProgramCatalog catalog;
    private long loadedAt;
    private Consumer<ProgramCatalog> pending;
    private int generation;

    MediaMenu(WelcomeActivity activity, AppLibrary library) {
        this.activity = activity;
        this.library = library;
        history = activity.getSharedPreferences("opened_titles", Context.MODE_PRIVATE);
    }

    void close() {
        pending = null;
        worker.shutdownNow();
        covers.close();
    }

    void browse(boolean series) {
        load(data -> showResults(series ? "New TV shows" : "New movies", data.releases(series), () -> browse(series)));
    }

    void search() {
        GlassMenu panel = new GlassMenu(activity, "Search");
        panel.input("Title or app", "Search", query -> {
            String term = query.toLowerCase(Locale.ROOT);
            load(data -> {
                List<Program> matches = new ArrayList<>();
                for (Program item : data.programs) {
                    if (item.title.toLowerCase(Locale.ROOT).contains(term)) matches.add(item);
                }
                GlassMenu apps = new GlassMenu(activity, query);
                for (String id : library.visible()) {
                    if (library.label(id).toLowerCase(Locale.ROOT).contains(term)) {
                        apps.action(library.label(id), () -> activity.openApp(id, null));
                    }
                }
                apps.action("Movies and TV shows  ·  " + matches.size(),
                        () -> showResults(query, matches, this::search));
                apps.action("Search again", this::search);
                activity.showPanel(apps);
            });
        });
        activity.showPanel(panel);
    }

    private void load(Consumer<ProgramCatalog> ready) {
        if (catalog != null && SystemClock.elapsedRealtime() - loadedAt < CACHE_MS) {
            ready.accept(catalog);
            return;
        }
        List<String> providers = new ArrayList<>(library.visible());
        GlassMenu wait = new GlassMenu(activity, "Loading titles");
        wait.note("Directly from Netflix, Prime Video, Disney+ and Apple TV");
        wait.action("Back", () -> {});
        activity.showPanel(wait);
        boolean loading = pending != null;
        pending = data -> {
            if (wait.isShowing()) ready.accept(data);
        };
        if (loading) return;
        int request = generation;
        worker.execute(() -> {
            ProgramCatalog data = ProgramCatalog.load(providers);
            activity.runOnUiThread(() -> {
                if (activity.isDestroyed() || activity.isFinishing() || generation != request) return;
                catalog = data;
                loadedAt = SystemClock.elapsedRealtime();
                Consumer<ProgramCatalog> callback = pending;
                pending = null;
                if (callback != null) callback.accept(data);
            });
        });
    }

    void invalidate() {
        generation++;
        pending = null;
        catalog = null;
    }

    private void showResults(String heading, List<Program> titles, Runnable refresh) {
        String missing = catalog == null || catalog.missing.isEmpty() ? ""
                : "No results from " + String.join(", ", catalog.missing);
        Runnable reload = () -> {
            invalidate();
            refresh.run();
        };
        if (titles.isEmpty()) {
            GlassMenu panel = new GlassMenu(activity, heading);
            panel.note("No matching titles in the local catalog.");
            if (!missing.isEmpty()) panel.note(missing);
            panel.action("Refresh", reload);
            panel.action("Back", () -> {});
            activity.showPanel(panel);
            return;
        }
        activity.showPanel(new CoverBrowser(activity, heading, titles, missing, covers, this::play, reload));
    }

    private void play(Program program) {
        String link = program.playbackUrl();
        if (!activity.openApp(program.source.app, Uri.parse(link))) return;
        String entry = program.source.name() + "|" + Uri.encode(program.title) + "|" + Uri.encode(link);
        List<String> entries = entries();
        entries.remove(entry);
        entries.add(0, entry);
        history.edit().putString("titles", String.join("\n", entries.subList(0,
                Math.min(HISTORY_LIMIT, entries.size())))).apply();
    }

    private List<String> entries() {
        List<String> entries = new ArrayList<>();
        for (String entry : history.getString("titles", "").split("\n")) {
            if (!entry.isEmpty()) entries.add(entry);
        }
        return entries;
    }

    void resume() {
        GlassMenu panel = new GlassMenu(activity, "Continue watching");
        panel.note("Titles opened here. Each streaming app manages your playback position.");
        List<String> visible = library.visible();
        for (String entry : entries()) {
            String[] fields = entry.split("[|]", 3);
            if (fields.length != 3) continue;
            Program.Source source;
            try {
                source = Program.Source.valueOf(fields[0]);
            } catch (IllegalArgumentException obsoleteProvider) {
                continue;
            }
            if (visible.contains(source.app)) {
                panel.action(source.label + "  ·  " + Uri.decode(fields[1]),
                        () -> activity.openApp(source.app, Uri.parse(Uri.decode(fields[2]))));
            }
        }
        panel.action("Clear history", () -> {
            history.edit().remove("titles").apply();
            Toast.makeText(activity, "History cleared", Toast.LENGTH_SHORT).show();
        });
        panel.action("Back", () -> {});
        activity.showPanel(panel);
    }
}
