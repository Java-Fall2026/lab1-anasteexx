package ua.library.util;

import java.time.LocalDate;
import java.time.Period;
import java.util.Set;

final class ValidationHelper {

    private ValidationHelper() {
    }

    static <T> T requireNotNull(T value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(
                    fieldName + " must not be null, got: null"
            );
        }
        return value;
    }

    static String requireNotBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " must not be blank, got: " + value
            );
        }
        return value.trim();
    }

    static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than 0, got: " + value
            );
        }
        return value;
    }

    static double requirePositive(double value, String fieldName) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than 0, got: " + value
            );
        }
        return value;
    }

    static int requireInRange(
            int value, int min, int max, String fieldName
    ) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(
                    fieldName + " must be between " + min + " and " + max
                            + ", got: " + value
            );
        }
        return value;
    }

    static String requireOneOf(
            String value, Set<String> allowedValues, String fieldName
    ) {
        String normalized = FormatHelper.normalize(
                requireNotBlank(value, fieldName)
        );

        if (!allowedValues.contains(normalized)) {
            throw new IllegalArgumentException(
                    fieldName + " must be one of " + allowedValues
                            + ", got: " + value
            );
        }
        return normalized;
    }

    static LocalDate requireMinimumAge(
            LocalDate birthDate, int minimumAge, String fieldName
    ) {
        requireNotNull(birthDate, fieldName);

        if (birthDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    fieldName + " must not be in the future, got: " + birthDate
            );
        }

        int age = Period.between(birthDate, LocalDate.now()).getYears();
        if (age < minimumAge) {
            throw new IllegalArgumentException(
                    fieldName + " must indicate an age of at least "
                            + minimumAge + " years, got: " + age
            );
        }
        return birthDate;
    }

    static LocalDate requireNotFuture(
            LocalDate date, String fieldName
    ) {
        requireNotNull(date, fieldName);

        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    fieldName + " must not be in the future, got: " + date
            );
        }
        return date;
    }

    static LocalDate requireOnOrAfter(
            LocalDate value, LocalDate minimum, String fieldName
    ) {
        requireNotNull(value, fieldName);

        if (value.isBefore(minimum)) {
            throw new IllegalArgumentException(
                    fieldName + " must be on or after " + minimum
                            + ", got: " + value
            );
        }
        return value;
    }
}