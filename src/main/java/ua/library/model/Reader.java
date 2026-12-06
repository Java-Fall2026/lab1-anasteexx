package ua.library.model;

import ua.library.util.LibraryUtils;

import java.time.LocalDate;

public record Reader(
        String readerTicketNumber,
        String fullName,
        LocalDate birthDate
) {
    public Reader {
        readerTicketNumber =
                LibraryUtils.requireNotBlank(readerTicketNumber, "Reader ticket number");
        fullName =
                LibraryUtils.requireNotBlank(fullName, "Reader full name");
        birthDate = LibraryUtils.validateReaderBirthDate(birthDate);
    }

    public static Reader of(
            String readerTicketNumber, String fullName, LocalDate birthDate
    ) {
        return new Reader(readerTicketNumber, fullName, birthDate);
    }
}