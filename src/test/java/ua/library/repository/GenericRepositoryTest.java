package ua.library.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.library.model.Author;
import ua.library.model.Reader;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class GenericRepositoryTest {

    @Test
    @DisplayName("Add and find an item by identity")
    void addAndFindByIdentity() {
        GenericRepository<Reader> repository =
                new GenericRepository<>(Reader.class, Reader::readerTicketNumber);
        Reader reader = reader("R-1");

        repository.add(reader);

        assertEquals(Optional.of(reader), repository.findByIdentity("R-1"));
    }

    @Test
    @DisplayName("Return an empty Optional when identity is missing")
    void findMissingIdentity() {
        GenericRepository<Reader> repository =
                new GenericRepository<>(Reader.class, Reader::readerTicketNumber);

        assertTrue(repository.findByIdentity("R-404").isEmpty());
    }

    @Test
    @DisplayName("Reject duplicate identity")
    void rejectDuplicateIdentity() {
        GenericRepository<Reader> repository =
                new GenericRepository<>(Reader.class, Reader::readerTicketNumber);
        repository.add(reader("R-1"));

        DuplicateIdentityException exception = assertThrows(
                DuplicateIdentityException.class,
                () -> repository.add(reader("R-1"))
        );

        assertTrue(exception.getMessage().contains("R-1"));
        assertTrue(exception.getMessage().contains("Reader"));
    }

    @Test
    @DisplayName("Ignore duplicate in addIfAbsent")
    void addIfAbsentDoesNotChangeSize() {
        GenericRepository<Reader> repository =
                new GenericRepository<>(Reader.class, Reader::readerTicketNumber);
        repository.add(reader("R-1"));

        assertFalse(repository.addIfAbsent(reader("R-1")));
        assertEquals(1, repository.size());
    }

    @Test
    @DisplayName("Remove existing and missing identities")
    void removeByIdentity() {
        GenericRepository<Reader> repository =
                new GenericRepository<>(Reader.class, Reader::readerTicketNumber);
        repository.add(reader("R-1"));

        assertTrue(repository.removeByIdentity("R-1"));
        assertFalse(repository.removeByIdentity("R-404"));
        assertEquals(0, repository.size());
    }

    @Test
    @DisplayName("Changing findAll result does not change the repository")
    void findAllCannotChangeRepository() {
        GenericRepository<Reader> repository =
                new GenericRepository<>(Reader.class, Reader::readerTicketNumber);
        repository.add(reader("R-1"));

        assertThrows(
                UnsupportedOperationException.class,
                () -> repository.findAll().clear()
        );
        assertEquals(1, repository.size());
    }

    @Test
    @DisplayName("The generic repository works with different types")
    void repositoryWorksWithDifferentTypes() {
        GenericRepository<Reader> readers =
                new GenericRepository<>(Reader.class, Reader::readerTicketNumber);
        GenericRepository<Author> authors =
                new GenericRepository<>(Author.class, Author::authorCode);

        Reader reader = reader("R-1");
        Author author = Author.of("A-1", "Test Author", 1980);
        readers.add(reader);
        authors.add(author);

        assertEquals(Optional.of(reader), readers.findByIdentity("R-1"));
        assertEquals(Optional.of(author), authors.findByIdentity("A-1"));
    }

    @Test
    @DisplayName("Add all items from a collection")
    void addAllItems() {
        GenericRepository<Reader> repository =
                new GenericRepository<>(Reader.class, Reader::readerTicketNumber);

        repository.addAll(List.of(reader("R-1"), reader("R-2")));

        assertEquals(2, repository.size());
    }

    @Test
    @DisplayName("Reject null items and blank identities")
    void rejectInvalidItems() {
        GenericRepository<Reader> repository =
                new GenericRepository<>(Reader.class, Reader::readerTicketNumber);
        GenericRepository<Reader> blankIdentityRepository =
                new GenericRepository<>(Reader.class, item -> " ");

        assertThrows(IllegalArgumentException.class, () -> repository.add(null));
        assertThrows(
                IllegalArgumentException.class,
                () -> blankIdentityRepository.add(reader("R-1"))
        );
    }

    private static Reader reader(String ticketNumber) {
        return Reader.of(
                ticketNumber,
                "Test Reader",
                LocalDate.now().minusYears(20)
        );
    }
}