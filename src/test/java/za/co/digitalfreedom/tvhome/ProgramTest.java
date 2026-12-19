package za.co.digitalfreedom.tvhome;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class ProgramTest {
    @Test public void netflixSeparatesNewFromOtherResultsAndRejectsOffsiteLinks() {
        String page = "<h2>Neu auf Netflix</h2>"
                + "<a href=\"https://www.netflix.com/de/title/12\"><p>Film &amp; Sea</p></a>"
                + "<a href=\"https://example.org/de/title/13\"><p>External</p></a>"
                + "<h2>More</h2><a href=\"https://www.netflix.com/de/title/14\"><p>Old</p></a>";
        List<Program> list = Program.parse(Program.Source.NETFLIX_FILMS, page);
        assertEquals(2, list.size());
        assertTrue(list.get(0).fresh);
        assertEquals("Film & Sea", list.get(0).title);
        assertFalse(list.get(1).fresh);
    }

    @Test public void appleKeepsMovieAndShowSeparateAndStripsTrackingParameters() {
        String label = "<span class=\"visually-hidden x\">At sea</span></a>";
        String page = "<h2><span>Neuerscheinungen</span></h2><a href=\"https://tv.apple.com/de/show/meer/umc.cmc.a?ctx=1\">"
                + label + "<a href=\"https://tv.apple.com/de/movie/meer/umc.cmc.b\">" + label;
        List<Program> list = Program.parse(Program.Source.APPLE, page);
        assertEquals(2, list.size());
        assertTrue(list.get(0).series);
        assertTrue(list.get(0).fresh);
        assertFalse(list.get(1).series);
        assertFalse(list.get(0).url.contains("?"));
    }

    @Test public void primeSkipsRentalAndAddonRowsAndKeepsNewSeries() {
        String link = "<a href=\"/-/de/detail/ABC123?ref_=foo\">New</a>";
        String page = "<h2>Kürzlich zu Prime hinzugefügte Serien</h2>" + link
                + "<h2>Kürzlich hinzugefügte Filme mit Zusatzkanälen</h2>" + link.replace("ABC123", "XYZ");
        List<Program> list = Program.parse(Program.Source.PRIME, page);
        assertEquals(1, list.size());
        assertTrue(list.get(0).series);
        assertTrue(list.get(0).fresh);
    }

    @Test public void disneyUsesOfficialTitleAndClassifiesOnlyWithEvidence() {
        String link = "<a href=\" https://www.disneyplus.com/de-de/browse/entity-123abc?cid=1\" data-title=\"Test\">Image</a>";
        List<Program> list = Program.parse(Program.Source.DISNEY, "<h2>Neu auf Disney+</h2>" + link + link);
        assertEquals(1, list.size());
        assertNull(list.get(0).series);
        assertTrue(Program.disneyType("<title>Ganze Folgen von Test ansehen | Disney+</title>"));
        assertNull(Program.disneyType("<title>Disney+</title>"));
    }
    @Test public void netflixMovieUsesPlaybackRouteAndSeriesKeepsTheSeriesLink() {
        String page = "<a href=\"https://www.netflix.com/de/title/12\"><p>Test</p></a>";
        assertEquals("https://www.netflix.com/watch/12",
                Program.parse(Program.Source.NETFLIX_FILMS, page).get(0).playbackUrl());
        assertEquals("https://www.netflix.com/de/title/12",
                Program.parse(Program.Source.NETFLIX_SERIES, page).get(0).playbackUrl());
    }
}
