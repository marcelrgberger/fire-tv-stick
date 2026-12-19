package za.co.digitalfreedom.tvhome;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;
import java.util.function.Consumer;

final class CoverBrowser extends Dialog {
    private final List<Program> programs;
    private final CoverLoader covers;
    private final float scale;
    private final TextView counter, detail;
    private final FrameLayout[] cards = new FrameLayout[CoverGrid.SIZE];
    private final ImageView[] images = new ImageView[CoverGrid.SIZE];
    private final TextView[] titles = new TextView[CoverGrid.SIZE];
    private final TextView[] providers = new TextView[CoverGrid.SIZE];
    private int selected;

    CoverBrowser(WelcomeActivity activity, String heading, List<Program> programs, String missing,
                 CoverLoader covers, Consumer<Program> play, Runnable refresh) {
        super(activity, android.R.style.Theme_Material_NoActionBar_Fullscreen);
        this.programs = programs;
        this.covers = covers;
        scale = Math.min(activity.getResources().getDisplayMetrics().heightPixels / 540f,
                activity.getResources().getDisplayMetrics().widthPixels / 960f);
        Window window = getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setDimAmount(0);
        FrameLayout root = new FrameLayout(activity);
        root.setClipChildren(false);
        ImageView glow = new ImageView(activity);
        glow.setImageBitmap(activity.backdrop());
        glow.setScaleType(ImageView.ScaleType.CENTER_CROP);
        glow.setForeground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0x9a071429, 0xb9080d18, 0xe50d0c19}));
        root.addView(glow, -1, -1);
        setContentView(root);
        window.setLayout(-1, -1);
        TextView title = text(root, 30, 43, 16, 512, 45, Color.WHITE);
        title.setText(heading);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(activity.dateClock(), place(574, 22, 222, 34));
        counter = text(root, 15, 810, 22, 105, 34, 0xfff1f5ff);
        counter.setGravity(Gravity.CENTER);
        counter.setBackground(new GlassPanel(px(18), false));
        for (int i = 0; i < cards.length; i++) {
            FrameLayout card = new FrameLayout(activity);
            cards[i] = card;
            card.setFocusable(true);
            card.setClipChildren(false);
            root.addView(card, place(44 + (i % CoverGrid.COLUMNS) * 222, 78 + (i / CoverGrid.COLUMNS) * 184, 206, 166));
            FrameLayout frame = new FrameLayout(activity);
            frame.setBackground(new GlassPanel(px(15), false));
            frame.setClipToOutline(true);
            frame.setElevation(px(5));
            card.addView(frame, place(0, 0, 206, 116));
            images[i] = new ImageView(activity);
            frame.addView(images[i], -1, -1);
            titles[i] = text(card, 15, 3, 121, 200, 23, 0xfff1f1f4);
            providers[i] = text(card, 13, 3, 143, 200, 19, 0xffbfcbdd);
            GradientDrawable edge = new GradientDrawable();
            edge.setCornerRadius(px(15));
            edge.setStroke(px(.75f), 0x55ffffff);
            frame.setForeground(edge);
            int slot = i;
            card.setOnFocusChangeListener((v, focused) -> {
                float zoom = focused ? 1.06f : 1f;
                v.animate().scaleX(zoom).scaleY(zoom).translationZ(focused ? px(10) : 0).setDuration(145).start();
                edge.setStroke(px(focused ? 3f : .75f), focused ? Color.WHITE : 0x55ffffff);
                titles[slot].setTextColor(focused ? Color.WHITE : 0xffe6e9ef);
                providers[slot].setTextColor(focused ? 0xfff1f5ff : 0xffbac5d3);
            });
            card.setOnClickListener(v -> {
                Program program = (Program) v.getTag();
                dismiss();
                play.accept(program);
            });
        }
        detail = text(root, 17, 44, 433, 872, 29, Color.WHITE);
        detail.setGravity(Gravity.CENTER);
        TextView help = text(root, 13, 196, 470, 568, 36, 0xfff0f3f9);
        help.setBackground(new GlassPanel(px(19), false));
        help.setGravity(Gravity.CENTER);
        help.setText("← →  Browse      ↑ ↓  Row      OK  Open      ☰  Refresh      Back  Close");
        if (!missing.isEmpty()) text(root, 12, 44, 510, 872, 20, 0xfff1c291).setText(missing);
        setOnKeyListener((dialog, key, event) -> {
            if (key == KeyEvent.KEYCODE_MENU) {
                if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                    dismiss();
                    refresh.run();
                }
                return true;
            }
            if (key < KeyEvent.KEYCODE_DPAD_UP || key > KeyEvent.KEYCODE_DPAD_RIGHT) return false;
            if (event.getAction() == KeyEvent.ACTION_DOWN) navigate(key);
            return true;
        });
    }

    private int px(float value) { return Math.round(value * scale); }

    private FrameLayout.LayoutParams place(int x, int y, int width, int height) {
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(px(width), px(height));
        params.leftMargin = px(x);
        params.topMargin = px(y);
        return params;
    }

    private TextView text(FrameLayout parent, int size, int x, int y, int w, int h, int color) {
        TextView view = new TextView(getContext());
        view.setTextColor(color);
        view.setSingleLine();
        view.setEllipsize(TextUtils.TruncateAt.END);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setTextSize(0, px(size));
        parent.addView(view, place(x, y, w, h));
        return view;
    }

    @Override public void show() {
        super.show();
        renderPage();
        focusSelection();
    }

    @Override protected void onStop() {
        covers.clearQueue();
        super.onStop();
    }

    private void navigate(int key) {
        int page = selected / CoverGrid.SIZE;
        if (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT) {
            selected = CoverGrid.horizontal(selected, key == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1, programs.size());
        } else if (key == KeyEvent.KEYCODE_DPAD_UP && selected % CoverGrid.SIZE >= CoverGrid.COLUMNS) {
            selected -= CoverGrid.COLUMNS;
        } else if (key == KeyEvent.KEYCODE_DPAD_DOWN && selected % CoverGrid.SIZE < CoverGrid.COLUMNS
                && page * CoverGrid.SIZE + CoverGrid.COLUMNS < programs.size()) {
            selected = Math.min(programs.size() - 1, selected + CoverGrid.COLUMNS);
        }
        if (page != selected / CoverGrid.SIZE) renderPage();
        focusSelection();
    }

    private void focusSelection() {
        cards[selected % CoverGrid.SIZE].requestFocus();
        Program current = programs.get(selected);
        detail.setText(current.title + "   ·   " + current.source.label);
        counter.setText((selected + 1) + "  /  " + programs.size());
    }

    private void renderPage() {
        covers.clearQueue();
        int start = selected / CoverGrid.SIZE * CoverGrid.SIZE;
        for (int i = 0; i < cards.length; i++) {
            boolean visible = start + i < programs.size();
            cards[i].setVisibility(visible ? View.VISIBLE : View.INVISIBLE);
            if (!visible) continue;
            Program program = programs.get(start + i);
            cards[i].setTag(program);
            titles[i].setText(program.title);
            providers[i].setText(program.source.label);
            cards[i].setContentDescription(program.title + ", " + program.source.label);
            covers.load(program.cover, images[i]);
        }
        int end = Math.min(start + 2 * CoverGrid.SIZE, programs.size());
        for (int i = start + CoverGrid.SIZE; i < end; i++) covers.load(programs.get(i).cover, null);
    }
}
