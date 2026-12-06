package ua.library.model;

import ua.library.util.LibraryUtils;

public record Author(String authorCode, String name, int birthYear) {
    public Author {
        authorCode = LibraryUtils.requireNotBlank(authorCode, "Author code");
        name = LibraryUtils.requireNotBlank(name, "Author name");
        birthYear = LibraryUtils.validateAuthorBirthYear(birthYear);
    }

    public static Author of(String authorCode, String name, int birthYear) {
        return new Author(authorCode, name, birthYear);
    }
}