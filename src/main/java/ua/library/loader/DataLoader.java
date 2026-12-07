package ua.library.loader;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.library.repository.GenericRepository;
import ua.library.storage.FileStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class DataLoader<T> {
    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final FileStorage<T> storage;
    private final GenericRepository<T> repository;
    private final Validator validator;

    public DataLoader(
            FileStorage<T> storage,
            GenericRepository<T> repository,
            Validator validator
    ) {
        this.storage = storage;
        this.repository = repository;
        this.validator = validator;
    }

    public LoadResult load(Path file) {
        List<T> items;

        try {
            items = storage.load(file);
        } catch (IOException | IllegalArgumentException exception) {
            log.error("Could not read data file {}", file, exception);

            List<RejectedRecord> rejected = List.of(
                    new RejectedRecord(
                            0,
                            "file",
                            "File could not be read: " + exception.getMessage()
                    )
            );

            log.info(
                    "File {}: read 0, added 0, rejected 1",
                    file
            );
            return new LoadResult(0, 0, rejected);
        }

        if (items == null) {
            items = List.of();
        }

        List<RejectedRecord> rejected = new ArrayList<>();
        int addedCount = 0;

        for (int index = 0; index < items.size(); index++) {
            T item = items.get(index);
            int recordNumber = index + 1;

            Set<ConstraintViolation<T>> violations = validator.validate(item);

            if (!violations.isEmpty()) {
                violations.forEach(violation -> {
                    String field = violation.getPropertyPath().toString();
                    String message = violation.getMessage();

                    rejected.add(new RejectedRecord(
                            recordNumber,
                            field,
                            message
                    ));

                    log.warn(
                            "Rejected record {} in {}: field {}, {}",
                            recordNumber,
                            file,
                            field,
                            message
                    );
                });
                continue;
            }

            if (!repository.addIfAbsent(item)) {
                String message = "Duplicate identity";
                rejected.add(new RejectedRecord(
                        recordNumber,
                        "identity",
                        message
                ));
                log.warn(
                        "Rejected record {} in {}: {}",
                        recordNumber,
                        file,
                        message
                );
                continue;
            }

            addedCount++;
        }

        LoadResult result = new LoadResult(
                items.size(),
                addedCount,
                rejected
        );

        log.info(
                "File {}: read {}, added {}, rejected {}",
                file,
                result.recordsRead(),
                result.recordsAdded(),
                result.recordsRejected()
        );

        return result;
    }
}