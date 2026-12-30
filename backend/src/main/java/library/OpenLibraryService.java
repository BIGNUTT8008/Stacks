package library;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Service
public class OpenLibraryService {
    private static final Pattern ISBN = Pattern.compile("^(?:[0-9]{9}[0-9X]|97[89][0-9]{10})$");
    private static final Pattern YEAR = Pattern.compile("\\b(\\d{4})\\b");

    public record BookLookup(
        String isbn,
        String title,
        String authorName,
        String publisher,
        String category,
        Integer publicationYear,
        String source
    ) {}

    private final RestClient client;

    public OpenLibraryService(
        @Value("${openlibrary.base-url:https://openlibrary.org}") String baseUrl
    ) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.client = RestClient.builder()
            .baseUrl(baseUrl)
            .defaultHeader("User-Agent", "Library13-CirculationDesk/1.0")
            .requestFactory(factory)
            .build();
    }

    public BookLookup lookupByIsbn(String rawIsbn) {
        String isbn = rawIsbn == null ? "" : rawIsbn.strip().toUpperCase();
        if (!ISBN.matcher(isbn).matches()) {
            throw new Problem(400, "Use 10 or 13 ISBN digits without hyphens.", "isbn");
        }

        String bibkey = "ISBN:" + isbn;
        JsonNode body;
        try {
            body = client.get()
                .uri(uri -> uri.path("/api/books")
                    .queryParam("bibkeys", bibkey)
                    .queryParam("format", "json")
                    .queryParam("jscmd", "data")
                    .build())
                .retrieve()
                .body(JsonNode.class);
        } catch (RestClientResponseException e) {
            throw new Problem(502, "Open Library API returned an error (" + e.getStatusCode().value() + "). Enter book details manually.", null);
        } catch (RestClientException e) {
            throw new Problem(502, "Unable to reach Open Library API. Enter book details manually.", null);
        }

        JsonNode info = body == null ? null : body.path(bibkey);
        if (info == null || info.isMissingNode() || !info.isObject() || info.isEmpty()) {
            throw new Problem(404, "No book found in Open Library for ISBN " + isbn + ".", "isbn");
        }

        String title = clip(text(info.get("title")), 200);
        String authorName = clip(joinNames(info.get("authors")), 160);
        String publisher = clip(firstName(info.get("publishers")), 150);
        String category = clip(firstName(info.get("subjects")), 80);
        Integer year = parseYear(text(info.get("publish_date")));

        return new BookLookup(isbn, title, authorName, publisher, category, year, "Open Library");
    }

    private String text(JsonNode node) {
        if (node == null || !node.isTextual()) return null;
        String value = node.asText().strip();
        return value.isEmpty() ? null : value;
    }

    private String joinNames(JsonNode node) {
        if (node == null || !node.isArray()) return null;
        List<String> values = new ArrayList<>();
        for (JsonNode item : node) {
            String value = text(item.get("name"));
            if (value != null) values.add(value);
        }
        return values.isEmpty() ? null : String.join(", ", values);
    }

    private String firstName(JsonNode node) {
        if (node == null || !node.isArray() || node.isEmpty()) return null;
        return text(node.get(0).get("name"));
    }

    private String clip(String value, int max) {
        if (value == null) return null;
        return value.length() > max ? value.substring(0, max).strip() : value;
    }

    private Integer parseYear(String publishDate) {
        if (publishDate == null) return null;
        Matcher matcher = YEAR.matcher(publishDate);
        int current = LocalDate.now().getYear();
        while (matcher.find()) {
            int year = Integer.parseInt(matcher.group(1));
            if (year >= 1000 && year <= current) return year;
        }
        return null;
    }
}
