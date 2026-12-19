package za.co.digitalfreedom.tvhome;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class AppOrder {
    private static final int RECENT_LIMIT = 6;

    static List<String> restore(String saved, List<String> available) {
        Set<String> result = new LinkedHashSet<>(Arrays.asList(saved.split(",")));
        result.retainAll(available);
        result.addAll(available);
        return new ArrayList<>(result);
    }

    static List<String> recent(String latest, String previous, List<String> available) {
        Set<String> entries = new LinkedHashSet<>();
        entries.add(latest);
        entries.addAll(Arrays.asList(previous.split(",")));
        entries.retainAll(available);
        return new ArrayList<>(entries).subList(0, Math.min(RECENT_LIMIT, entries.size()));
    }

    static Map<String, List<String>> group(List<String> apps, Map<String, String> folders,
                                           Set<String> hidden) {
        Map<String, List<String>> result = new LinkedHashMap<>();
        for (String app : apps) {
            if (hidden.contains(app)) continue;
            String folder = folders.get(app);
            String key = folder == null ? app : "#" + folder;
            result.computeIfAbsent(key, k -> new ArrayList<>()).add(app);
        }
        return result;
    }

    static <T> void move(List<T> entries, int from, int to) {
        entries.add(to, entries.remove(from));
    }

    static int down(int index, int columns, int count) {
        int nextRow = (index / columns + 1) * columns;
        return nextRow < count ? Math.min(index + columns, count - 1) : index;
    }

    private AppOrder() {}
}
