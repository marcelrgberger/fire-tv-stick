package za.co.digitalfreedom.tvhome;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.function.Consumer;

final class GlassMenu extends Dialog {
    private final LinearLayout list;
    private final float scale;

    GlassMenu(WelcomeActivity activity, String heading) {
        super(activity, android.R.style.Theme_Material_Dialog_NoActionBar);
        scale = activity.getResources().getDisplayMetrics().heightPixels / 540f;
        Window window = getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setDimAmount(.37f);
        window.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        android.view.WindowManager.LayoutParams layout = window.getAttributes();
        layout.x = px(34);
        window.setAttributes(layout);
        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(px(13), px(12), px(13), px(17));
        panel.setBackground(new GlassPanel(px(34), activity.backdrop()));
        TextView title = new TextView(activity);
        title.setText(heading);
        title.setTextSize(0, px(23));
        title.setSingleLine();
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setPadding(px(17), 0, px(14), 0);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        panel.addView(title, -1, px(55));
        ScrollView scroll = new ScrollView(activity);
        list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.setDescendantFocusability(ScrollView.FOCUS_AFTER_DESCENDANTS);
        scroll.addView(list);
        panel.addView(scroll, -1, -2);
        setContentView(panel);
        window.setLayout(px(368), -2);
        setOnKeyListener((dialog, key, event) -> {
            if (key != KeyEvent.KEYCODE_MENU) return false;
            if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) dismiss();
            return true;
        });
    }

    @Override public void show() {
        super.show();
        for (int i = 0; i < list.getChildCount(); i++) {
            View item = list.getChildAt(i);
            if (item.isFocusable() && item.requestFocus()) break;
        }
    }

    private int px(int size) { return Math.round(size * scale); }

    void note(String text) {
        TextView note = new TextView(getContext());
        note.setText(text);
        note.setTextColor(0xffdae5f6);
        note.setTextSize(0, px(14));
        note.setGravity(Gravity.CENTER);
        note.setPadding(px(8), px(6), px(8), px(10));
        list.addView(note, -1, -2);
    }

    void action(String label, Runnable run) {
        action(0, label, run);
    }

    void action(int icon, String label, Runnable run) {
        TextView item = new TextView(getContext());
        item.setText(label);
        item.setTextSize(0, px(17));
        item.setTextColor(Color.WHITE);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(px(17), 0, px(14), 0);
        item.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        Drawable symbol = icon == 0 ? null : getContext().getDrawable(icon).mutate();
        if (symbol != null) {
            symbol.setBounds(0, 0, px(22), px(22));
            item.setCompoundDrawables(symbol, null, null, null);
            item.setCompoundDrawablePadding(px(14));
        }
        item.setSingleLine();
        item.setEllipsize(TextUtils.TruncateAt.END);
        item.setFocusable(true);
        item.setOnFocusChangeListener((v, focused) -> {
            item.setTextColor(focused ? 0xff081732 : Color.WHITE);
            if (symbol != null) symbol.setTint(item.getCurrentTextColor());
            item.setBackground(focused ? new GlassPanel(px(23), true) : null);
            float scale = focused ? 1.018f : 1f;
            item.animate().scaleX(scale).scaleY(scale).setDuration(125).start();
            item.setSelected(focused);
        });
        item.setOnClickListener(v -> {
            dismiss();
            run.run();
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, px(45));
        params.setMargins(px(4), px(1), px(4), px(1));
        list.addView(item, params);
    }

    void input(String hint, String button, Consumer<String> submit) {
        EditText text = new EditText(getContext());
        text.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        text.setSingleLine();
        text.setHint(hint);
        text.setTextSize(0, px(18));
        text.setFilters(new InputFilter[]{new InputFilter.LengthFilter(80)});
        text.setImeOptions(EditorInfo.IME_ACTION_DONE);
        list.addView(text, -1, px(56));
        Runnable send = () -> {
            String value = text.getText().toString().trim();
            if (!value.isEmpty()) submit.accept(value);
        };
        text.setOnEditorActionListener((v, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE) return false;
            dismiss();
            send.run();
            return true;
        });
        action(button, send);
    }
}
