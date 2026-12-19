package za.co.digitalfreedom.tvhome;

import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.net.Uri;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class WelcomeActivity extends Activity {
    private static final int COLUMNS = 6;
    private static final int ROW_HEIGHT = 109;
    private static final int IDLE_MS = 60_000;
    private final Runnable idle = this::showArtwork;
    private final List<View> tiles = new ArrayList<>();
    private FrameLayout root, menu;
    private LinearLayout rows, settings;
    private ImageView artwork, mist;
    private Bitmap backdrop;
    private float scale;
    private int selected;
    private int movingFrom = -1;
    private TextView hint;
    private AppLibrary library;
    private Dialog dialog;
    private MediaMenu media;
    private HomeOptions options;
    private boolean refreshApps = true;
    private int openingKey = KeyEvent.KEYCODE_UNKNOWN;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        scale = Math.min(getResources().getDisplayMetrics().widthPixels / 960f,
                getResources().getDisplayMetrics().heightPixels / 540f);
        options = new HomeOptions(this);
        library = new AppLibrary(this);
        media = new MediaMenu(this, library);
        root = new FrameLayout(this);
        artwork = new ImageView(this);
        artwork.setScaleType(ImageView.ScaleType.CENTER_CROP);
        artwork.setImageResource(R.drawable.welcome);
        artwork.setContentDescription(getString(R.string.app_name));
        root.addView(artwork);
        menu = new FrameLayout(this);
        menu.setVisibility(View.GONE);
        root.addView(menu);
        setContentView(root);
    }

    private int px(float value) { return Math.round(value * scale); }

    private FrameLayout.LayoutParams place(int width, int height, int top) {
        FrameLayout.LayoutParams layout = new FrameLayout.LayoutParams(px(width), px(height),
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        layout.topMargin = px(top);
        return layout;
    }

    Bitmap backdrop() {
        if (backdrop == null) {
            backdrop = Bitmap.createBitmap(32, 18, Bitmap.Config.ARGB_8888);
            Drawable wallpaper = getDrawable(R.drawable.welcome).mutate();
            wallpaper.setBounds(0, 0, 32, 18);
            wallpaper.draw(new Canvas(backdrop));
        }
        return backdrop;
    }

    private void createMenu() {
        mist = new ImageView(this);
        mist.setImageBitmap(backdrop());
        mist.setScaleType(ImageView.ScaleType.CENTER_CROP);
        mist.setColorFilter(0xa0081122);
        menu.addView(mist);
        View shade = new View(this);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x40050a1c, 0x00050a1c, 0x00050a1c, 0x00050a1c, 0xff070c17}));
        menu.addView(shade);
        rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setClipChildren(false);
        menu.addView(rows, place(900, 1, 0));
        settings = new LinearLayout(this);
        settings.setOrientation(LinearLayout.VERTICAL);
        settings.setGravity(Gravity.CENTER);
        settings.setBackground(new GlassPanel(px(32), false));
        settings.setVisibility(View.GONE);
        addSettings();
        int panelHeight = settings.getChildCount() * 56 + 34;
        menu.addView(settings, place(408, panelHeight, (540 - panelHeight) / 2));
        FrameLayout.LayoutParams start = place(222, 34, 25);
        start.gravity = Gravity.START | Gravity.TOP;
        start.setMarginStart(px(28));
        menu.addView(dateClock(), start);
        hint = new TextView(this);
        hint.setBackground(new GlassPanel(px(18), false));
        hint.setTextColor(Color.WHITE);
        hint.setTextSize(0, px(16));
        hint.setGravity(Gravity.CENTER);
        hint.setVisibility(View.GONE);
        FrameLayout.LayoutParams guide = place(646, 36, 24);
        guide.gravity = Gravity.END | Gravity.TOP;
        guide.setMarginEnd(px(28));
        menu.addView(hint, guide);
    }

    TextClock dateClock() {
        TextClock clock = new TextClock(this);
        clock.setFormat12Hour("EEE, MMM d  ·  h:mm a");
        clock.setFormat24Hour("EEE, MMM d  ·  HH:mm");
        clock.setBackground(new GlassPanel(px(18), false));
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(0, px(15));
        clock.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        clock.setGravity(Gravity.CENTER);
        return clock;
    }

    private Drawable icon(String id) {
        ResolveInfo info = library.app(id);
        Drawable art = info.activityInfo.loadBanner(getPackageManager());
        return art != null ? art : info.loadIcon(getPackageManager());
    }

    private Drawable folderArt(String id) {
        Bitmap bitmap = Bitmap.createBitmap(300, 180, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(0xff344b65);
        List<String> members = library.members(id);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0x35ffffff);
        for (int i = 0; i < 4; i++) {
            int x = 22 + (i % 2) * 132, y = 12 + (i / 2) * 80;
            canvas.drawRoundRect(x, y, x + 124, y + 74, 12, 12, paint);
            if (i < members.size()) {
                Drawable art = icon(members.get(i));
                int inset = art.getIntrinsicWidth() <= art.getIntrinsicHeight() ? 28 : 5;
                art.setBounds(x + inset, y + 4, x + 124 - inset, y + 70);
                art.draw(canvas);
            }
        }
        return new BitmapDrawable(getResources(), bitmap);
    }

    boolean openApp(String id, Uri title) {
        Intent intent = title == null ? null : new Intent(Intent.ACTION_VIEW, title).setPackage(id);
        if (intent == null || intent.resolveActivity(getPackageManager()) == null) {
            if (title != null) Toast.makeText(this, "Select the title in the app", Toast.LENGTH_SHORT).show();
            intent = getPackageManager().getLeanbackLaunchIntentForPackage(id);
            if (intent == null) intent = getPackageManager().getLaunchIntentForPackage(id);
        }
        if (!launch(intent)) return false;
        library.opened(id);
        return title != null && title.equals(intent.getData());
    }

    void showPanel(Dialog panel) {
        if (isFinishing() || isDestroyed()) return;
        if (dialog != null) dialog.dismiss();
        dialog = panel;
        root.removeCallbacks(idle);
        panel.setOnDismissListener(ignored -> {
            if (dialog == panel) {
                dialog = null;
                resetIdle();
            }
        });
        panel.show();
    }

    private void openHub() {
        GlassMenu panel = new GlassMenu(this, getString(R.string.app_name));
        panel.action(R.drawable.menu_movies, "New movies", () -> media.browse(false));
        panel.action(R.drawable.menu_shows, "New TV shows", () -> media.browse(true));
        panel.action(R.drawable.menu_search, "Search", media::search);
        panel.action(R.drawable.menu_resume, "Continue watching", media::resume);
        panel.action(R.drawable.menu_recent, "Recent apps", () -> appList("Recent apps", library.recent(), false));
        panel.action(R.drawable.menu_apps, "Apps and folders", this::manageApps);
        panel.action(R.drawable.menu_sleep, "Sleep settings", () -> launch(new Intent().setClassName(
                "com.amazon.tv.settings.v2", "com.amazon.tv.settings.v2.tv.device.DeviceActivity")));
        panel.action(R.drawable.menu_controls, "Settings", this::showSettings);
        showPanel(panel);
    }

    private void manageApps() {
        GlassMenu panel = new GlassMenu(this, "Apps and folders");
        panel.note("Hold Select on a tile and use the arrows to move it.");
        panel.action("Hidden apps", () -> appList("Restore hidden apps", library.hiddenApps(), true));
        for (String id : library.visible()) {
            String folder = library.folder(id);
            panel.action(library.label(id) + (folder == null ? "" : "  ·  " + folder), () -> manageApp(id));
        }
        showPanel(panel);
    }

    private void openFolder(String id) {
        appList(library.label(id), library.members(id), false);
    }

    private void appList(String title, List<String> ids, boolean restore) {
        GlassMenu panel = new GlassMenu(this, title);
        if (ids.isEmpty()) panel.note("No apps yet");
        for (String id : ids) {
            panel.action(library.label(id), () -> {
                if (restore) {
                    library.setHidden(id, false);
                    refreshMenu();
                } else openApp(id, null);
            });
        }
        panel.action("Back", () -> {});
        showPanel(panel);
    }

    private void manageApp(String id) {
        GlassMenu panel = new GlassMenu(this, library.label(id));
        panel.action("New folder", () -> {
            GlassMenu creator = new GlassMenu(this, "New folder");
            creator.input("Folder name", "Create", name -> assign(id, name.replace(',', ' ' ).trim()));
            showPanel(creator);
        });
        if (library.folder(id) != null) panel.action("Remove from folder", () -> assign(id, null));
        java.util.Set<String> folders = new java.util.LinkedHashSet<>();
        for (String app : library.visible()) {
            String folder = library.folder(app);
            if (folder != null && !folder.equals(library.folder(id)) && folders.add(folder)) {
                panel.action("Move to folder  ·  " + folder, () -> assign(id, folder));
            }
        }
        panel.action("Hide", () -> {
            library.setHidden(id, true);
            refreshMenu();
        });
        showPanel(panel);
    }

    private void assign(String id, String folder) {
        if (folder != null && folder.isEmpty()) return;
        library.assign(id, folder);
        refreshMenu();
    }

    private void refreshMenu() {
        media.invalidate();
        menu.setVisibility(View.GONE);
        refreshApps = true;
        openMenu();
    }

    private void rebuildTiles() {
        tiles.clear();
        rows.removeAllViews();
        for (String id : library.refresh()) {
            boolean folder = id.startsWith("#");
            Drawable art = folder ? folderArt(id) : icon(id);
            AppTile tile = new AppTile(this, art, library.label(id));
            tile.setTag(id);
            tile.setOnClickListener(v -> {
                if (movingFrom >= 0) finishMove(true);
                else if (folder) openFolder(id);
                else openApp(id, null);
            });
            tile.setOnLongClickListener(v -> {
                if (movingFrom < 0 && v.hasFocus()) {
                    movingFrom = selected;
                    v.setActivated(true);
                    positionRows(selected);
                }
                return true;
            });
            addTile(tile);
        }
        AppTile gear = new AppTile(this, getDrawable(R.drawable.settings), "Settings");
        gear.setOnClickListener(v -> showSettings());
        addTile(gear);
        rows.getLayoutParams().height = rows.getChildCount() * px(ROW_HEIGHT);
        rows.requestLayout();
    }

    private void addTile(View tile) {
        if (tiles.size() % COLUMNS == 0) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setClipChildren(false);
            row.setClipToPadding(false);
            if (tiles.isEmpty()) row.setBackground(new GlassPanel(px(29), false));
            row.setPadding(px(18), 0, px(18), 0);
            rows.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, px(ROW_HEIGHT)));
        }
        LinearLayout row = (LinearLayout) rows.getChildAt(rows.getChildCount() - 1);
        LinearLayout.LayoutParams cell = new LinearLayout.LayoutParams(px(124), px(74));
        cell.setMargins(px(10), 0, px(10), 0);

        tile.setOnFocusChangeListener((v, focused) -> {
            float zoom = focused ? 1.18f : 1f;
            v.animate().scaleX(zoom).scaleY(zoom).translationZ(focused ? px(12) : 0)
                    .setDuration(150).start();
            v.invalidate();
            if (focused) positionRows(tiles.indexOf(v));
        });
        row.addView(tile, cell);
        tiles.add(tile);
    }

    private void positionRows(int index) {
        int row = index / COLUMNS;
        selected = index;
        boolean editing = movingFrom >= 0;
        String id = (String) tiles.get(index).getTag();
        boolean folder = id != null && id.startsWith("#");
        hint.setVisibility(editing || folder ? View.VISIBLE : View.GONE);
        hint.setText(editing ? "Arrows  ·  Move     Select  ·  Save     ☰  ·  Options     Back  ·  Cancel"
                : folder ? library.label(id) : "");
        boolean shelf = row == 0 && !editing;
        float offset = shelf ? root.getHeight() - px(138)
                : px(78 - Math.max(0, row - 3) * ROW_HEIGHT);
        rows.animate().translationY(offset).setDuration(270).start();
        mist.animate().alpha(shelf ? 0f : 1f).setDuration(230).start();
    }

    private void openMenu() {
        if (rows == null) createMenu();
        if (refreshApps) {
            rebuildTiles();
            refreshApps = false;
        }
        settings.setVisibility(View.GONE);
        rows.setVisibility(View.VISIBLE);
        rows.setTranslationY(root.getHeight() - px(138));
        mist.setAlpha(0f);
        artwork.animate().translationY(-px(60)).setDuration(220).start();
        menu.setVisibility(View.VISIBLE);
        tiles.get(0).requestFocus();
        menu.setAlpha(0f);
        menu.animate().alpha(1f).setDuration(180).start();
        resetIdle();
    }

    private void showSettings() {
        rows.setVisibility(View.GONE);
        settings.setVisibility(View.VISIBLE);
        mist.animate().alpha(1f).setDuration(150).start();
        settings.getChildAt(settings.getChildCount() - 1).requestFocus();
    }

    private void addSettings() {
        addAction(homeChoice(), v -> {
            options.toggleRedirect();
            ((TextView) v).setText(homeChoice());
        });
        addAction(bootChoice(), v -> {
            options.toggleBoot();
            ((TextView) v).setText(bootChoice());
        });
        for (Map.Entry<String, String> link : TvCatalog.settings().entrySet()) {
            Intent intent = new Intent(link.getValue());
            ResolveInfo target = getPackageManager().resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);
            if (target == null || !target.activityInfo.exported) continue;
            String permission = target.activityInfo.permission;
            if (permission == null || checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) {
                addAction(link.getKey(), v -> launch(intent));
            }
        }
        addAction("Back to apps", v -> closeSettings());
    }

    private String homeChoice() {
        return options.redirect() ? "Home button  ·  TV Home" : "Home button  ·  Amazon";
    }

    private String bootChoice() {
        return options.boot() ? "Show at startup  ·  On" : "Show at startup  ·  Off";
    }

    private void addAction(String title, View.OnClickListener onClick) {
        TextView action = new TextView(this);
        action.setText(title);
        action.setGravity(Gravity.CENTER);
        action.setTextSize(0, px(18));
        action.setFocusable(true);
        action.setTextColor(Color.WHITE);
        action.setBackground(new GlassPanel(px(18), false));
        action.setOnFocusChangeListener((v, focused) -> {
            action.setTextColor(focused ? 0xff081732 : Color.WHITE);
            action.setBackground(new GlassPanel(px(18), focused));
        });
        action.setOnClickListener(onClick);
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(px(366), px(46));
        layout.setMargins(0, px(5), 0, px(5));
        settings.addView(action, layout);
    }

    private void closeSettings() {
        settings.setVisibility(View.GONE);
        rows.setVisibility(View.VISIBLE);
        tiles.get(selected).requestFocus();
    }

    private boolean launch(Intent intent) {
        if (intent != null) {
            try {
                startActivity(intent);
                return true;
            } catch (ActivityNotFoundException | SecurityException unavailable) {
                android.util.Log.w("Welcome", "TV activity unavailable", unavailable);
            }
        }
        Toast.makeText(this, "App unavailable", Toast.LENGTH_SHORT).show();
        return false;
    }

    private void showArtwork() {
        if (dialog != null) dialog.dismiss();
        if (movingFrom >= 0) finishMove(false);
        artwork.animate().translationY(0).setDuration(220).start();
        menu.setVisibility(View.GONE);
        root.removeCallbacks(idle);
    }

    private void resetIdle() {
        root.removeCallbacks(idle);
        if (dialog == null && menu.getVisibility() == View.VISIBLE) root.postDelayed(idle, IDLE_MS);
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        showArtwork();
    }

    @Override protected void onPause() {
        if (movingFrom >= 0) finishMove(false);
        root.removeCallbacks(idle);
        refreshApps = true;
        openingKey = KeyEvent.KEYCODE_UNKNOWN;
        super.onPause();
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) root.postOnAnimation(HomeService::welcomeVisible);
    }

    @Override protected void onDestroy() {
        media.close();
        if (dialog != null) dialog.dismiss();
        super.onDestroy();
    }

    @Override protected void onResume() {
        super.onResume();
        resetIdle();
    }

    private void move(int key) {
        int next = selected;
        int limit = tiles.size() - (movingFrom >= 0 ? 1 : 0);
        switch (key) {
            case KeyEvent.KEYCODE_DPAD_LEFT:
                if (selected % COLUMNS != 0) next--;
                break;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                if (selected % COLUMNS != COLUMNS - 1 && selected + 1 < limit) next++;
                break;
            case KeyEvent.KEYCODE_DPAD_UP:
                if (selected < COLUMNS) {
                    if (movingFrom < 0) showArtwork();
                    return;
                }
                next -= COLUMNS;
                break;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                next = AppOrder.down(selected, COLUMNS, limit);
                break;
        }
        if (movingFrom >= 0 && next != selected) moveTile(next);
        else tiles.get(next).requestFocus();
    }

    private void moveTile(int target) {
        AppOrder.move(tiles, selected, target);
        rows.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        for (int i = 0; i < rows.getChildCount(); i++) {
            ((LinearLayout) rows.getChildAt(i)).removeAllViews();
        }
        for (int i = 0; i < tiles.size(); i++) {
            ((LinearLayout) rows.getChildAt(i / COLUMNS)).addView(tiles.get(i));
        }
        rows.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
        tiles.get(target).requestFocus();
    }

    private void finishMove(boolean save) {
        tiles.get(selected).setActivated(false);
        if (save) {
            List<String> order = new ArrayList<>();
            for (View tile : tiles) if (tile.getTag() != null) order.add((String) tile.getTag());
            library.save(order);
        } else if (selected != movingFrom) {
            moveTile(movingFrom);
        }
        movingFrom = -1;
        positionRows(selected);
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        int key = event.getKeyCode();
        boolean confirm = key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER;
        boolean arrow = key >= KeyEvent.KEYCODE_DPAD_UP && key <= KeyEvent.KEYCODE_DPAD_RIGHT;
        if (key == openingKey && event.getRepeatCount() > 0) return true;
        if (key == openingKey && event.getAction() == KeyEvent.ACTION_UP) {
            openingKey = KeyEvent.KEYCODE_UNKNOWN;
            return true;
        }
        if (key == KeyEvent.KEYCODE_MENU) {
            if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                if (menu.getVisibility() != View.VISIBLE) openMenu();
                if (settings.getVisibility() == View.VISIBLE) closeSettings();
                else if (movingFrom >= 0) {
                    String id = (String) tiles.get(selected).getTag();
                    finishMove(false);
                    if (id.startsWith("#")) openFolder(id);
                    else manageApp(id);
                } else openHub();
                resetIdle();
            }
            return true;
        }
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            resetIdle();
            if (menu.getVisibility() != View.VISIBLE && (confirm || arrow)) {
                openingKey = key;
                openMenu();
                return true;
            }
            if (key == KeyEvent.KEYCODE_BACK) {
                if (event.getRepeatCount() > 0) return true;
                if (movingFrom >= 0) finishMove(false);
                else if (menu.getVisibility() != View.VISIBLE && !options.redirect()) finish();
                else if (menu.getVisibility() == View.VISIBLE && settings.getVisibility() == View.VISIBLE) closeSettings();
                else if (menu.getVisibility() == View.VISIBLE && selected >= COLUMNS) tiles.get(selected % COLUMNS).requestFocus();
                else showArtwork();
                return true;
            }
            if (confirm && event.isLongPress() && rows.getVisibility() == View.VISIBLE) {
                View tile = tiles.get(selected);
                if (tile.isLongClickable()) {
                    tile.cancelLongPress();
                    tile.setPressed(false);
                    tile.performLongClick();
                    openingKey = key;
                    return true;
                }
            }
            if (arrow && rows.getVisibility() == View.VISIBLE) {
                move(key);
                return true;
            }
        }
        if (key == KeyEvent.KEYCODE_BACK) return true;
        return super.dispatchKeyEvent(event);
    }
}
