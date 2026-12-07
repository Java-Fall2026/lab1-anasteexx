package ua.library.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Comparator;

public record Reader(
        @NotBlank(message = "Номер читацького квитка не може бути порожнім")
        @Pattern(
                regexp = "R-\\d{4}",
                message = "Номер читацького квитка має бути у форматі R-0000"
        )
        String readerTicketNumber,

        @NotBlank(message = "Ім’я читача не може бути порожнім")
        @Size(
                min = 2,
                max = 80,
                message = "Ім’я читача має містити від 2 до 80 символів"
        )
        String fullName,

        @NotNull(message = "Дата народження обов’язкова")
        @Past(message = "Дата народження має бути в минулому")
        LocalDate birthDate
) implements Comparable<Reader> {

    @JsonIgnore
    @AssertTrue(message = "Читач має бути не молодшим за 14 років")
    public boolean isAtLeastFourteenYearsOld() {
        return birthDate == null
                || !birthDate.isAfter(LocalDate.now().minusYears(14));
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