package ua.library.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public class GenericRepository<T> {
    private static final Logger log =
            LoggerFactory.getLogger(GenericRepository.class);

    private final String typeName;
    private final IdentityExtractor<T> extractor;
    private final Map<String, T> items = new LinkedHashMap<>();

    public GenericRepository(
            Class<T> type,
            IdentityExtractor<T> extractor
    ) {
        this(
                Objects.requireNonNull(type, "Type must not be null")
                        .getSimpleName(),
                extractor
        );
    }

    protected GenericRepository(
            String typeName,
            IdentityExtractor<T> extractor
    ) {
        if (typeName == null || typeName.isBlank()) {
            throw new IllegalArgumentException("Type name must not be blank");
        }

        this.typeName = typeName;
        this.extractor =
                Objects.requireNonNull(extractor, "Extractor must not be null");
    }

    public void add(T item) {
        String identity = identityOf(item);

        if (items.containsKey(identity)) {
            log.warn("Duplicate identity {} for {}", identity, typeName);
            throw new DuplicateIdentityException(identity, typeName);
        }

        items.put(identity, item);
        log.info("Added {} with identity {}", typeName, identity);
    }

    public boolean addIfAbsent(T item) {
        String identity = identityOf(item);

        if (items.containsKey(identity)) {
            log.warn("Duplicate identity {} for {}", identity, typeName);
            return false;
        }

        items.put(identity, item);
        log.info("Added {} with identity {}", typeName, identity);
        return true;
    }

    public void addAll(Collection<? extends T> newItems) {
        Objects.requireNonNull(newItems, "Items must not be null");
        Map<String, T> pendingItems = new LinkedHashMap<>();

        for (T item : newItems) {
            String identity = identityOf(item);

            if (items.containsKey(identity)
                    || pendingItems.containsKey(identity)) {
                log.warn("Duplicate identity {} for {}", identity, typeName);
                throw new DuplicateIdentityException(identity, typeName);
            }

            pendingItems.put(identity, item);
        }

        items.putAll(pendingItems);
        log.info("Added {} {} items", pendingItems.size(), typeName);
    }

    public boolean removeByIdentity(String identity) {
        requireIdentity(identity);

        if (items.remove(identity) == null) {
            log.warn("{} with identity {} was not found", typeName, identity);
            return false;
        }

        log.info("Removed {} with identity {}", typeName, identity);
        return true;
    }

    public Optional<T> findByIdentity(String identity) {
        requireIdentity(identity);
        T item = items.get(identity);

        if (item == null) {
            log.warn("{} with identity {} was not found", typeName, identity);
            return Optional.empty();
        }

        log.info("Found {} with identity {}", typeName, identity);
        return Optional.of(item);
    }

    public List<T> findAll() {
        return List.copyOf(items.values());
    }

    public List<T> findAllSorted(Comparator<T> comparator) {
        Objects.requireNonNull(comparator, "Comparator must not be null");

        return items.values().stream()
                .sorted(comparator)
                .toList();
    }

    public List<T> findAllSortedByIdentity(SortOrder order) {
        Objects.requireNonNull(order, "Sort order must not be null");

        Comparator<Map.Entry<String, T>> comparator =
                Map.Entry.comparingByKey();

        if (order == SortOrder.DESC) {
            comparator = comparator.reversed();
        }

        List<T> result = items.entrySet().stream()
                .sorted(comparator)
                .map(Map.Entry::getValue)
                .toList();

        log.info("Sorted {} items by identity in {} order",
                result.size(), order);
        return result;
    }

    public Stream<T> stream() {
        return items.values().stream();
    }

    public int size() {
        return items.size();
    }

    private String identityOf(T item) {
        try {
            if (item == null) {
                throw new IllegalArgumentException("Item must not be null");
            }

            String identity = extractor.identityOf(item);
            if (identity == null || identity.isBlank()) {
                throw new IllegalArgumentException(
                        "Item identity must not be blank"
                );
            }

            return identity;
        } catch (RuntimeException exception) {
            log.error("Could not get identity for {}", typeName, exception);
            throw exception;
        }
    }

    private void requireIdentity(String identity) {
        if (identity == null || identity.isBlank()) {
            throw new IllegalArgumentException("Identity must not be blank");
        }
    }
}