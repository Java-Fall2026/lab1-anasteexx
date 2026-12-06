package ua.library.util;

import ua.library.model.BookLoan;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Set;

public final class LibraryUtils {

    static final Set<String> GENRES =
            Set.of("FICTION", "SCIENCE", "HISTORY", "BIOGRAPHY");

    static final Set<String> LOAN_STATUSES =
            Set.of("ACTIVE", "RETURNED", "OVERDUE");

    private LibraryUtils() {
    }

    public static <T> T requireNotNull(T value, String fieldName) {
        return ValidationHelper.requireNotNull(value, fieldName);
    }

    public static String requireNotBlank(String value, String fieldName) {
        return ValidationHelper.requireNotBlank(value, fieldName);
    }

    public static int requirePositive(int value, String fieldName) {
        return ValidationHelper.requirePositive(value, fieldName);
    }

    public static double requirePositive(double value, String fieldName) {
        return ValidationHelper.requirePositive(value, fieldName);
    }

    public static int requireInRange(
            int value, int min, int max, String fieldName
    ) {
        return ValidationHelper.requireInRange(value, min, max, fieldName);
    }
    public static String normalizeUppercase(String value) {
        return FormatHelper.normalize(
                ValidationHelper.requireNotBlank(value, "Value")
        );
    }

    public static String normalizeEmail(String value) {
        return FormatHelper.normalizeLowercase(
                ValidationHelper.requireNotBlank(value, "Email")
        );
    }
    public static LocalDate validateReaderBirthDate(LocalDate birthDate) {
        return ValidationHelper.requireMinimumAge(
                birthDate, 14, "Reader birth date"
        );
    }

    public static int validateAuthorBirthYear(int birthYear) {
        return ValidationHelper.requireInRange(
                birthYear, 1800, LocalDate.now().getYear(), "Author birth year"
        );
    }

    public static int validatePublishedYear(int year, int authorBirthYear) {
        return ValidationHelper.requireInRange(
                year, authorBirthYear, LocalDate.now().getYear(),
                "Published year"
        );
    }

    public static String normalizeGenre(String genre) {
        return ValidationHelper.requireOneOf(genre, GENRES, "Genre");
    }

    public static String normalizeLoanStatus(String status) {
        return ValidationHelper.requireOneOf(
                status, LOAN_STATUSES, "Loan status"
        );
    }

    public static LocalDate validateIssueDate(LocalDate issueDate) {
        return ValidationHelper.requireNotFuture(issueDate, "Issue date");
    }

    public static LocalDate validateDueDate(
            LocalDate dueDate, LocalDate issueDate
    ) {
        ValidationHelper.requireNotNull(dueDate, "Due date");

        if (!dueDate.isAfter(issueDate)) {
            throw new IllegalArgumentException(
                    "Due date must be after issue date " + issueDate
                            + ", got: " + dueDate
            );
        }
        return dueDate;
    }

    public static LocalDate validateReturnDate(
            LocalDate returnDate, LocalDate issueDate
    ) {
        if (returnDate == null) {
            return null;
        }
        return ValidationHelper.requireOnOrAfter(
                returnDate, issueDate, "Return date"
        );
    }

    public static String capitalize(String value) {
        return FormatHelper.capitalize(value);
    }

    public static String formatMoney(double amount) {
        return FormatHelper.formatMoney(amount);
    }

    public static long loanDays(BookLoan loan) {
        requireNotNull(loan, "Book loan");
        return ChronoUnit.DAYS.between(
                loan.getIssueDate(), loan.getDueDate()
        );
    }

    public static long overdueDays(BookLoan loan) {
        requireNotNull(loan, "Book loan");

        if (loan.getReturnDate() == null) {
            return 0;
        }

        return Math.max(
                0,
                ChronoUnit.DAYS.between(
                        loan.getDueDate(), loan.getReturnDate()
                )
        );
    }
}