package za.co.digitalfreedom.tvhome;

import android.content.Context;
import android.content.SharedPreferences;

final class HomeOptions {
    private static final String HOME = "redirect";
    private static final String BOOT = "boot";
    private final SharedPreferences preferences;

    HomeOptions(Context context) {
        preferences = context.getSharedPreferences("home", Context.MODE_PRIVATE);
    }

    boolean redirect() { return preferences.getBoolean(HOME, false); }

    boolean boot() { return preferences.getBoolean(BOOT, true); }

    void toggleRedirect() { preferences.edit().putBoolean(HOME, !redirect()).apply(); }

    void toggleBoot() { preferences.edit().putBoolean(BOOT, !boot()).apply(); }
}
