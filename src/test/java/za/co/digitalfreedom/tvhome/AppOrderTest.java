package za.co.digitalfreedom.tvhome;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class AppOrderTest {
    @Test public void restoresOnlyAvailableAppsThenAppendsNewAppsInCatalogOrder() {
        List<String> apps = Arrays.asList("films", "music", "live", "photos");
        assertEquals(Arrays.asList("live", "films", "music", "photos"),
                AppOrder.restore("live,removed,films,live", apps));
        assertEquals(apps, AppOrder.restore("", apps));
    }

    @Test public void movingAcrossRowsPreservesOtherAppsAndCanBeUndoneInOneMove() {
        List<String> apps = AppOrder.restore("", Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h"));
        AppOrder.move(apps, 1, 7);
        AppOrder.move(apps, 7, 6);
        assertEquals("a,c,d,e,f,g,b,h", String.join(",", apps));
        AppOrder.move(apps, 6, 1);
        assertEquals("a,b,c,d,e,f,g,h", String.join(",", apps));
    }

    @Test public void downClampsToLastAppAndCannotEnterAnEmptyRow() {
        assertEquals(7, AppOrder.down(5, 6, 8));
        assertEquals(6, AppOrder.down(6, 6, 8));
        assertEquals(4, AppOrder.down(4, 6, 6));
    }
}
