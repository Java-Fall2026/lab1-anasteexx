package ua.library.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ua.library.model.Book;

public class BookPublicationYearValidator
        implements ConstraintValidator<ValidBookPublicationYear, Book> {

    @Override
    public boolean isValid(
            Book book,
            ConstraintValidatorContext context
    ) {
        if (book == null || book.author() == null) {
            return true;
        }

        boolean valid = book.publishedYear() >= book.author().birthYear()
                && book.publishedYear() <= java.time.LocalDate.now().getYear();

        if (!valid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            context.getDefaultConstraintMessageTemplate()
                    )
                    .addPropertyNode("publishedYear")
                    .addConstraintViolation();
        }

        return valid;
    }
}