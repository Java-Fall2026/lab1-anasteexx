package ua.library;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.library.model.Author;
import ua.library.model.Book;
import ua.library.model.BookGenre;
import ua.library.model.BookLoan;
import ua.library.model.LoanStatus;
import ua.library.model.Reader;
import ua.library.repository.DuplicateIdentityException;
import ua.library.repository.GenericRepository;
import ua.library.util.InvalidDataException;
import ua.library.util.LibraryUtils;
import ua.library.util.ReaderCsvLoader;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        log.info("Library demonstration started");

        LocalDate today = LocalDate.now();

        Reader reader = Reader.of(
                "R-1001", "Ivan Petrenko", today.minusYears(20)
        );
        Reader sameReader = Reader.of(
                "R-1001", "Ivan Petrenko", today.minusYears(20)
        );
        Reader otherReader = Reader.of(
                "R-1002", "Olena Kovalenko", today.minusYears(22)
        );

        Author author = Author.of("A-101", "Jane Austen", 1980);
        Book book = new Book(
                "ISBN-100", "Java Basics", author, BookGenre.FICTION, 2020
        );

        log.info("Created example reader {}", reader.readerTicketNumber());
        log.info("Created example author {}", author.authorCode());
        log.info("Created example book {}", book.isbn());

        System.out.println("Читач: " + reader);
        System.out.println("Автор: " + author);
        System.out.println("Книга: " + book);

        for (BookGenre genre : BookGenre.values()) {
            System.out.println(
                    "Жанр: " + genre + ", назва: " + genre.getDisplayName()
            );
        }

        try {
            BookGenre.valueOf("DRAMA");
        } catch (IllegalArgumentException exception) {
            System.out.println("Невідомий жанр: " + exception.getMessage());
        }

        System.out.println(
                "Опис жанру: " + LibraryUtils.genreDescription(book.genre())
        );
        System.out.println(
                "Дія для простроченої позики: "
                        + LibraryUtils.availableAction(LoanStatus.OVERDUE)
        );

        ReaderCsvLoader loader = new ReaderCsvLoader();

        GenericRepository<Reader> readerRepository =
                new GenericRepository<>(
                        Reader.class,
                        Reader::readerTicketNumber
                );

        try {
            List<Reader> loadedReaders =
                    loader.load(Path.of("data", "readers.csv"));

            System.out.println("Читачі, завантажені з CSV:");
            loadedReaders.forEach(System.out::println);

            for (Reader csvReader : loadedReaders) {
                boolean added = readerRepository.addIfAbsent(csvReader);
                System.out.println("Читача з CSV додано: " + added);
            }

            log.info("Reader CSV loaded into repository");
        } catch (IOException | InvalidDataException exception) {
            System.out.println(
                    "Не вдалося прочитати CSV: " + exception.getMessage()
            );
            log.error("Reader CSV loading failed", exception);
        }

        try {
            loader.load(Path.of("data", "missing.csv"));
        } catch (IOException | InvalidDataException exception) {
            System.out.println(
                    "Відсутній файл оброблено: " + exception.getMessage()
            );
            log.info("Missing file exception was handled");
        }

        System.out.println(
                "Читача R-3001 знайдено: "
                        + readerRepository.findByIdentity("R-3001").isPresent()
        );
        System.out.println(
                "Читача R-9999 знайдено: "
                        + readerRepository.findByIdentity("R-9999").isPresent()
        );

        try {
            readerRepository.add(
                    Reader.of(
                            "R-3001", "Duplicate Reader", today.minusYears(20)
                    )
            );
        } catch (DuplicateIdentityException exception) {
            System.out.println(
                    "Дублікат через add: " + exception.getMessage()
            );
        }

        System.out.println(
                "Дублікат через addIfAbsent: "
                        + readerRepository.addIfAbsent(
                        Reader.of(
                                "R-3001",
                                "Duplicate Reader",
                                today.minusYears(20)
                        )
                )
        );

        System.out.println(
                "Видалення наявного читача: "
                        + readerRepository.removeByIdentity("R-3002")
        );
        System.out.println(
                "Видалення відсутнього читача: "
                        + readerRepository.removeByIdentity("R-9999")
        );

        showError("Некоректний запис Reader: ", () ->
                new Reader("R-2001", "Young Reader", today.minusYears(13))
        );

        LocalDate issueDate = today.minusDays(10);
        LocalDate dueDate = today.minusDays(3);

        BookLoan loan = new BookLoan(
                book, reader, issueDate, dueDate, null, LoanStatus.ACTIVE
        );
        BookLoan sameLoan = new BookLoan(
                book, sameReader, issueDate, dueDate, null, LoanStatus.ACTIVE
        );
        BookLoan differentLoan = new BookLoan(
                book, otherReader, issueDate, dueDate, null, LoanStatus.ACTIVE
        );

        try {
            loan.setReturnDate(issueDate.minusDays(1));
        } catch (IllegalArgumentException exception) {
            System.out.println(
                    "Некоректну дату повернення відхилено: "
                            + exception.getMessage()
            );
            log.warn("Invalid return date was rejected", exception);
        }

        loan.setReturnDate(dueDate.plusDays(2));
        loan.setStatus(LoanStatus.RETURNED);

        System.out.println("Позика: " + loan);
        System.out.println("Тривалість позики: " + LibraryUtils.loanDays(loan));
        System.out.println(
                "Днів прострочення: " + LibraryUtils.overdueDays(loan)
        );

        System.out.println("reader == sameReader: " + (reader == sameReader));
        System.out.println(
                "reader.equals(sameReader): " + reader.equals(sameReader)
        );
        System.out.println("Хеш-код reader: " + reader.hashCode());
        System.out.println("Хеш-код sameReader: " + sameReader.hashCode());
        System.out.println("loan.equals(sameLoan): " + loan.equals(sameLoan));
        System.out.println(
                "loan.equals(differentLoan): " + loan.equals(differentLoan)
        );

        System.out.println("Record Reader: " + reader);
        System.out.println("Record Author: " + author);
        System.out.println("Record Book: " + book);

        GenericRepository<Author> authorRepository =
                new GenericRepository<>(
                        Author.class,
                        Author::authorCode
                );
        authorRepository.add(author);
        System.out.println(
                "Автора знайдено: "
                        + authorRepository.findByIdentity("A-101").isPresent()
        );

        GenericRepository<Book> bookRepository =
                new GenericRepository<>(
                        Book.class,
                        Book::isbn
                );
        bookRepository.add(book);
        System.out.println(
                "Книгу знайдено: "
                        + bookRepository.findByIdentity("ISBN-100").isPresent()
        );

        GenericRepository<BookLoan> loanRepository =
                new GenericRepository<>(
                        BookLoan.class,
                        item -> item.getBook().isbn() + "|"
                                + item.getReader().readerTicketNumber() + "|"
                                + item.getIssueDate()
                );
        loanRepository.add(loan);
        System.out.println(
                "Кількість позик у репозиторії: " + loanRepository.size()
        );
        Lab5Demo.run();
        Lab6Demo.run();

        log.info("Library demonstration finished");
    }

    private static void showError(String label, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException exception) {
            System.out.println(label + exception.getMessage());
        }
    }
}