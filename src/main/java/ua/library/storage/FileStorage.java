package ua.library.storage;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class FileStorage<T> {
    private final Class<T> type;

    public FileStorage(Class<T> type) {
        this.type = Objects.requireNonNull(type, "Type must not be null");
    }

    public List<T> load(Path file) throws IOException {
        DataFormat format = DataFormat.fromPath(file);
        ObjectMapper mapper = createMapper(format);

        JavaType listType = mapper.getTypeFactory()
                .constructCollectionType(List.class, type);

        return mapper.readValue(file.toFile(), listType);
    }

    public void save(Path file, List<T> items) throws IOException {
        Objects.requireNonNull(items, "Items must not be null");

        DataFormat format = DataFormat.fromPath(file);
        ObjectMapper mapper = createMapper(format);

        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(file.toFile(), items);
    }

    private ObjectMapper createMapper(DataFormat format) {
        ObjectMapper mapper = format == DataFormat.JSON
                ? new ObjectMapper()
                : new ObjectMapper(new YAMLFactory());

        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}