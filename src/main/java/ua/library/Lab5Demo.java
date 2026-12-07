package ua.library;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.library.model.Author;
import ua.library.model.Book;
import ua.library.model.BookGenre;
import ua.library.model.Reader;
import ua.library.repository.BookRepository;
import ua.library.repository.ReaderRepository;
import ua.library.repository.SortOrder;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.TreeSet;
import java.util.stream.Stream;

public final class Lab5Demo {
    private static final Logger log = LoggerFactory.getLogger(Lab5Demo.class);

    private Lab5Demo() {
    }

    public static void run() {
        log.info("Lab 5 demonstration started");

        ReaderRepository readers = new ReaderRepository();
        Reader reader1 = Reader.of(
                "R-5101", "Ivan Petrenko", LocalDate.of(2000, 3, 15)
        );
        Reader reader2 = Reader.of(
                "R-5102", "Anna Melnyk", LocalDate.of(1998, 7, 24)
        );
        Reader reader3 = Reader.of(
                "R-5103", "Andrii Ivanenko", LocalDate.of(2002, 11, 9)
        );

        readers.addAll(java.util.List.of(reader1, reader2, reader3));

        System.out.println("\n--- Сортування читачів ---");
        System.out.println("Природний порядок: " + readers.sortNaturally());
        System.out.println(
                "За датою народження та ім’ям: "
                        + readers.sortByBirthDateDescendingThenName()
        );
        System.out.println(
                "За identity зростанням: "
                        + readers.findAllSortedByIdentity(SortOrder.ASC)
        );
        System.out.println(
                "За identity спаданням: "
                        + readers.findAllSortedByIdentity(SortOrder.DESC)
        );

        System.out.println("\n--- Пошук читачів ---");
        System.out.println("За іменем: " + readers.searchByName("an", 10));
        System.out.println(
                "За діапазоном дат: "
                        + readers.searchByBirthDateRange(
                        LocalDate.of(1998, 1, 1),
                        LocalDate.of(2001, 1, 1)
                )
        );
        System.out.println(
                "За префіксом і датою: "
                        + readers.searchByNamePrefixAndBirthDateBefore(
                        "A", LocalDate.of(2003, 1, 1)
                )
        );
        System.out.println(
                "Пошук відсутнього читача: "
                        + readers.findFirstByTicketNumber("R-9999")
                        .map(Reader::fullName)
                        .orElse("Читача не знайдено")
        );

        System.out.println("\n--- Групування читачів ---");
        System.out.println("За десятиліттям народження: " + readers.groupByBirthDecade());
        System.out.println("Кількість у групах: " + readers.countByBirthDecade());
        System.out.println("Статистика років народження: " + readers.birthYearStatistics());

        BookRepository books = new BookRepository();
        Author austen = Author.of("A-601", "Jane Austen", 1980);
        Author orwell = Author.of("A-602", "George Orwell", 1903);
        Author herbert = Author.of("A-603", "Frank Herbert", 1920);

        Book book1 = new Book(
                "ISBN-601", "Java Basics", austen, BookGenre.FICTION, 2020
        );
        Book book2 = new Book(
                "ISBN-602", "Animal Farm", orwell, BookGenre.FICTION, 1949
        );
        Book book3 = new Book(
                "ISBN-603", "Dune", herbert, BookGenre.SCIENCE, 1965
        );

        books.addAll(java.util.List.of(book1, book2, book3));

        System.out.println("\n--- Сортування книг ---");
        System.out.println("Природний порядок: " + books.sortNaturally());
        System.out.println("За автором і роком: " + books.sortByAuthorAndYear());
        System.out.println(
                "За identity зростанням: "
                        + books.findAllSortedByIdentity(SortOrder.ASC)
        );
        System.out.println(
                "За identity спаданням: "
                        + books.findAllSortedByIdentity(SortOrder.DESC)
        );

        System.out.println("\n--- Пошук книг ---");
        System.out.println("За назвою: " + books.searchByTitle("java", 10));
        System.out.println(
                "За діапазоном років: "
                        + books.searchByPublishedYearRange(1950, 2025)
        );
        System.out.println(
                "За жанром і кодом автора: "
                        + books.searchByGenreAndAuthorCode(
                        BookGenre.FICTION, "A-601"
                )
        );
        System.out.println(
                "Пошук відсутньої книги: "
                        + books.findFirstByIsbn("ISBN-9999")
                        .map(Book::title)
                        .orElse("Книгу не знайдено")
        );

        System.out.println("\n--- Групування книг ---");
        System.out.println("За жанром: " + books.groupByGenre());
        System.out.println("Кількість за жанрами: " + books.countByGenre());
        System.out.println("Статистика років видання: " + books.publishedYearStatistics());

        System.out.println("\n--- TreeSet з власним компаратором ---");
        TreeSet<Book> booksByGenre = new TreeSet<>(
                Comparator.comparing(Book::genre)
        );
        booksByGenre.add(book1);
        booksByGenre.add(book2);
        System.out.println("Два різні книги одного жанру дали елементів: "
                + booksByGenre.size());

        System.out.println("\n--- Повторне використання Stream ---");
        Stream<Reader> oneUseStream = readers.stream();
        System.out.println("Кількість читачів у Stream: " + oneUseStream.count());

        try {
            oneUseStream.count();
        } catch (IllegalStateException exception) {
            log.error("A consumed stream cannot be reused", exception);
            System.out.println("Повторне використання Stream спричинило IllegalStateException");
        }

        ReaderRepository emptyReaders = new ReaderRepository();
        System.out.println(
                "Кількість читачів у порожньому репозиторії: "
                        + emptyReaders.birthYearStatistics().getCount()
        );

        log.info("Lab 5 demonstration finished");
    }
}