package ua.library.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ua.library.validation.ValidBookPublicationYear;

import java.util.Comparator;

@ValidBookPublicationYear
public record Book(
        @NotBlank(message = "ISBN не може бути порожнім")
        @Pattern(
                regexp = "ISBN-\\d{3}",
                message = "ISBN має бути у форматі ISBN-000"
        )
        String isbn,

        @NotBlank(message = "Назва книги не може бути порожньою")
        @Size(
                min = 2,
                max = 120,
                message = "Назва книги має містити від 2 до 120 символів"
        )
        String title,

        @NotNull(message = "У книги має бути автор")
        Author author,

        @NotNull(message = "Жанр книги обов’язковий")
        BookGenre genre,

        @Min(value = 1450, message = "Рік видання має бути не раніше 1450")
        int publishedYear
) implements Comparable<Book> {

    @Override
    public int compareTo(Book other) {
        return Comparator.comparing(Book::isbn)
                .thenComparing(Book::title)
                .thenComparing(book -> book.author().authorCode())
                .thenComparing(book -> book.author().name())
                .thenComparingInt(book -> book.author().birthYear())
                .thenComparing(Book::genre)
                .thenComparingInt(Book::publishedYear)
                .compare(this, other);
    }
}