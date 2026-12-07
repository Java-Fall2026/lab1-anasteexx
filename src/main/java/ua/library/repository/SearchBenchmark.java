package ua.library.repository;

import ua.library.model.Reader;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public class SearchBenchmark {
    private static final int ITEM_COUNT = 100_000;
    private static final int WARMUP_ROUNDS = 3;
    private static final int MEASUREMENT_ROUNDS = 7;

    public static void main(String[] args) {
        GenericRepository<Reader> repository =
                new GenericRepository<>(Reader.class, Reader::readerTicketNumber);

        List<Reader> generatedReaders = new ArrayList<>(ITEM_COUNT);
        LocalDate birthDate = LocalDate.now().minusYears(20);

        for (int i = 0; i < ITEM_COUNT; i++) {
            String identity = "R-%06d".formatted(i);
            generatedReaders.add(
                    Reader.of(identity, "Benchmark Reader", birthDate)
            );
        }

        repository.addAll(generatedReaders);

        // Take one snapshot before the measurements.
        List<Reader> readers = repository.findAll();

        // Build the Map before the measurements.
        Map<String, Reader> readersByIdentity = new LinkedHashMap<>();
        for (Reader reader : readers) {
            readersByIdentity.put(reader.readerTicketNumber(), reader);
        }

        System.out.println("Items: " + ITEM_COUNT);
        System.out.println("Median lookup time (nanoseconds):");
        System.out.println("Scenario | Map | List");

        runScenario("First", "R-000000", readersByIdentity, readers);
        runScenario("Last", "R-099999", readersByIdentity, readers);
        runScenario("Missing", "R-MISSING", readersByIdentity, readers);
    }

    private static void runScenario(
            String name,
            String identity,
            Map<String, Reader> map,
            List<Reader> items
    ) {
        Supplier<Optional<Reader>> mapSearch =
                () -> Optional.ofNullable(map.get(identity));
        Supplier<Optional<Reader>> listSearch =
                () -> linearSearch(items, identity, Reader::readerTicketNumber);

        for (int i = 0; i < WARMUP_ROUNDS; i++) {
            mapSearch.get();
            listSearch.get();
        }

        long mapMedian = medianTime(mapSearch, identity);
        long listMedian = medianTime(listSearch, identity);

        System.out.println(name + " | " + mapMedian + " | " + listMedian);
    }

    private static long medianTime(
            Supplier<Optional<Reader>> search,
            String expectedIdentity
    ) {
        long[] samples = new long[MEASUREMENT_ROUNDS];

        for (int i = 0; i < MEASUREMENT_ROUNDS; i++) {
            long start = System.nanoTime();
            Optional<Reader> result = search.get();
            samples[i] = System.nanoTime() - start;

            boolean correctResult = expectedIdentity.equals("R-MISSING")
                    ? result.isEmpty()
                    : result.map(Reader::readerTicketNumber)
                    .filter(expectedIdentity::equals)
                    .isPresent();

            if (!correctResult) {
                throw new IllegalStateException(
                        "Search returned an unexpected result"
                );
            }
        }

        Arrays.sort(samples);
        return samples[samples.length / 2];
    }

    private static <E> Optional<E> linearSearch(
            List<E> items,
            String identity,
            IdentityExtractor<E> extractor
    ) {
        for (E item : items) {
            if (identity.equals(extractor.identityOf(item))) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }
}