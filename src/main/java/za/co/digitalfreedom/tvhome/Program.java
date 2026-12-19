package za.co.digitalfreedom.tvhome;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class Program {
    enum Source {
        NETFLIX_FILMS("Netflix", "com.netflix.ninja", "https://www.netflix.com/de/browse/genre/34399"),
        NETFLIX_SERIES("Netflix", "com.netflix.ninja", "https://www.netflix.com/de/browse/genre/83"),
        PRIME("Prime Video", "com.amazon.firebat", "https://www.primevideo.com/-/de/collection/newandupcoming"),
        DISNEY("Disney+", "com.disney.disneyplus", "https://www.disney.de/"),
        APPLE("Apple TV", "com.apple.atve.amazon.appletv", "https://tv.apple.com/de");

        final String label, app, page;

        Source(String label, String app, String page) {
            this.label = label;
            this.app = app;
            this.page = page;
        }
    }

    private static final Pattern LINK = Pattern.compile("<a [^>]*?href=\"\\s*([^\"?# ]+)[^\"]*\"[^>]*>");
    private static final Pattern NETFLIX = Pattern.compile("https://www\\.netflix\\.com/(?:(?:de|it)/)?title/(\\d+)");
    private static final Pattern APPLE = Pattern.compile("https://tv\\.apple\\.com/de/(movie|show)/[^/?#]+/umc\\.cmc\\.[a-zA-Z0-9]+");
    private static final Pattern DISNEY = Pattern.compile("https://www\\.disneyplus\\.com/de-de/(browse/entity-[a-f0-9-]+|(?:movies|series)/[^/?#]+/[a-zA-Z0-9]+)");
    private static final Pattern PRIME = Pattern.compile("/(?:-/de/)?detail/([A-Za-z0-9]+)");
    private static final Pattern DISNEY_NAME = Pattern.compile("data-title=\"([^\"]+)\"");
    private static final Pattern APPLE_NAME = Pattern.compile("<span class=\"visually-hidden[^\"]*\">([^<]+)</span>");
    private static final Pattern NETFLIX_NAME = Pattern.compile("<p[^>]*>([^<]+)</p>");
    private static final Pattern PAGE_TITLE = Pattern.compile("<title[^>]*>([^<]*)</title>");
    private static final Pattern TAG = Pattern.compile("<[^>]+>");

    private static final Pattern NETFLIX_COVER = Pattern.compile("url[(](https://[a-z0-9.-]+[.]nflxso[.]net/dnm/[^)\\s\"]+)");
    private static final Pattern PRIME_COVER = Pattern.compile("<img [^>]*?src=\"(https://m[.]media-amazon[.]com/images/[^\"]+)\"");
    private static final Pattern DISNEY_COVER = Pattern.compile("data-src=\"(https://lumiere-a[.]akamaihd[.]net/v1/images/[^\"]+)\"");
    private static final Pattern APPLE_COVER = Pattern.compile("srcset=\"(https://is[0-9]+-ssl[.]mzstatic[.]com/image/thumb/[^\\s\"]+)");

    final Source source;
    final String title, url, cover;
    final boolean fresh;
    final Boolean series;

    Program(Source source, String title, String url, boolean fresh, Boolean series, String cover) {
        this.source = source;
        this.title = title;
        this.url = url;
        this.cover = cover;
        this.fresh = fresh;
        this.series = series;
    }

    String playbackUrl() {
        if (source == Source.NETFLIX_FILMS) {
            return "https://www.netflix.com/watch/" + url.substring(url.lastIndexOf('/') + 1);
        }
        return url;
    }

    static Boolean disneyType(String page) {
        String title = match(PAGE_TITLE, page);
        if (title.startsWith("Ganze Folgen von ")) return true;
        if (title.contains(" ansehen | Disney+")) return false;
        return null;
    }

    private static String match(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? matcher.group(1) : "";
    }

    static List<Program> parse(Source source, String html) {
        Map<String, Program> programs = new LinkedHashMap<>();
        Matcher links = LINK.matcher(html);
        int nextHeading = -1;
        String heading = "";
        while (links.find()) {
            int start = links.start();
            if (start >= nextHeading) {
                int previous = html.lastIndexOf("<h2", start);
                nextHeading = html.indexOf("<h2", start + 1);
                if (nextHeading == -1) nextHeading = html.length();
                int end = previous < 0 ? -1 : html.indexOf("</h2>", previous);
                heading = end < 0 ? "" : TAG.matcher(html.substring(previous, end)).replaceAll("").trim();
            }
            String url = links.group(1);
            int end = html.indexOf("</a>", links.end());
            if (end < 0 || end - start > 24000) continue;
            String body = html.substring(links.end(), end);
            String title, cover;
            Boolean series;
            boolean fresh;
            switch (source) {
                case NETFLIX_FILMS:
                case NETFLIX_SERIES:
                    if (!NETFLIX.matcher(url).matches()) continue;
                    title = match(NETFLIX_NAME, body);
                    series = source == Source.NETFLIX_SERIES;
                    fresh = heading.equals("Neu auf Netflix") || heading.equals("Novità su Netflix");
                    cover = match(NETFLIX_COVER, body);
                    break;
                case PRIME:
                    Matcher prime = PRIME.matcher(url);
                    if (!prime.matches() || !heading.startsWith("Kürzlich zu Prime hinzugefügte ")) continue;
                    title = TAG.matcher(body).replaceAll("").trim();
                    series = heading.endsWith("Serien");
                    String card = html.substring(end, Math.min(end + 12000, html.length()));
                    int boundary = card.indexOf("<a ");
                    cover = match(PRIME_COVER, boundary < 0 ? card : card.substring(0, boundary));
                    fresh = true;
                    url = "https://app.primevideo.com/detail?gti=" + prime.group(1);
                    break;
                case DISNEY:
                    if (!DISNEY.matcher(url).matches()) continue;
                    title = match(DISNEY_NAME, links.group());
                    series = url.contains("/browse/") ? null : Boolean.valueOf(url.contains("/series/"));
                    fresh = heading.contains("Neu auf Disney+");
                    cover = match(DISNEY_COVER, body);
                    break;
                case APPLE:
                    Matcher apple = APPLE.matcher(url);
                    if (!apple.matches()) continue;
                    title = match(APPLE_NAME, body);
                    series = apple.group(1).equals("show");
                    fresh = heading.contains("Neuerscheinungen");
                    cover = match(APPLE_COVER, body);
                    break;
                default: throw new AssertionError(source);
            }
            title = title.replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'").replace("&#x27;", "'").trim();
            if (title.isEmpty() || title.length() > 200) continue;
            Program previous = programs.get(url);
            if (previous == null || (fresh && !previous.fresh)) {
                if (cover.length() > 2048) cover = "";
                programs.put(url, new Program(source, title, url, fresh, series, cover.replace("&amp;", "&")));
            }
        }
        return new ArrayList<>(programs.values());
    }
}
