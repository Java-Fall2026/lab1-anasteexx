package ua.library.repository;

import org.junit.jupiter.api.Test;
import ua.library.model.Author;
import ua.library.model.Book;
import ua.library.model.BookGenre;
import ua.library.model.Reader;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryRepositoriesTest {

    @Test
    void readersHaveNaturalOrder() {
        ReaderRepository repository = new ReaderRepository();
        Reader second = reader("R-2", "Second Reader", "2000-01-01");
        Reader first = reader("R-1", "First Reader", "2000-01-01");

        List<Reader> result = new ArrayList<>(List.of(second, first));
        Collections.sort(result);

        assertEquals(List.of("R-1", "R-2"),
                result.stream().map(Reader::readerTicketNumber).toList());
    }

    @Test
    void booksHaveNaturalOrder() {
        Book first = book("ISBN-1", "First", "A-1", "Author", 1980,
                BookGenre.FICTION, 2020);
        Book second = book("ISBN-2", "Second", "A-2", "Author", 1980,
                BookGenre.FICTION, 2021);

        List<Book> result = new ArrayList<>(List.of(second, first));
        Collections.sort(result);

        assertEquals(List.of("ISBN-1", "ISBN-2"),
                result.stream().map(Book::isbn).toList());
    }

    @Test
    void readerSortUsesBirthDateAndName() {
        ReaderRepository repository = new ReaderRepository();
        repository.add(reader("R-1", "Anna Reader", "2000-01-01"));
        repository.add(reader("R-2", "Zoe Reader", "2000-01-01"));

        assertEquals(
                "Zoe Reader",
                repository.sortByBirthDateDescendingThenName().getFirst().fullName()
        );
    }

    @Test
    void identitySortWorksInBothDirections() {
        ReaderRepository repository = new ReaderRepository();
        repository.add(reader("R-1", "One Reader", "2000-01-01"));
        repository.add(reader("R-2", "Two Reader", "2001-01-01"));

        List<Reader> ascending =
                repository.findAllSortedByIdentity(SortOrder.ASC);
        List<Reader> descending =
                repository.findAllSortedByIdentity(SortOrder.DESC);

        assertEquals(List.of("R-1", "R-2"),
                ascending.stream().map(Reader::readerTicketNumber).toList());
        assertEquals(List.of("R-2", "R-1"),
                descending.stream().map(Reader::readerTicketNumber).toList());
    }

    @Test
    void treeSetKeepsOnlyOneBookWhenComparatorSeesThemAsEqual() {
        Book first = book("ISBN-1", "First", "A-1", "Author One", 1980,
                BookGenre.FICTION, 2020);
        Book second = book("ISBN-2", "Second", "A-2", "Author Two", 1980,
                BookGenre.FICTION, 2021);

        TreeSet<Book> books = new TreeSet<>(
                java.util.Comparator.comparing(Book::genre)
        );
        books.add(first);
        books.add(second);

        assertFalse(first.equals(second));
        assertEquals(1, books.size());
    }

    @Test
    void readerSearchByNameFindsMatchingReader() {
        ReaderRepository repository = new ReaderRepository();
        repository.add(reader("R-1", "Anna Melnyk", "2000-01-01"));
        repository.add(reader("R-2", "Ivan Petrenko", "2001-01-01"));

        assertEquals(1, repository.searchByName("anna", 10).size());
    }

    @Test
    void readerSearchByDateRangeExcludesDatesOutsideRange() {
        ReaderRepository repository = new ReaderRepository();
        repository.add(reader("R-1", "Anna Reader", "1998-01-01"));
        repository.add(reader("R-2", "Ivan Reader", "2000-01-01"));
        repository.add(reader("R-3", "Zoe Reader", "2002-01-01"));

        assertEquals(
                List.of("R-2"),
                repository.searchByBirthDateRange(
                        LocalDate.of(1999, 1, 1),
                        LocalDate.of(2001, 1, 1)
                ).stream().map(Reader::readerTicketNumber).toList()
        );
    }

    @Test
    void readerSearchWithTwoConditionsRequiresBoth() {
        ReaderRepository repository = new ReaderRepository();
        repository.add(reader("R-1", "Anna Reader", "1998-01-01"));
        repository.add(reader("R-2", "Andrii Reader", "2002-01-01"));

        assertEquals(
                List.of("R-1"),
                repository.searchByNamePrefixAndBirthDateBefore(
                        "An", LocalDate.of(2001, 1, 1)
                ).stream().map(Reader::readerTicketNumber).toList()
        );
    }

    @Test
    void bookSearchByTitleFindsMatchingBook() {
        BookRepository repository = new BookRepository();
        repository.add(book("ISBN-1", "Java Basics", "A-1", "Author",
                1980, BookGenre.FICTION, 2020));
        repository.add(book("ISBN-2", "History", "A-2", "Writer",
                1970, BookGenre.HISTORY, 2010));

        assertEquals(1, repository.searchByTitle("java", 10).size());
    }

    @Test
    void bookSearchByYearRangeExcludesOutOfRangeBooks() {
        BookRepository repository = new BookRepository();
        repository.add(book("ISBN-1", "Old Book", "A-1", "Author One",
                1900, BookGenre.HISTORY, 1949));
        repository.add(book("ISBN-2", "New Book", "A-2", "Author Two",
                1900, BookGenre.FICTION, 2020));

        assertEquals(
                List.of("ISBN-2"),
                repository.searchByPublishedYearRange(1950, 2025)
                        .stream().map(Book::isbn).toList()
        );
    }

    @Test
    void bookSearchWithGenreAndAuthorRequiresBothConditions() {
        BookRepository repository = new BookRepository();
        repository.add(book("ISBN-1", "Matching", "A-1", "Author One",
                1980, BookGenre.FICTION, 2020));
        repository.add(book("ISBN-2", "Wrong Genre", "A-1", "Author One",
                1980, BookGenre.HISTORY, 2020));
        repository.add(book("ISBN-3", "Wrong Author", "A-2", "Author Two",
                1980, BookGenre.FICTION, 2020));

        assertEquals(
                List.of("ISBN-1"),
                repository.searchByGenreAndAuthorCode(BookGenre.FICTION, "A-1")
                        .stream().map(Book::isbn).toList()
        );
    }

    @Test
    void searchForMissingBookReturnsEmptyOptional() {
        BookRepository repository = new BookRepository();

        assertTrue(repository.findFirstByIsbn("ISBN-404").isEmpty());
    }

    @Test
    void readerGroupingCountsExpectedReaders() {
        ReaderRepository repository = new ReaderRepository();
        repository.add(reader("R-1", "One Reader", "1998-01-01"));
        repository.add(reader("R-2", "Two Reader", "1999-01-01"));
        repository.add(reader("R-3", "Three Reader", "2001-01-01"));

        assertEquals(2, repository.groupByBirthDecade().size());
        assertEquals(2L, repository.countByBirthDecade().get(1990));
    }

    @Test
    void aggregationOnEmptyRepositoryReturnsZeroCount() {
        ReaderRepository repository = new ReaderRepository();

        assertEquals(0, repository.birthYearStatistics().getCount());
    }

    @Test
    void streamCannotBeReusedAfterItWasConsumed() {
        ReaderRepository repository = new ReaderRepository();
        repository.add(reader("R-1", "One Reader", "2000-01-01"));

        Stream<Reader> stream = repository.stream();
        stream.count();

        assertThrows(IllegalStateException.class, stream::count);
    }

    private static Reader reader(
            String ticket, String name, String birthDate
    ) {
        return Reader.of(ticket, name, LocalDate.parse(birthDate));
    }

    private static Book book(
            String isbn,
            String title,
            String authorCode,
            String authorName,
            int authorBirthYear,
            BookGenre genre,
            int publishedYear
    ) {
        Author author = Author.of(authorCode, authorName, authorBirthYear);
        return new Book(isbn, title, author, genre, publishedYear);
    }
}