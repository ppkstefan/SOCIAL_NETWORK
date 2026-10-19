package domain.validators;

import domain.Friendship;
import domain.exceptions.ValidationException;

public class FriendshipValidator implements Validator<Friendship> {
    @Override
    public void validate(Friendship entity) throws ValidationException {
        if (entity.getIdUser1().equals(entity.getIdUser2())) {
            throw new ValidationException("Un utilizator nu se poate imprieteni cu el insusi!");
        }
    }
}
