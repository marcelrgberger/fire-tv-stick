package za.co.digitalfreedom.tvhome;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class BrowseTest {
    @Test public void netflixAcceptsRegionalTitlesAndOnlyItsOwnImages() {
        String card = "<a href=\"https://www.netflix.com/it/title/123\">"
                + "<span style=\"background-image:url(https://occ-1.2.nflxso.net/dnm/test.jpg?r=1)\"></span><p>Summer</p></a>";
        String page = "<h2>Novità su Netflix</h2>" + card
                + card.replace("123", "456").replace("nflxso.net", "nflxso.net.example.org");
        List<Program> titles = Program.parse(Program.Source.NETFLIX_FILMS, page);
        assertEquals(2, titles.size());
        assertTrue(titles.get(0).fresh);
        assertEquals("https://occ-1.2.nflxso.net/dnm/test.jpg?r=1", titles.get(0).cover);
        assertEquals("", titles.get(1).cover);
    }

    @Test public void primeNeverBorrowsTheNextCardsCover() {
        String page = "<h2>Kürzlich zu Prime hinzugefügte Filme</h2>"
                + "<a href=\"/detail/ABC\">One</a></section><a href=\"/detail/DEF\">Two</a>"
                + "<picture><img src=\"https://m.media-amazon.com/images/S/card.jpg\"></picture>";
        List<Program> titles = Program.parse(Program.Source.PRIME, page);
        assertEquals("", titles.get(0).cover);
        assertEquals("https://m.media-amazon.com/images/S/card.jpg", titles.get(1).cover);
    }

    @Test public void releaseRowsMixProvidersAndOnlyIncludeTheRequestedKind() {
        ProgramCatalog data = new ProgramCatalog();
        data.programs.addAll(Program.parse(Program.Source.NETFLIX_FILMS, "<h2>Neu auf Netflix</h2>"
                + "<a href=\"https://www.netflix.com/de/title/1\"><p>One</p></a>"
                + "<a href=\"https://www.netflix.com/de/title/2\"><p>Three</p></a>"));
        data.programs.addAll(Program.parse(Program.Source.APPLE, "<h2>Neuerscheinungen</h2>"
                + "<a href=\"https://tv.apple.com/de/movie/name/umc.cmc.a\"><source srcset=\"https://is1-ssl.mzstatic.com/image/thumb/t.webp 225w\"><span class=\"visually-hidden\">Two</span></a>"
                + "<a href=\"https://tv.apple.com/de/show/name/umc.cmc.b\"><span class=\"visually-hidden\">Four</span></a>"));
        List<Program> movies = data.releases(false);
        assertEquals(3, movies.size());
        assertEquals("Two", movies.get(1).title);
        assertEquals("https://is1-ssl.mzstatic.com/image/thumb/t.webp", movies.get(1).cover);
        assertEquals("Four", data.releases(true).get(0).title);
    }

    @Test public void horizontalPagingRetainsTheRowAndReachesAPartialLastPage() {
        assertEquals(8, CoverGrid.horizontal(3, 1, 21));
        assertEquals(12, CoverGrid.horizontal(7, 1, 21));
        assertEquals(7, CoverGrid.horizontal(12, -1, 21));
        assertEquals(17, CoverGrid.horizontal(15, 1, 18));
        assertEquals(17, CoverGrid.horizontal(17, 1, 18));
        assertEquals(0, CoverGrid.horizontal(0, -1, 18));
    }
}
