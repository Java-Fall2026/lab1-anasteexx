package ua.library;

import ua.library.model.Author;
import ua.library.model.Book;
import ua.library.model.BookGenre;
import ua.library.model.BookLoan;
import ua.library.model.LoanStatus;
import ua.library.model.Reader;
import ua.library.util.LibraryUtils;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import java.time.LocalDate;

public class Main {

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        LocalDate today = LocalDate.now();

        Reader reader = Reader.of(
                "R-1001", "Ivan Petrenko", today.minusYears(20)
        );
        Reader sameReader = Reader.of(
                "R-1001", "Ivan Petrenko", today.minusYears(20)
        );

        Author author = Author.of("A-101", "Jane Austen", 1980);
        Book book = new Book(
                "ISBN-100", "Java Basics", author, BookGenre.FICTION, 2020
        );

        LocalDate issueDate = today.minusDays(10);
        LocalDate dueDate = today.minusDays(3);

        BookLoan loan = new BookLoan(
                book, reader, issueDate, dueDate, null, LoanStatus.ACTIVE
        );

        System.out.println("Номер читацького квитка: " + reader.readerTicketNumber());
        System.out.println("Назва книги: " + book.title());
        System.out.println("Жанр книги: " + book.genre());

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
                "Дія для активної позики: "
                        + LibraryUtils.availableAction(loan.getStatus())
        );
        System.out.println(
                "Дія для простроченої позики: "
                        + LibraryUtils.availableAction(LoanStatus.OVERDUE)
        );

        showError("Некоректний запис Reader: ", () ->
                new Reader("R-2001", "Young Reader", today.minusYears(13))
        );

        showError("Некоректна дата повернення: ", () ->
                loan.setReturnDate(issueDate.minusDays(1))
        );

        loan.setReturnDate(dueDate.plusDays(2));
        loan.setStatus(LoanStatus.RETURNED);

        System.out.println("Позика після зміни статусу: " + loan);
        System.out.println("Тривалість позики: " + LibraryUtils.loanDays(loan));
        System.out.println("Днів прострочення: " + LibraryUtils.overdueDays(loan));

        System.out.println("reader == sameReader: " + (reader == sameReader));
        System.out.println("reader.equals(sameReader): " + reader.equals(sameReader));
        System.out.println("Хеш-код reader: " + reader.hashCode());
        System.out.println("Хеш-код sameReader: " + sameReader.hashCode());

        System.out.println("Record Reader: " + reader);
        System.out.println("Record Author: " + author);
        System.out.println("Record Book: " + book);

        // ValidationHelper is package-private in ua.library.util.
        // ValidationHelper.requireNotBlank("value", "Field");

        // LibraryUtils has a private constructor.
        // new LibraryUtils();
    }

    private static void showError(String label, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException exception) {
            System.out.println(label + exception.getMessage());
        }
    }
}