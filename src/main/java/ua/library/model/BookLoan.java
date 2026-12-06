package ua.library.model;

import ua.library.util.LibraryUtils;

import java.time.LocalDate;
import java.util.Objects;

public class BookLoan {

    private final Book book;
    private final Reader reader;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private LoanStatus status;

    public BookLoan(
            Book book,
            Reader reader,
            LocalDate issueDate,
            LocalDate dueDate,
            LocalDate returnDate,
            LoanStatus status
    ) {
        this.book = LibraryUtils.requireNotNull(book, "Loan book");
        this.reader = LibraryUtils.requireNotNull(reader, "Loan reader");
        this.issueDate = LibraryUtils.validateIssueDate(issueDate);
        this.dueDate = LibraryUtils.validateDueDate(dueDate, this.issueDate);
        setReturnDate(returnDate);
        setStatus(status);
    }

    public Book getBook() {
        return book;
    }

    public Reader getReader() {
        return reader;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public final void setReturnDate(LocalDate returnDate) {
        this.returnDate = LibraryUtils.validateReturnDate(returnDate, issueDate);
    }

    public final void setStatus(LoanStatus status) {
        this.status = LibraryUtils.requireNotNull(status, "Loan status");
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;

        BookLoan bookLoan = (BookLoan) object;
        return book.equals(bookLoan.book)
                && reader.equals(bookLoan.reader)
                && issueDate.equals(bookLoan.issueDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(book, reader, issueDate);
    }

    @Override
    public String toString() {
        return "BookLoan{"
                + "book=" + book
                + ", reader=" + reader
                + ", issueDate=" + issueDate
                + ", dueDate=" + dueDate
                + ", returnDate=" + returnDate
                + ", status=" + status
                + '}';
    }
}