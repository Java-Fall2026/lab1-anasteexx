package ua.library.model;

import ua.library.util.LibraryUtils;

import java.util.Comparator;

public record Book(
        String isbn,
        String title,
        Author author,
        BookGenre genre,
        int publishedYear
) implements Comparable<Book> {

    public Book {
        isbn = LibraryUtils.requireNotBlank(isbn, "ISBN");
        title = LibraryUtils.requireNotBlank(title, "Book title");
        author = LibraryUtils.requireNotNull(author, "Book author");
        genre = LibraryUtils.requireNotNull(genre, "Book genre");
        publishedYear = LibraryUtils.validatePublishedYear(
                publishedYear, author.birthYear()
        );
    }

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