package ua.library.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.library.model.Author;
import ua.library.model.Book;
import ua.library.model.BookGenre;
import ua.library.model.BookLoan;
import ua.library.model.LoanStatus;
import ua.library.model.Reader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReaderCsvLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    void createsValidReader() {
        Reader reader = new Reader(
                "R-4001", "Olena Marchenko", LocalDate.now().minusYears(20)
        );

        assertEquals("R-4001", reader.readerTicketNumber());
    }

    @Test
    void createsValidAuthor() {
        Author author = Author.of("A-201", "Jane Austen", 1980);

        assertEquals("Jane Austen", author.name());
    }

    @Test
    void createsValidBook() {
        Author author = Author.of("A-202", "George Orwell", 1903);
        Book book = new Book(
                "ISBN-201", "Animal Farm", author, BookGenre.FICTION, 1945
        );

        assertEquals(BookGenre.FICTION, book.genre());
    }

    @Test
    void rejectsRowWithWrongNumberOfFields() {
        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> ReaderCsvLoader.parseLine("R-4002,Missing Date", 4)
        );

        assertTrue(exception.getMessage().contains("line 4"));
    }

    @Test
    void wrapsInvalidDateWithLineNumberAndCause() {
        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> ReaderCsvLoader.parseLine(
                        "R-4003,Invalid Date,not-a-date", 5
                )
        );

        assertTrue(exception.getMessage().contains("line 5"));
        assertTrue(exception.getCause() instanceof DateTimeParseException);
    }

    @Test
    void wrapsDomainValidationErrorWithLineNumberAndCause() {
        String underageReader =
                "R-4004,Young Reader," + LocalDate.now().minusYears(13);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> ReaderCsvLoader.parseLine(underageReader, 6)
        );

        assertTrue(exception.getMessage().contains("line 6"));
        assertTrue(exception.getCause() instanceof IllegalArgumentException);
    }

    @Test
    void skipsInvalidRowsAndContinuesReading() throws Exception {
        Path csv = tempDir.resolve("readers.csv");
        String content = """
                readerTicketNumber,fullName,birthDate
                R-5001,Olena Marchenko,2000-03-15
                R-5002,Invalid Date,not-a-date
                R-5003,Andrii Melnyk,1998-07-24
                """;
        Files.writeString(csv, content, StandardCharsets.UTF_8);

        List<Reader> readers = new ReaderCsvLoader().load(csv);

        assertEquals(2, readers.size());
        assertEquals("R-5003", readers.get(1).readerTicketNumber());
    }

    @Test
    void missingFileThrowsIOException() {
        Path missingFile = tempDir.resolve("missing.csv");

        assertThrows(
                IOException.class,
                () -> new ReaderCsvLoader().load(missingFile)
        );
    }

    @Test
    void calculatesLoanDays() {
        BookLoan loan = createLoan(null, LoanStatus.ACTIVE);

        assertEquals(7, LibraryUtils.loanDays(loan));
    }

    @Test
    void calculatesOverdueDays() {
        LocalDate dueDate = LocalDate.now().minusDays(3);
        BookLoan loan = createLoan(dueDate.plusDays(2), LoanStatus.RETURNED);

        assertEquals(2, LibraryUtils.overdueDays(loan));
    }

    private BookLoan createLoan(LocalDate returnDate, LoanStatus status) {
        LocalDate today = LocalDate.now();
        Reader reader = new Reader(
                "R-6001", "Ivan Petrenko", today.minusYears(20)
        );
        Author author = Author.of("A-301", "Jane Austen", 1980);
        Book book = new Book(
                "ISBN-301", "Java Basics", author, BookGenre.FICTION, 2020
        );

        return new BookLoan(
                book,
                reader,
                today.minusDays(10),
                today.minusDays(3),
                returnDate,
                status
        );
    }
}