package ua.library.loader;

import java.util.List;

public record LoadResult(
        int recordsRead,
        int recordsAdded,
        List<RejectedRecord> rejectedRecords
) {
    public LoadResult {
        rejectedRecords = List.copyOf(rejectedRecords);
    }

    public int recordsRejected() {
        return (int) rejectedRecords.stream()
                .map(RejectedRecord::recordNumber)
                .distinct()
                .count();
    }
}