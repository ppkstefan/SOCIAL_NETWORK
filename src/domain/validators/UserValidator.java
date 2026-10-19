package domain.validators;

import domain.User;
import domain.exceptions.ValidationException;

public class UserValidator implements Validator<User> {
    @Override
    public void validate(User entity) throws ValidationException {
        String errors = "";
        if (entity.getFirstName() == null || entity.getFirstName().trim().isEmpty()) {
            errors += "Prenumele nu poate fi vid!\n";
        }
        if (entity.getLastName() == null || entity.getLastName().trim().isEmpty()) {
            errors += "Numele nu poate fi vid!\n";
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}