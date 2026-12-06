package ua.library.model;

import ua.common.BaseEntity;
import ua.library.util.LibraryUtils;

import java.util.Objects;

public class Author extends BaseEntity {

    private final String authorCode;
    private final String name;
    private final int birthYear;

    private Author(String authorCode, String name, int birthYear) {
        super();
        this.authorCode = LibraryUtils.requireNotBlank(authorCode, "Author code");
        this.name = LibraryUtils.requireNotBlank(name, "Author name");
        this.birthYear = LibraryUtils.validateAuthorBirthYear(birthYear);
    }

    public static Author of(String authorCode, String name, int birthYear) {
        return new Author(authorCode, name, birthYear);
    }

    public String getAuthorCode() {
        return authorCode;
    }

    public String getName() {
        return name;
    }

    public int getBirthYear() {
        return birthYear;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;

        Author author = (Author) object;
        return authorCode.equals(author.authorCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(authorCode);
    }

    @Override
    public String toString() {
        return "Author{"
                + "authorCode='" + authorCode + '\''
                + ", name='" + name + '\''
                + ", birthYear=" + birthYear
                + ", createdAt=" + createdAt
                + '}';
    }
}