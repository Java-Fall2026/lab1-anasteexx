package ua.library.api;

import java.util.List;

public record ApiError(int status, String message, List<String> details) {
    public ApiError {
        details = details == null ? List.of() : List.copyOf(details);
    }
}