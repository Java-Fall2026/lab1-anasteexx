package ua.library.model;

import ua.library.util.LibraryUtils;

public record Book(
        String isbn,
        String title,
        Author author,
        BookGenre genre,
        int publishedYear
) {
    public Book {
        isbn = LibraryUtils.requireNotBlank(isbn, "ISBN");
        title = LibraryUtils.requireNotBlank(title, "Book title");
        author = LibraryUtils.requireNotNull(author, "Book author");
        genre = LibraryUtils.requireNotNull(genre, "Book genre");
        publishedYear =
                LibraryUtils.validatePublishedYear(publishedYear, author.birthYear());
    }
}