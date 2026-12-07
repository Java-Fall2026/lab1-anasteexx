package ua.library.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.Objects;

public final class JacksonConfig {
    private JacksonConfig() {
    }

    public static ObjectMapper createMapper(DataFormat format) {
        Objects.requireNonNull(format, "Format must not be null");

        ObjectMapper mapper = format == DataFormat.JSON
                ? new ObjectMapper()
                : new ObjectMapper(new YAMLFactory());

        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}