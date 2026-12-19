package za.co.digitalfreedom.tvhome;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.util.Log;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.ImageView;

import java.lang.ref.WeakReference;

public final class HomeService extends AccessibilityService {
    private static final String LAUNCHER = "com.amazon.tv.launcher";
    // Android 9 can defer the next activity for five seconds after Home.
    private static final int TRANSITION_TIMEOUT_MS = 5500;
    private static WeakReference<HomeService> active = new WeakReference<>(null);
    private final Runnable expire = this::hideTransition;
    private ImageView transition;
    private boolean pending;

    @Override protected void onServiceConnected() {
        active = new WeakReference<>(this);
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                || !LAUNCHER.equals(String.valueOf(event.getPackageName()))) return;
        String screen = String.valueOf(event.getClassName());
        if (!screen.equals(LAUNCHER + ".ui.HomeActivity_vNext") && !screen.equals(LAUNCHER + ".ui.HomeActivity")) {
            if (screen.startsWith(LAUNCHER + ".")) hideTransition();
            return;
        }
        if (pending || !new HomeOptions(this).redirect()) return;
        showTransition();
        try {
            startActivity(new Intent(this, WelcomeActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (SecurityException | android.content.ActivityNotFoundException failure) {
            hideTransition();
            Log.w("HomeService", "Home unavailable", failure);
        }
    }

    private void showTransition() {
        WindowManager.LayoutParams layout = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.OPAQUE);
        layout.setTitle("TV Home");
        ImageView picture = new ImageView(this);
        picture.setScaleType(ImageView.ScaleType.CENTER_CROP);
        picture.setImageResource(R.drawable.welcome);
        try {
            getSystemService(WindowManager.class).addView(picture, layout);
            transition = picture;
            pending = true;
            picture.postDelayed(expire, TRANSITION_TIMEOUT_MS);
        } catch (WindowManager.BadTokenException | SecurityException unavailable) {
            Log.w("HomeService", "Transition unavailable", unavailable);
        }
    }

    static void welcomeVisible() {
        HomeService service = active.get();
        if (service != null) service.hideTransition();
    }

    private void hideTransition() {
        if (transition == null) return;
        transition.removeCallbacks(expire);
        getSystemService(WindowManager.class).removeView(transition);
        transition = null;
        pending = false;
    }

    @Override public void onInterrupt() { hideTransition(); }

    @Override public void onDestroy() {
        hideTransition();
        if (active.get() == this) active.clear();
        super.onDestroy();
    }
}
