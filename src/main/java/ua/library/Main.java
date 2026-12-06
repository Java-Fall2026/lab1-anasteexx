package ua.library;

import ua.common.BaseEntity;
import ua.library.model.Author;
import ua.library.model.Book;
import ua.library.model.BookLoan;
import ua.library.model.Reader;
import ua.library.util.LibraryUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Main {

    public static void main(String[] args) {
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
                "ISBN-100", "Java Basics", author, "  fiction ", 2020
        );

        LocalDate issueDate = today.minusDays(10);
        LocalDate dueDate = today.minusDays(3);

        BookLoan loan = new BookLoan(
                book, reader, issueDate, dueDate, null, " active "
        );
        BookLoan sameLoan = new BookLoan(
                book, sameReader, issueDate, dueDate, null, "ACTIVE"
        );
        BookLoan differentLoan = new BookLoan(
                book, otherReader, issueDate, dueDate, null, "ACTIVE"
        );

        System.out.println("Reader created by factory: " + reader);
        System.out.println("Author created by factory: " + author);
        System.out.println("Book created by constructor: " + book);
        System.out.println("Loan created by constructor: " + loan);

        System.out.println(
                "Uppercase normalization: "
                        + LibraryUtils.normalizeUppercase("  kbp ")
        );
        System.out.println(
                "Email normalization: "
                        + LibraryUtils.normalizeEmail("Ivan@MAIL.com")
        );
        System.out.println("Normalized genre: " + book.getGenre());
        System.out.println("Normalized status: " + loan.getStatus());

        showError("Invalid reader: ", () ->
                Reader.of("R-2001", "Young Reader", today.minusYears(13))
        );

        showError("Invalid genre: ", () ->
                new Book("ISBN-200", "Unknown Book", author, "DRAMA", 2020)
        );

        showError("Invalid due date: ", () ->
                new BookLoan(
                        book, reader, today.minusDays(2),
                        today.minusDays(3), null, "ACTIVE"
                )
        );

        showError("Invalid return-date setter: ", () ->
                loan.setReturnDate(issueDate.minusDays(1))
        );

        loan.setReturnDate(dueDate.plusDays(2));
        loan.setStatus("returned");

        System.out.println("Loan after valid setters: " + loan);
        System.out.println("Loan days: " + LibraryUtils.loanDays(loan));
        System.out.println("Overdue days: " + LibraryUtils.overdueDays(loan));

        System.out.println("loan == sameLoan: " + (loan == sameLoan));
        System.out.println("loan.equals(sameLoan): " + loan.equals(sameLoan));
        System.out.println("loan hashCode: " + loan.hashCode());
        System.out.println("sameLoan hashCode: " + sameLoan.hashCode());
        System.out.println(
                "loan.equals(differentLoan): " + loan.equals(differentLoan)
        );

        ProtectedAccessDemo protectedAccessDemo =
                new ProtectedAccessDemo();
        System.out.println(
                "Protected createdAt accessed by subclass: "
                        + protectedAccessDemo.readCreatedAt()
        );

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

    private static class ProtectedAccessDemo extends BaseEntity {

        private LocalDateTime readCreatedAt() {
            return createdAt;
        }
    }
}