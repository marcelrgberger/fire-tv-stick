package za.co.digitalfreedom.tvhome;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class AppLibraryTest {
    @Test public void groupsVisibleMembersOnceAndOmitsEmptyFolders() {
        Map<String, String> folders = new HashMap<>();
        folders.put("films", "Evening");
        folders.put("music", "Evening");
        folders.put("news", "News");
        Map<String, List<String>> groups = AppOrder.group(Arrays.asList("films", "live", "news", "music"),
                folders, Collections.singleton("news"));
        assertEquals(Arrays.asList("#Evening", "live"), Arrays.asList(groups.keySet().toArray()));
        assertEquals(Arrays.asList("films", "music"), groups.get("#Evening"));
    }

    @Test public void recentAppsKeepLatestFirstWithoutDuplicatesOrHiddenEntries() {
        assertEquals(Arrays.asList("tv", "music"), AppOrder.recent("tv", "music,old,tv,hidden",
                Arrays.asList("tv", "music", "other")));
        assertEquals(Arrays.asList("g","a","b","c","d","e"), AppOrder.recent("g", "a,b,c,d,e,f",
                Arrays.asList("a","b","c","d","e","f","g")));
    }
}
