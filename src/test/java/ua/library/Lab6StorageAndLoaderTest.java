package ua.library;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.library.config.AppConfig;
import ua.library.loader.DataLoader;
import ua.library.loader.LoadResult;
import ua.library.model.Author;
import ua.library.model.Book;
import ua.library.model.BookGenre;
import ua.library.model.Reader;
import ua.library.repository.BookRepository;
import ua.library.repository.ReaderRepository;
import ua.library.storage.FileStorage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Lab6StorageAndLoaderTest {
    @TempDir
    Path tempDir;

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    void jsonSaveAndLoadReturnsSameReaders() throws IOException {
        FileStorage<Reader> storage = new FileStorage<>(Reader.class);
        Path file = tempDir.resolve("readers.json");
        List<Reader> expected = List.of(
                reader("R-1001", "Olena Reader", "2000-01-01")
        );

        storage.save(file, expected);

        assertEquals(expected, storage.load(file));
    }

    @Test
    void yamlSaveAndLoadReturnsSameBooks() throws IOException {
        FileStorage<Book> storage = new FileStorage<>(Book.class);
        Path file = tempDir.resolve("books.yaml");
        List<Book> expected = List.of(validBook("ISBN-101", "Java Basics"));

        storage.save(file, expected);

        assertEquals(expected, storage.load(file));
    }

    @Test
    void savedReaderDateUsesIsoStringFormat() throws IOException {
        FileStorage<Reader> storage = new FileStorage<>(Reader.class);
        Path file = tempDir.resolve("readers.json");

        storage.save(
                file,
                List.of(reader("R-1001", "Olena Reader", "2000-01-02"))
        );

        String content = Files.readString(file);
        assertTrue(content.contains("2000-01-02"));
        assertFalse(content.contains("[2000,1,2]"));
    }

    @Test
    void unknownExtensionThrowsException() {
        FileStorage<Reader> storage = new FileStorage<>(Reader.class);

        assertThrows(
                IllegalArgumentException.class,
                () -> storage.load(tempDir.resolve("readers.txt"))
        );
    }

    @Test
    void readerStandardConstraintsReportInvalidFields() {
        Reader invalid = reader("bad-ticket", "A", "2027-01-01");

        Set<String> fields = validator.validate(invalid).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());

        assertTrue(fields.contains("readerTicketNumber"));
        assertTrue(fields.contains("fullName"));
        assertTrue(fields.contains("birthDate"));
    }

    @Test
    void bookStandardConstraintsReportInvalidFields() {
        Book invalid = new Book(
                "",
                "A",
                author("A-101", "Test Author", 1980),
                BookGenre.FICTION,
                -1
        );

        Set<String> fields = validator.validate(invalid).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());

        assertTrue(fields.contains("isbn"));
        assertTrue(fields.contains("title"));
        assertTrue(fields.contains("publishedYear"));
    }

    @Test
    void customPublicationConstraintAcceptsValidBookAndRejectsInvalidBook() {
        Book valid = validBook("ISBN-101", "Valid Book");
        Book invalid = new Book(
                "ISBN-102",
                "Invalid Year",
                author("A-102", "Test Author", 1980),
                BookGenre.FICTION,
                1979
        );

        assertTrue(validator.validate(valid).isEmpty());
        assertTrue(validator.validate(invalid).stream()
                .anyMatch(violation ->
                        violation.getPropertyPath().toString()
                                .equals("publishedYear")));
    }

    @Test
    void loaderAddsValidRecordsAndRejectsInvalidRecords() throws IOException {
        FileStorage<Reader> storage = new FileStorage<>(Reader.class);
        Path file = tempDir.resolve("mixed.json");
        storage.save(file, List.of(
                reader("R-1001", "Valid Reader", "2000-01-01"),
                reader("R-1002", "A", "2000-01-01")
        ));

        ReaderRepository repository = new ReaderRepository();
        DataLoader<Reader> loader =
                new DataLoader<>(storage, repository, validator);

        LoadResult result = loader.load(file);

        assertEquals(2, result.recordsRead());
        assertEquals(1, result.recordsAdded());
        assertEquals(1, result.recordsRejected());
        assertEquals(1, repository.size());
    }

    @Test
    void loaderRejectsDuplicateIdentityInsteadOfThrowing() throws IOException {
        FileStorage<Reader> storage = new FileStorage<>(Reader.class);
        Path file = tempDir.resolve("duplicates.json");
        storage.save(file, List.of(
                reader("R-1001", "First Reader", "2000-01-01"),
                reader("R-1001", "Second Reader", "2001-01-01")
        ));

        ReaderRepository repository = new ReaderRepository();
        DataLoader<Reader> loader =
                new DataLoader<>(storage, repository, validator);

        LoadResult result = loader.load(file);

        assertEquals(1, result.recordsAdded());
        assertEquals(1, result.recordsRejected());
        assertEquals(1, repository.size());
    }

    @Test
    void loaderHandlesBrokenJsonWithoutThrowing() throws IOException {
        Path file = tempDir.resolve("broken.json");
        Files.writeString(file, "[{\"readerTicketNumber\": ");

        DataLoader<Reader> loader = new DataLoader<>(
                new FileStorage<>(Reader.class),
                new ReaderRepository(),
                validator
        );

        LoadResult result = loader.load(file);

        assertEquals(0, result.recordsRead());
        assertEquals(1, result.recordsRejected());
    }

    @Test
    void loaderHandlesMissingFileWithoutThrowing() {
        Path file = tempDir.resolve("missing.json");

        DataLoader<Book> loader = new DataLoader<>(
                new FileStorage<>(Book.class),
                new BookRepository(),
                validator
        );

        LoadResult result = loader.load(file);

        assertEquals(0, result.recordsRead());
        assertEquals(1, result.recordsRejected());
    }

    @Test
    void missingPropertiesKeyIsNamedInException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> AppConfig.requireValue(new Properties(), "books.file")
        );

        assertTrue(exception.getMessage().contains("books.file"));
    }

    private static Reader reader(
            String ticket,
            String name,
            String birthDate
    ) {
        return new Reader(ticket, name, LocalDate.parse(birthDate));
    }

    private static Book validBook(String isbn, String title) {
        return new Book(
                isbn,
                title,
                author("A-101", "Test Author", 1980),
                BookGenre.FICTION,
                2020
        );
    }

    private static Author author(String code, String name, int birthYear) {
        return Author.of(code, name, birthYear);
    }
}