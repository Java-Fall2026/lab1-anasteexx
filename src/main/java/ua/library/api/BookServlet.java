package ua.library.api;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.library.model.Book;
import ua.library.model.BookGenre;
import ua.library.repository.BookRepository;
import ua.library.repository.SortOrder;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class BookServlet extends HttpServlet {
    private final BookRepository repository;
    private final JsonSupport json;

    public BookServlet(BookRepository repository, JsonSupport json) {
        this.repository = repository;
        this.json = json;
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        String path = request.getPathInfo();

        if ("/groups/genre".equals(path)) {
            rejectUnknownParameters(request, Set.of());
            json.write(response, repository.countByGenre());
            return;
        }

        if (hasIdentity(path)) {
            rejectUnknownParameters(request, Set.of());
            String identity = identityFromPath(path);
            Book book = repository.findByIdentity(identity)
                    .orElseThrow(() ->
                            new ApiException(404, "Book not found"));
            json.write(response, book);
            return;
        }

        rejectUnknownParameters(request, Set.of(
                "sort", "order", "title",
                "fromYear", "toYear",
                "genre", "authorCode",
                "limit", "offset"
        ));

        List<Book> result = filterBooks(request);
        String sort = parameter(request, "sort", "identity");
        SortOrder order = parseOrder(parameter(request, "order", "ASC"));
        Comparator<Book> comparator = bookComparator(sort, order);

        if (!hasFilters(request)) {
            result = "identity".equals(sort)
                    ? repository.findAllSortedByIdentity(order)
                    : repository.findAllSorted(comparator);
        } else {
            result = result.stream().sorted(comparator).toList();
        }

        int limit = parseInt(request, "limit", 50, 0, 1000);
        int offset = parseInt(request, "offset", 0, 0, Integer.MAX_VALUE);

        json.write(
                response,
                result.stream().skip(offset).limit(limit).toList()
        );
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        if (hasIdentity(request.getPathInfo())) {
            throw new ApiException(404, "Use the collection URL to create a book");
        }

        rejectUnknownParameters(request, Set.of());
        Book book = json.readValid(request, Book.class);
        repository.add(book);

        response.setStatus(HttpServletResponse.SC_CREATED);
        response.setHeader(
                "Location",
                request.getRequestURL() + "/" + repository.identityOf(book)
        );
        json.write(response, book);
    }

    @Override
    protected void doPut(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        rejectUnknownParameters(request, Set.of());
        String identity = identityFromPath(request.getPathInfo());
        Book book = json.readValid(request, Book.class);

        if (!identity.equals(repository.identityOf(book))) {
            throw new ApiException(
                    400,
                    "Identity in the body must match the URL identity"
            );
        }

        if (!repository.replace(book)) {
            throw new ApiException(404, "Book not found");
        }

        json.write(response, book);
    }

    @Override
    protected void doDelete(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        rejectUnknownParameters(request, Set.of());
        String identity = identityFromPath(request.getPathInfo());

        if (!repository.removeByIdentity(identity)) {
            throw new ApiException(404, "Book not found");
        }

        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private List<Book> filterBooks(HttpServletRequest request) {
        List<Book> result = repository.findAll();

        String title = request.getParameter("title");
        if (title != null) {
            List<Book> matches = repository.searchByTitle(title, Long.MAX_VALUE);
            result = result.stream().filter(matches::contains).toList();
        }

        String from = request.getParameter("fromYear");
        String to = request.getParameter("toYear");

        if ((from == null) != (to == null)) {
            throw new ApiException(
                    400,
                    "Both fromYear and toYear are required"
            );
        }

        if (from != null) {
            int start = parseInteger("fromYear", from);
            int end = parseInteger("toYear", to);
            List<Book> matches =
                    repository.searchByPublishedYearRange(start, end);
            result = result.stream().filter(matches::contains).toList();
        }

        String genreValue = request.getParameter("genre");
        String authorCode = request.getParameter("authorCode");

        if ((genreValue == null) != (authorCode == null)) {
            throw new ApiException(
                    400,
                    "Both genre and authorCode are required"
            );
        }

        if (genreValue != null) {
            BookGenre genre;
            try {
                genre = BookGenre.valueOf(
                        genreValue.toUpperCase(Locale.ROOT)
                );
            } catch (IllegalArgumentException exception) {
                throw new ApiException(400, "Unknown book genre");
            }

            List<Book> matches =
                    repository.searchByGenreAndAuthorCode(genre, authorCode);
            result = result.stream().filter(matches::contains).toList();
        }

        return result;
    }

    private boolean hasFilters(HttpServletRequest request) {
        return request.getParameter("title") != null
                || request.getParameter("fromYear") != null
                || request.getParameter("toYear") != null
                || request.getParameter("genre") != null
                || request.getParameter("authorCode") != null;
    }

    private Comparator<Book> bookComparator(
            String sort,
            SortOrder order
    ) {
        Comparator<Book> comparator = switch (sort) {
            case "identity" -> Comparator.comparing(Book::isbn);
            case "title" -> Comparator.comparing(Book::title);
            case "publishedYear" ->
                    Comparator.comparingInt(Book::publishedYear);
            case "author" ->
                    Comparator.comparing(book -> book.author().name());
            default -> throw new ApiException(
                    400,
                    "Unsupported sort field: " + sort
            );
        };

        return order == SortOrder.DESC
                ? comparator.reversed()
                : comparator;
    }

    private SortOrder parseOrder(String value) {
        try {
            return SortOrder.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new ApiException(400, "Order must be ASC or DESC");
        }
    }

    private int parseInt(
            HttpServletRequest request,
            String name,
            int defaultValue,
            int min,
            int max
    ) {
        String value = request.getParameter(name);
        if (value == null) {
            return defaultValue;
        }

        try {
            int parsed = Integer.parseInt(value);
            if (parsed < min || parsed > max) {
                throw new ApiException(
                        400,
                        name + " is outside the allowed range"
                );
            }
            return parsed;
        } catch (NumberFormatException exception) {
            throw new ApiException(400, name + " must be an integer");
        }
    }

    private int parseInteger(String name, String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new ApiException(400, name + " must be an integer");
        }
    }

    private String parameter(
            HttpServletRequest request,
            String name,
            String defaultValue
    ) {
        String value = request.getParameter(name);
        return value == null ? defaultValue : value;
    }

    private void rejectUnknownParameters(
            HttpServletRequest request,
            Set<String> allowed
    ) {
        request.getParameterMap().keySet().stream()
                .filter(name -> !allowed.contains(name))
                .findFirst()
                .ifPresent(name -> {
                    throw new ApiException(
                            400,
                            "Unknown query parameter: " + name
                    );
                });
    }

    private boolean hasIdentity(String path) {
        return path != null && !path.isBlank() && !"/".equals(path);
    }

    private String identityFromPath(String path) {
        if (!hasIdentity(path) || path.substring(1).contains("/")) {
            throw new ApiException(404, "Book route not found");
        }
        return path.substring(1);
    }
}