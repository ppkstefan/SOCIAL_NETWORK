package repository.file;

import domain.User;
import domain.validators.Validator;

public class UtilizatorFileRepository extends AbstractFileRepository<Long, User> {
    public UtilizatorFileRepository(Validator<User> validator, String fileName) {
        super(validator, fileName);
    }

    @Override
    protected User extractEntity(String line) {
        line = line.replace("\uFEFF", ""); // Curata caracterul invizibil de pe prima linie
        String[] parts = line.split(";", -1);
        Long id = Long.parseLong(parts[0]);
        User user = new User(parts[1], parts[2]);
        user.setId(id);
        return user;
    }

    @Override
    protected String createEntityAsString(User entity) {
        return entity.getId() + ";" + entity.getFirstName() + ";" + entity.getLastName();
    }
}