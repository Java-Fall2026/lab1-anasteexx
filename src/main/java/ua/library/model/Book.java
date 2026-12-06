package ua.library.model;

import ua.common.BaseEntity;
import ua.library.util.LibraryUtils;

import java.util.Objects;

public class Book extends BaseEntity {

    private final String isbn;
    private final String title;
    private final Author author;
    private final String genre;
    private final int publishedYear;

    public Book(
            String isbn,
            String title,
            Author author,
            String genre,
            int publishedYear
    ) {
        super();
        this.isbn = LibraryUtils.requireNotBlank(isbn, "ISBN");
        this.title = LibraryUtils.requireNotBlank(title, "Book title");
        this.author = LibraryUtils.requireNotNull(author, "Book author");
        this.genre = LibraryUtils.normalizeGenre(genre);
        this.publishedYear = LibraryUtils.validatePublishedYear(
                publishedYear, this.author.getBirthYear()
        );
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public Author getAuthor() {
        return author;
    }

    public String getGenre() {
        return genre;
    }

    public int getPublishedYear() {
        return publishedYear;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;

        Book book = (Book) object;
        return isbn.equals(book.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }

    @Override
    public String toString() {
        return "Book{"
                + "isbn='" + isbn + '\''
                + ", title='" + title + '\''
                + ", author=" + author
                + ", genre='" + genre + '\''
                + ", publishedYear=" + publishedYear
                + ", createdAt=" + createdAt
                + '}';
    }
}