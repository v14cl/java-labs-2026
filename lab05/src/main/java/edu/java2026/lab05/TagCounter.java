package edu.java2026.lab05;

import java.io.IOException;
import java.net.URI;
import java.util.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

public final class TagCounter {
    private TagCounter() {}
    public static Map<String, Integer> fromUrl(String url) throws IOException {
        String scheme = URI.create(url).getScheme();
        if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))
            throw new IllegalArgumentException("URL must use HTTP or HTTPS");
        return count(Jsoup.connect(url).timeout(15000).get());
    }
    public static Map<String, Integer> fromHtml(String html) { return count(Jsoup.parse(html)); }
    private static Map<String, Integer> count(Document document) {
        Map<String, Integer> result = new TreeMap<>();
        for (Element element : document.getAllElements()) {
            if (!(element instanceof Document)) result.merge(element.normalName(), 1, Integer::sum);
        }
        return result;
    }
    public static List<Map.Entry<String, Integer>> byFrequency(Map<String, Integer> counts) {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(counts.entrySet());
        entries.sort(Map.Entry.<String, Integer>comparingByValue().thenComparing(Map.Entry.comparingByKey()));
        return entries;
    }
}
