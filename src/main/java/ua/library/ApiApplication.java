package ua.library;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.library.api.ApiServer;
import ua.library.api.JsonSupport;
import ua.library.config.AppConfig;
import ua.library.loader.DataLoader;
import ua.library.loader.LoadResult;
import ua.library.model.Book;
import ua.library.model.Reader;
import ua.library.repository.BookRepository;
import ua.library.repository.ReaderRepository;
import ua.library.storage.FileStorage;

import java.io.IOException;

public final class ApiApplication {
    private static final Logger log =
            LoggerFactory.getLogger(ApiApplication.class);

    private ApiApplication() {
    }

    public static void run() {
        final AppConfig config;
        try {
            config = AppConfig.load();
        } catch (IOException exception) {
            log.error("Could not load application configuration", exception);
            System.out.println("Не вдалося прочитати конфігурацію застосунку.");
            return;
        }

        ValidatorFactory validatorFactory =
                Validation.buildDefaultValidatorFactory();
        Validator validator = validatorFactory.getValidator();

        ReaderRepository readers = new ReaderRepository();
        BookRepository books = new BookRepository();

        FileStorage<Reader> readerStorage = new FileStorage<>(Reader.class);
        FileStorage<Book> bookStorage = new FileStorage<>(Book.class);

        DataLoader<Reader> readerLoader =
                new DataLoader<>(readerStorage, readers, validator);
        DataLoader<Book> bookLoader =
                new DataLoader<>(bookStorage, books, validator);

        LoadResult readersResult =
                readerLoader.load(config.getPath("readers.file"));
        printResult("Читачі", readersResult);

        LoadResult booksResult =
                bookLoader.load(config.getPath("books.file"));
        printResult("Книги", booksResult);

        JsonSupport json = new JsonSupport(validator);
        ApiServer server = new ApiServer(
                config.getPort(),
                readers,
                books,
                json
        );

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                server.stop();

                readerStorage.save(
                        config.getPath("api.readers.output"),
                        readers.findAll()
                );
                bookStorage.save(
                        config.getPath("api.books.output"),
                        books.findAll()
                );

                log.info("Repositories saved during shutdown");
            } catch (Exception exception) {
                log.error("Could not stop server or save repositories", exception);
            } finally {
                validatorFactory.close();
            }
        }, "api-shutdown"));

        try {
            server.start();
            System.out.println(
                    "API запущено: http://localhost:" + server.port()
            );
            System.out.println(
                    "Читачі: http://localhost:" + server.port()
                            + "/api/readers"
            );
            System.out.println(
                    "Книги: http://localhost:" + server.port()
                            + "/api/books"
            );
        } catch (Exception exception) {
            log.error("Could not start API server", exception);
            System.out.println("Не вдалося запустити API-сервер.");
            validatorFactory.close();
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