package za.co.digitalfreedom.tvhome;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.provider.Settings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class TvCatalog {
    private static final List<String> FAVORITES = Arrays.asList(
            "com.netflix.ninja", "com.amazon.firebat", "com.disney.disneyplus",
            "com.amazon.firetv.youtube", "com.apple.atve.amazon.appletv", "com.spotify.tv.android");

    static List<ResolveInfo> apps(PackageManager pm, String ownPackage) {
        Map<String, ResolveInfo> apps = new LinkedHashMap<>();
        for (String category : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER}) {
            Intent query = new Intent(Intent.ACTION_MAIN).addCategory(category);
            for (ResolveInfo app : pm.queryIntentActivities(query, 0)) {
                String name = app.activityInfo.packageName;
                boolean system = (app.activityInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
                if (ownPackage.equals(name) || !app.activityInfo.exported) continue;
                if (system && !FAVORITES.contains(name) && !name.equals("com.amazon.bueller.music")
                        && !name.equals("com.amazon.bueller.photos") && !name.equals("com.amazon.cloud9")) continue;
                apps.putIfAbsent(name, app);
            }
        }
        List<ResolveInfo> sorted = new ArrayList<>();
        for (String name : FAVORITES) {
            ResolveInfo app = apps.remove(name);
            if (app != null) sorted.add(app);
        }
        List<ResolveInfo> rest = new ArrayList<>(apps.values());
        rest.sort(new ResolveInfo.DisplayNameComparator(pm));
        sorted.addAll(rest);
        return sorted;
    }

    static Map<String, String> settings() {
        Map<String, String> links = new LinkedHashMap<>();
        links.put("Network", Settings.ACTION_WIFI_SETTINGS);
        links.put("Display and sound", Settings.ACTION_DISPLAY_SETTINGS);
        links.put("Manage apps", Settings.ACTION_APPLICATION_SETTINGS);
        links.put("Device", Settings.ACTION_DEVICE_INFO_SETTINGS);
        return links;
    }

    private TvCatalog() {}
}
