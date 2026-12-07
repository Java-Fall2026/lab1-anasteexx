package ua.library.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class GenericRepository<T> {
    private static final Logger log =
            LoggerFactory.getLogger(GenericRepository.class);

    private final Class<T> type;
    private final IdentityExtractor<T> extractor;
    private final Map<String, T> items = new LinkedHashMap<>();

    public GenericRepository(Class<T> type, IdentityExtractor<T> extractor) {
        this.type = Objects.requireNonNull(type, "Type must not be null");
        this.extractor =
                Objects.requireNonNull(extractor, "Extractor must not be null");
    }

    public void add(T item) {
        String identity = identityOf(item);

        if (items.containsKey(identity)) {
            log.warn("Duplicate identity {} for {}", identity, type.getSimpleName());
            throw new DuplicateIdentityException(identity, type.getSimpleName());
        }

        items.put(identity, item);
        log.info("Added {} with identity {}", type.getSimpleName(), identity);
    }

    public boolean addIfAbsent(T item) {
        String identity = identityOf(item);

        if (items.containsKey(identity)) {
            log.warn("Duplicate identity {} for {}", identity, type.getSimpleName());
            return false;
        }

        items.put(identity, item);
        log.info("Added {} with identity {}", type.getSimpleName(), identity);
        return true;
    }

    public void addAll(Collection<? extends T> newItems) {
        Objects.requireNonNull(newItems, "Items must not be null");

        Map<String, T> pendingItems = new LinkedHashMap<>();

        for (T item : newItems) {
            String identity = identityOf(item);

            if (items.containsKey(identity) || pendingItems.containsKey(identity)) {
                log.warn("Duplicate identity {} for {}", identity, type.getSimpleName());
                throw new DuplicateIdentityException(
                        identity, type.getSimpleName()
                );
            }

            pendingItems.put(identity, item);
        }

        items.putAll(pendingItems);
        log.info("Added {} {} items", pendingItems.size(), type.getSimpleName());
    }

    public boolean removeByIdentity(String identity) {
        requireIdentity(identity);

        if (items.remove(identity) == null) {
            log.warn("{} with identity {} was not found",
                    type.getSimpleName(), identity);
            return false;
        }

        log.info("Removed {} with identity {}", type.getSimpleName(), identity);
        return true;
    }

    public Optional<T> findByIdentity(String identity) {
        requireIdentity(identity);
        T item = items.get(identity);

        if (item == null) {
            log.warn("{} with identity {} was not found",
                    type.getSimpleName(), identity);
            return Optional.empty();
        }

        log.info("Found {} with identity {}", type.getSimpleName(), identity);
        return Optional.of(item);
    }

    public List<T> findAll() {
        return List.copyOf(items.values());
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
            log.error(
                    "Could not get identity for {}",
                    type.getSimpleName(),
                    exception
            );
            throw exception;
        }
    }

    private void requireIdentity(String identity) {
        if (identity == null || identity.isBlank()) {
            throw new IllegalArgumentException("Identity must not be blank");
        }
    }
}