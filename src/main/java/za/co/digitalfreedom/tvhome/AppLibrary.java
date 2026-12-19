package za.co.digitalfreedom.tvhome;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class AppLibrary {
    private final Context context;
    private final SharedPreferences preferences;
    private final Map<String, ResolveInfo> apps = new LinkedHashMap<>();
    private final Map<String, String> folders = new HashMap<>();
    private Map<String, List<String>> groups;

    AppLibrary(Context context) {
        this.context = context;
        preferences = context.getSharedPreferences("library", Context.MODE_PRIVATE);
    }

    List<String> refresh() {
        apps.clear();
        folders.clear();
        for (ResolveInfo app : TvCatalog.apps(context.getPackageManager(), context.getPackageName())) {
            String id = app.activityInfo.packageName;
            apps.put(id, app);
            String folder = preferences.getString("folder." + id, null);
            if (folder != null) folders.put(id, folder);
        }
        groups = AppOrder.group(new ArrayList<>(apps.keySet()), folders, hidden());
        return AppOrder.restore(preferences.getString("order", ""), new ArrayList<>(groups.keySet()));
    }

    void save(List<String> order) {
        preferences.edit().putString("order", String.join(",", order)).apply();
    }

    String label(String id) {
        return id.startsWith("#") ? id.substring(1) : apps.get(id).loadLabel(context.getPackageManager()).toString();
    }

    ResolveInfo app(String id) { return apps.get(id); }
    List<String> members(String id) { return groups.get(id); }
    String folder(String id) { return folders.get(id); }

    List<String> visible() {
        List<String> ids = new ArrayList<>(apps.keySet());
        ids.removeAll(hidden());
        return ids;
    }

    List<String> hiddenApps() {
        List<String> ids = new ArrayList<>(apps.keySet());
        ids.retainAll(hidden());
        return ids;
    }

    private Set<String> hidden() {
        return preferences.getStringSet("hidden", Collections.emptySet());
    }

    void setHidden(String id, boolean hide) {
        Set<String> copy = new java.util.HashSet<>(hidden());
        if (hide) copy.add(id);
        else copy.remove(id);
        preferences.edit().putStringSet("hidden", copy).apply();
    }

    void assign(String id, String folder) {
        preferences.edit().putString("folder." + id, folder).apply();
    }

    List<String> recent() {
        return AppOrder.recent("", preferences.getString("recent", ""), visible());
    }

    void opened(String id) {
        List<String> updated = AppOrder.recent(id, preferences.getString("recent", ""), visible());
        preferences.edit().putString("recent", String.join(",", updated)).apply();
    }
}
