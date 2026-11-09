package domain.validators;

import domain.exceptions.ValidationException;

@FunctionalInterface
public interface Validator<T> {
    void validate(T entity) throws ValidationException;

    default Validator<T> andThen(Validator<T> other) {
        return entity -> {
            this.validate(entity);
            other.validate(entity);
        };
    }
}