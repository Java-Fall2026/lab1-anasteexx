package ua.library.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.library.model.Book;
import ua.library.model.BookGenre;

import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class BookRepository extends GenericRepository<Book> {
    private static final Logger log =
            LoggerFactory.getLogger(BookRepository.class);

    public BookRepository() {
        super("Book", Book::isbn);
    }

    public List<Book> sortNaturally() {
        List<Book> result = findAllSorted(Comparator.naturalOrder());
        log.info("Sorted books by natural order; found {}", result.size());
        return result;
    }

    public List<Book> sortByAuthorAndYear() {
        Comparator<Book> comparator =
                Comparator.comparing((Book book) -> book.author().name())
                        .thenComparing(
                                Comparator.comparingInt(Book::publishedYear)
                                        .reversed()
                        )
                        .thenComparing(Book::title);

        List<Book> result = findAllSorted(comparator);
        log.info("Sorted books by author and publication year; found {}",
                result.size());
        return result;
    }

    public List<Book> searchByTitle(String text, long limit) {
        String query = requireText(text, "Title search text")
                .toLowerCase(Locale.ROOT);

        List<Book> result = stream()
                .filter(book -> book.title()
                        .toLowerCase(Locale.ROOT)
                        .contains(query))
                .sorted(Comparator.naturalOrder())
                .distinct()
                .limit(limit)
                .toList();

        return logSearch("title contains '" + text + "'", result);
    }

    public List<Book> searchByPublishedYearRange(int from, int to) {
        if (from > to) {
            throw new IllegalArgumentException(
                    "Start year must not be after end year"
            );
        }

        List<Book> result = stream()
                .filter(book -> book.publishedYear() >= from
                        && book.publishedYear() <= to)
                .sorted(Comparator.comparingInt(Book::publishedYear))
                .toList();

        return logSearch(
                "published year range " + from + " to " + to,
                result
        );
    }

    public List<Book> searchByGenreAndAuthorCode(
            BookGenre genre,
            String authorCode
    ) {
        Objects.requireNonNull(genre, "Genre must not be null");
        String code = requireText(authorCode, "Author code");

        List<Book> result = stream()
                .filter(book -> book.genre() == genre)
                .filter(book -> book.author().authorCode().equals(code))
                .sorted(Comparator.naturalOrder())
                .toList();

        return logSearch(
                "genre " + genre + " and author code " + code,
                result
        );
    }

    public Optional<Book> findFirstByIsbn(String isbn) {
        String identity = requireText(isbn, "ISBN");

        Optional<Book> result = stream()
                .filter(book -> book.isbn().equals(identity))
                .findFirst();

        if (result.isEmpty()) {
            log.warn("Book search by ISBN {} found no result", identity);
        } else {
            log.info("Book search by ISBN {} found one result", identity);
        }

        return result;
    }

    public List<String> findDistinctAuthorNames(String text, long limit) {
        String query = requireText(text, "Author search text")
                .toLowerCase(Locale.ROOT);

        List<String> result = stream()
                .filter(book -> book.author().name()
                        .toLowerCase(Locale.ROOT)
                        .contains(query))
                .map(book -> book.author().name())
                .distinct()
                .sorted()
                .limit(limit)
                .toList();

        return logSearch(
                "distinct author names containing '" + text + "'",
                result
        );
    }

    public Map<BookGenre, List<Book>> groupByGenre() {
        Map<BookGenre, List<Book>> result = stream()
                .collect(Collectors.groupingBy(Book::genre));

        log.info("Grouped books into {} genres", result.size());
        return result;
    }

    public Map<BookGenre, Long> countByGenre() {
        Map<BookGenre, Long> result = stream()
                .collect(Collectors.groupingBy(
                        Book::genre,
                        Collectors.counting()
                ));

        log.info("Counted books in {} genres", result.size());
        return result;
    }

    public IntSummaryStatistics publishedYearStatistics() {
        IntSummaryStatistics result = stream()
                .mapToInt(Book::publishedYear)
                .summaryStatistics();

        log.info("Calculated publication-year statistics for {} books",
                result.getCount());
        return result;
    }

    private <E> List<E> logSearch(String criteria, List<E> result) {
        if (result.isEmpty()) {
            log.warn("Book search by {} found no results", criteria);
        } else {
            log.info("Book search by {} found {} results",
                    criteria, result.size());
        }

        return result;
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " must not be blank"
            );
        }
        return value;
    }
}