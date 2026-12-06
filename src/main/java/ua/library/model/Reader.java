package ua.library.model;

import ua.common.BaseEntity;
import ua.library.util.LibraryUtils;

import java.time.LocalDate;
import java.util.Objects;

public class Reader extends BaseEntity {

    private final String readerTicketNumber;
    private final String fullName;
    private final LocalDate birthDate;

    private Reader(String readerTicketNumber, String fullName, LocalDate birthDate) {
        super();
        this.readerTicketNumber =
                LibraryUtils.requireNotBlank(readerTicketNumber, "Reader ticket number");
        this.fullName =
                LibraryUtils.requireNotBlank(fullName, "Reader full name");
        this.birthDate = LibraryUtils.validateReaderBirthDate(birthDate);
    }

    public static Reader of(
            String readerTicketNumber, String fullName, LocalDate birthDate
    ) {
        return new Reader(readerTicketNumber, fullName, birthDate);
    }

    public String getReaderTicketNumber() {
        return readerTicketNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;

        Reader reader = (Reader) object;
        return readerTicketNumber.equals(reader.readerTicketNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(readerTicketNumber);
    }

    @Override
    public String toString() {
        return "Reader{"
                + "readerTicketNumber='" + readerTicketNumber + '\''
                + ", fullName='" + fullName + '\''
                + ", birthDate=" + birthDate
                + ", createdAt=" + createdAt
                + '}';
    }
}