package ua.library.api;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.library.model.Reader;
import ua.library.repository.ReaderRepository;
import ua.library.repository.SortOrder;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ReaderServlet extends HttpServlet {
    private final ReaderRepository repository;
    private final JsonSupport json;

    public ReaderServlet(ReaderRepository repository, JsonSupport json) {
        this.repository = repository;
        this.json = json;
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        String path = request.getPathInfo();

        if ("/groups/birth-decade".equals(path)) {
            rejectUnknownParameters(request, Set.of());
            json.write(response, repository.countByBirthDecade());
            return;
        }

        if (hasIdentity(path)) {
            rejectUnknownParameters(request, Set.of());
            String identity = identityFromPath(path);
            Reader reader = repository.findByIdentity(identity)
                    .orElseThrow(() ->
                            new ApiException(404, "Reader not found"));
            json.write(response, reader);
            return;
        }

        rejectUnknownParameters(request, Set.of(
                "sort", "order", "name",
                "fromBirthDate", "toBirthDate",
                "limit", "offset"
        ));

        List<Reader> result = filterReaders(request);
        String sort = parameter(request, "sort", "identity");
        SortOrder order = parseOrder(parameter(request, "order", "ASC"));
        Comparator<Reader> comparator = readerComparator(sort, order);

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
            throw new ApiException(404, "Use the collection URL to create a reader");
        }

        rejectUnknownParameters(request, Set.of());
        Reader reader = json.readValid(request, Reader.class);
        repository.add(reader);

        response.setStatus(HttpServletResponse.SC_CREATED);
        response.setHeader(
                "Location",
                request.getRequestURL() + "/" + repository.identityOf(reader)
        );
        json.write(response, reader);
    }

    @Override
    protected void doPut(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        rejectUnknownParameters(request, Set.of());
        String identity = identityFromPath(request.getPathInfo());
        Reader reader = json.readValid(request, Reader.class);

        if (!identity.equals(repository.identityOf(reader))) {
            throw new ApiException(
                    400,
                    "Identity in the body must match the URL identity"
            );
        }

        if (!repository.replace(reader)) {
            throw new ApiException(404, "Reader not found");
        }

        json.write(response, reader);
    }

    @Override
    protected void doDelete(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        rejectUnknownParameters(request, Set.of());
        String identity = identityFromPath(request.getPathInfo());

        if (!repository.removeByIdentity(identity)) {
            throw new ApiException(404, "Reader not found");
        }

        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private List<Reader> filterReaders(HttpServletRequest request) {
        List<Reader> result = repository.findAll();
        String name = request.getParameter("name");

        if (name != null) {
            List<Reader> matches =
                    repository.searchByName(name, Long.MAX_VALUE);
            result = result.stream().filter(matches::contains).toList();
        }

        String from = request.getParameter("fromBirthDate");
        String to = request.getParameter("toBirthDate");

        if ((from == null) != (to == null)) {
            throw new ApiException(
                    400,
                    "Both fromBirthDate and toBirthDate are required"
            );
        }

        if (from != null) {
            LocalDate start = parseDate("fromBirthDate", from);
            LocalDate end = parseDate("toBirthDate", to);
            List<Reader> matches =
                    repository.searchByBirthDateRange(start, end);
            result = result.stream().filter(matches::contains).toList();
        }

        return result;
    }

    private boolean hasFilters(HttpServletRequest request) {
        return request.getParameter("name") != null
                || request.getParameter("fromBirthDate") != null
                || request.getParameter("toBirthDate") != null;
    }

    private Comparator<Reader> readerComparator(
            String sort,
            SortOrder order
    ) {
        Comparator<Reader> comparator = switch (sort) {
            case "identity" -> Comparator.comparing(
                    Reader::readerTicketNumber
            );
            case "name" -> Comparator.comparing(Reader::fullName);
            case "birthDate" -> Comparator.comparing(Reader::birthDate);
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
            throw new ApiException(
                    400,
                    "Order must be ASC or DESC"
            );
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

    private LocalDate parseDate(String name, String value) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            throw new ApiException(400, name + " must use ISO date format");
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
            throw new ApiException(404, "Reader route not found");
        }
        return path.substring(1);
    }
}