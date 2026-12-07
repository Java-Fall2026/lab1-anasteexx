package ua.library.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import ua.library.storage.DataFormat;
import ua.library.storage.JacksonConfig;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;

public class JsonSupport {
    private final ObjectMapper mapper =
            JacksonConfig.createMapper(DataFormat.JSON);
    private final Validator validator;

    public JsonSupport(Validator validator) {
        this.validator = validator;
    }

    public <T> T readValid(
            HttpServletRequest request,
            Class<T> type
    ) throws IOException {
        String contentType = request.getContentType();
        String mediaType = contentType == null
                ? ""
                : contentType.split(";", 2)[0].trim();

        if (!"application/json".equalsIgnoreCase(mediaType)) {
            throw new ApiException(415, "Content-Type must be application/json");
        }

        final T value;
        try {
            value = mapper.readValue(request.getInputStream(), type);
        } catch (JsonProcessingException exception) {
            throw new ApiException(
                    400,
                    "Malformed JSON",
                    List.of(exception.getOriginalMessage())
            );
        }

        if (value == null) {
            throw new ApiException(400, "Request body must not be null");
        }

        List<String> violations = validator.validate(value).stream()
                .sorted(Comparator.comparing(
                        violation -> violation.getPropertyPath().toString()
                ))
                .map(violation -> violation.getPropertyPath()
                        + ": " + violation.getMessage())
                .toList();

        if (!violations.isEmpty()) {
            throw new ApiException(400, "Validation failed", violations);
        }

        return value;
    }

    public void write(
            HttpServletResponse response,
            Object value
    ) throws IOException {
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json; charset=UTF-8");
        mapper.writeValue(response.getOutputStream(), value);
    }
}