package ua.library;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import java.time.LocalDate;
import java.util.List;

public final class Lab6Demo {
    private static final Logger log = LoggerFactory.getLogger(Lab6Demo.class);

    private Lab6Demo() {
    }

    public static void run() {
        try {
            AppConfig config = AppConfig.load();

            try (ValidatorFactory factory =
                         Validation.buildDefaultValidatorFactory()) {
                Validator validator = factory.getValidator();

                ReaderRepository readers = new ReaderRepository();
                FileStorage<Reader> readerStorage =
                        new FileStorage<>(Reader.class);
                DataLoader<Reader> readerLoader =
                        new DataLoader<>(readerStorage, readers, validator);

                BookRepository books = new BookRepository();
                FileStorage<Book> bookStorage =
                        new FileStorage<>(Book.class);
                DataLoader<Book> bookLoader =
                        new DataLoader<>(bookStorage, books, validator);

                LoadResult readerResult =
                        readerLoader.load(config.getPath("readers.file"));
                printResult("Читачі", readerResult);

                LoadResult bookResult =
                        bookLoader.load(config.getPath("books.file"));
                printResult("Книги", bookResult);

                LoadResult brokenResult =
                        readerLoader.load(config.getPath("broken.file"));
                printResult("Битий файл", brokenResult);

                Book addedBook = new Book(
                        "ISBN-900",
                        "Saved Demonstration Book",
                        Author.of("A-900", "Demo Author", 1980),
                        BookGenre.SCIENCE,
                        2020
                );
                books.add(addedBook);

                FileStorage<Book> savedStorage =
                        new FileStorage<>(Book.class);
                savedStorage.save(
                        config.getPath("output.file"),
                        books.findAll()
                );
                log.info("Saved {} books", books.size());

                BookRepository restoredBooks = new BookRepository();
                DataLoader<Book> savedLoader =
                        new DataLoader<>(savedStorage, restoredBooks, validator);

                LoadResult savedResult =
                        savedLoader.load(config.getPath("output.file"));
                printResult("Повторно завантажені книги", savedResult);

                System.out.println(
                        "Вміст після збереження збігається: "
                                + books.findAll().equals(restoredBooks.findAll())
                );
            }
        } catch (IOException exception) {
            log.error("Could not load application configuration", exception);
            System.out.println(
                    "Не вдалося прочитати конфігурацію: "
                            + exception.getMessage()
            );
        }
    }

    private static void printResult(String label, LoadResult result) {
        System.out.println(
                label + ": прочитано " + result.recordsRead()
                        + ", додано " + result.recordsAdded()
                        + ", відкинуто " + result.recordsRejected()
        );

        result.rejectedRecords().forEach(rejected ->
                System.out.println(
                        "Запис " + rejected.recordNumber()
                                + ", поле " + rejected.field()
                                + ": " + rejected.message()
                )
        );
    }
}