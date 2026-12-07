package ua.library.util;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.library.model.Reader;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ReaderCsvLoader {

    private static final Logger log =
            LoggerFactory.getLogger(ReaderCsvLoader.class);

    private static final String HEADER =
            "readerTicketNumber,fullName,birthDate";

    private static final ValidatorFactory VALIDATOR_FACTORY =
            Validation.buildDefaultValidatorFactory();

    private static final Validator VALIDATOR =
            VALIDATOR_FACTORY.getValidator();

    public List<Reader> load(Path path)
            throws IOException, InvalidDataException {
        List<Reader> readers = new ArrayList<>();
        int lineNumber = 1;

        log.info("Starting to read reader data from {}", path);

        try (BufferedReader input =
                     Files.newBufferedReader(path, StandardCharsets.UTF_8)) {

            String header = input.readLine();
            if (!HEADER.equals(header)) {
                throw new InvalidDataException(
                        "Invalid CSV header at line 1: expected " + HEADER
                );
            }

            String row;
            while ((row = input.readLine()) != null) {
                lineNumber++;

                try {
                    Reader reader = parseLine(row, lineNumber);
                    readers.add(reader);
                    log.info("Loaded reader {}", reader.readerTicketNumber());
                } catch (InvalidDataException exception) {
                    log.warn("Skipping invalid row: {}", exception.getMessage());
                }
            }

            log.info("Loaded {} readers from {}", readers.size(), path);
            return List.copyOf(readers);

        } catch (IOException exception) {
            log.error("Could not read reader data from {}", path, exception);
            throw exception;
        } catch (InvalidDataException exception) {
            log.error("Invalid reader CSV file {}", path, exception);
            throw exception;
        } finally {
            log.info("Finished processing reader file {}", path);
        }
    }

    static Reader parseLine(String row, int lineNumber)
            throws InvalidDataException {
        String[] fields = row.split(",", -1);

        if (fields.length != 3) {
            throw new InvalidDataException(
                    "Invalid data at line " + lineNumber
                            + ": expected 3 fields, got " + fields.length
            );
        }

        Reader reader;

        try {
            reader = new Reader(
                    fields[0].trim(),
                    fields[1].trim(),
                    LocalDate.parse(fields[2].trim())
            );
        } catch (DateTimeParseException | IllegalArgumentException exception) {
            throw new InvalidDataException(
                    "Invalid data at line " + lineNumber
                            + ": " + exception.getMessage(),
                    exception
            );
        }

        Set<ConstraintViolation<Reader>> violations =
                VALIDATOR.validate(reader);

        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .sorted(Comparator.comparing(
                            violation -> violation.getPropertyPath().toString()
                    ))
                    .map(violation -> violation.getPropertyPath()
                            + ": " + violation.getMessage())
                    .collect(Collectors.joining("; "));

            IllegalArgumentException cause =
                    new IllegalArgumentException(message);

            throw new InvalidDataException(
                    "Invalid data at line " + lineNumber + ": " + message,
                    cause
            );
        }

        return reader;
    }
}