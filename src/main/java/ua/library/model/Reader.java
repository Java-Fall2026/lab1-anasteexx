package ua.library.model;

import ua.library.util.LibraryUtils;

import java.time.LocalDate;
import java.util.Comparator;

public record Reader(
        String readerTicketNumber,
        String fullName,
        LocalDate birthDate
) implements Comparable<Reader> {

    public Reader {
        readerTicketNumber =
                LibraryUtils.requireNotBlank(
                        readerTicketNumber, "Reader ticket number"
                );
        fullName =
                LibraryUtils.requireNotBlank(fullName, "Reader full name");
        birthDate = LibraryUtils.validateReaderBirthDate(birthDate);
    }

    public static Reader of(
            String readerTicketNumber,
            String fullName,
            LocalDate birthDate
    ) {
        return new Reader(readerTicketNumber, fullName, birthDate);
    }

    @Override
    public int compareTo(Reader other) {
        return Comparator.comparing(Reader::readerTicketNumber)
                .thenComparing(Reader::fullName)
                .thenComparing(Reader::birthDate)
                .compare(this, other);
    }
}