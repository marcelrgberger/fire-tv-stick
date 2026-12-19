package za.co.digitalfreedom.tvhome;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import javax.net.ssl.HttpsURLConnection;

final class ProgramCatalog {
    private static final int PAGE_LIMIT = 3_000_000;
    private static final int TIMEOUT_MS = 6500;
    private static final int DISNEY_DETAIL_LIMIT = 8;
    final List<Program> programs = new ArrayList<>();
    final Set<String> missing = new LinkedHashSet<>();

    List<Program> releases(boolean series) {
        Map<Program.Source, List<Program>> bySource = new EnumMap<>(Program.Source.class);
        int longest = 0;
        for (Program item : programs) {
            if (!item.fresh || !Boolean.valueOf(series).equals(item.series)) continue;
            List<Program> group = bySource.computeIfAbsent(item.source, key -> new ArrayList<>());
            group.add(item);
            longest = Math.max(longest, group.size());
        }
        List<Program> result = new ArrayList<>();
        for (int i = 0; i < longest; i++) {
            for (List<Program> group : bySource.values()) if (i < group.size()) result.add(group.get(i));
        }
        return result;
    }

    static ProgramCatalog load(List<String> installed) {
        ProgramCatalog catalog = new ProgramCatalog();
        for (Program.Source source : Program.Source.values()) {
            if (Thread.currentThread().isInterrupted()) break;
            if (!installed.contains(source.app)) continue;
            try {
                List<Program> entries = Program.parse(source, read(source.page));
                if (entries.isEmpty()) catalog.missing.add(source.label);
                int resolved = 0;
                for (Program entry : entries) {
                    if (entry.series == null && resolved++ < DISNEY_DETAIL_LIMIT) {
                        catalog.programs.add(classifyDisney(entry));
                    } else {
                        catalog.programs.add(entry);
                    }
                }
            } catch (IOException | RuntimeException error) {
                catalog.missing.add(source.label);
            }
        }
        return catalog;
    }

    private static Program classifyDisney(Program entry) {
        try {
            Boolean series = Program.disneyType(read(entry.url));
            return new Program(entry.source, entry.title, entry.url, entry.fresh, series, entry.cover);
        } catch (IOException unavailable) {
            return entry;
        }
    }

    private static String read(String address) throws IOException {
        if (Thread.currentThread().isInterrupted()) throw new IOException("Cancelled");
        HttpsURLConnection connection = (HttpsURLConnection) new URL(address).openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("Accept-Language", "de-DE,de;q=0.9");
        try {
            int status = connection.getResponseCode();
            if (status == 302 && (address.equals(Program.Source.NETFLIX_FILMS.page)
                    || address.equals(Program.Source.NETFLIX_SERIES.page))) {
                String regional = address.replace("/de/browse/", "/browse/") + "?locale=it-IT";
                if (regional.equals(connection.getHeaderField("Location"))) {
                    return read(address.replace("/de/browse/", "/it/browse/"));
                }
            }
            if (status != 200) throw new IOException("Provider unavailable");
            try (InputStreamReader input = new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)) {
                StringBuilder page = new StringBuilder();
                char[] buffer = new char[8192];
                int size;
                while ((size = input.read(buffer)) != -1) {
                    if (Thread.currentThread().isInterrupted()) throw new IOException("Cancelled");
                    if (page.length() + size > PAGE_LIMIT) throw new IOException("Page too large");
                    page.append(buffer, 0, size);
                    if (page.indexOf("</main>", Math.max(0, page.length() - size - 6)) >= 0) break;
                }
                return page.toString();
            }
        } finally {
            connection.disconnect();
        }
    }
}
