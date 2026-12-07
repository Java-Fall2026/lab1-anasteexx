package ua.library.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.library.model.Reader;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class ReaderRepository extends GenericRepository<Reader> {
    private static final Logger log =
            LoggerFactory.getLogger(ReaderRepository.class);

    public ReaderRepository() {
        super("Reader", Reader::readerTicketNumber);
    }

    public List<Reader> sortNaturally() {
        List<Reader> result = findAllSorted(Comparator.naturalOrder());
        log.info("Sorted readers by natural order; found {}",
                result.size());
        return result;
    }

    public List<Reader> sortByBirthDateDescendingThenName() {
        Comparator<Reader> comparator =
                Comparator.comparing(Reader::birthDate)
                        .thenComparing(Reader::fullName)
                        .reversed()
                        .thenComparing(Reader::readerTicketNumber);

        List<Reader> result = findAllSorted(comparator);
        log.info("Sorted readers by birth date descending, then name; found {}",
                result.size());
        return result;
    }

    public List<Reader> searchByName(String text, long limit) {
        String query = requireText(text, "Name search text")
                .toLowerCase(Locale.ROOT);

        List<Reader> result = stream()
                .filter(reader -> reader.fullName()
                        .toLowerCase(Locale.ROOT)
                        .contains(query))
                .sorted(Comparator.naturalOrder())
                .distinct()
                .limit(limit)
                .toList();

        return logSearch("name contains '" + text + "'", result);
    }

    public List<Reader> searchByBirthDateRange(
            LocalDate from,
            LocalDate to
    ) {
        Objects.requireNonNull(from, "Start date must not be null");
        Objects.requireNonNull(to, "End date must not be null");

        if (from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "Start date must not be after end date"
            );
        }

        List<Reader> result = stream()
                .filter(reader -> !reader.birthDate().isBefore(from)
                        && !reader.birthDate().isAfter(to))
                .sorted(Comparator.comparing(Reader::birthDate))
                .toList();

        return logSearch("birth date range " + from + " to " + to, result);
    }

    public List<Reader> searchByNamePrefixAndBirthDateBefore(
            String prefix,
            LocalDate date
    ) {
        String query = requireText(prefix, "Name prefix")
                .toLowerCase(Locale.ROOT);
        Objects.requireNonNull(date, "Date must not be null");

        List<Reader> result = stream()
                .filter(reader -> reader.fullName()
                        .toLowerCase(Locale.ROOT)
                        .startsWith(query))
                .filter(reader -> reader.birthDate().isBefore(date))
                .sorted(Comparator.naturalOrder())
                .toList();

        return logSearch(
                "name prefix '" + prefix + "' and birth date before " + date,
                result
        );
    }

    public Optional<Reader> findFirstByTicketNumber(String ticketNumber) {
        String identity = requireText(ticketNumber, "Ticket number");

        Optional<Reader> result = stream()
                .filter(reader ->
                        reader.readerTicketNumber().equals(identity))
                .findFirst();

        if (result.isEmpty()) {
            log.warn("Reader search by ticket number {} found no result",
                    identity);
        } else {
            log.info("Reader search by ticket number {} found one result",
                    identity);
        }

        return result;
    }

    public List<String> findDistinctNames(String text, long limit) {
        String query = requireText(text, "Name search text")
                .toLowerCase(Locale.ROOT);

        List<String> result = stream()
                .filter(reader -> reader.fullName()
                        .toLowerCase(Locale.ROOT)
                        .contains(query))
                .map(Reader::fullName)
                .distinct()
                .sorted()
                .limit(limit)
                .toList();

        return logSearch("distinct names containing '" + text + "'", result);
    }

    public Map<Integer, List<Reader>> groupByBirthDecade() {
        Map<Integer, List<Reader>> result = stream()
                .collect(Collectors.groupingBy(
                        reader -> reader.birthDate().getYear() / 10 * 10
                ));

        log.info("Grouped readers into {} birth-year decades", result.size());
        return result;
    }

    public Map<Integer, Long> countByBirthDecade() {
        Map<Integer, Long> result = stream()
                .collect(Collectors.groupingBy(
                        reader -> reader.birthDate().getYear() / 10 * 10,
                        Collectors.counting()
                ));

        log.info("Counted readers in {} birth-year decades", result.size());
        return result;
    }

    public IntSummaryStatistics birthYearStatistics() {
        IntSummaryStatistics result = stream()
                .mapToInt(reader -> reader.birthDate().getYear())
                .summaryStatistics();

        log.info("Calculated birth-year statistics for {} readers",
                result.getCount());
        return result;
    }

    private <E> List<E> logSearch(String criteria, List<E> result) {
        if (result.isEmpty()) {
            log.warn("Reader search by {} found no results", criteria);
        } else {
            log.info("Reader search by {} found {} results",
                    criteria, result.size());
        }

        return result;
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " must not be blank"
            );
        }
        return value;
    }
}