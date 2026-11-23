package repository.file;

import domain.Friendship;
import domain.validators.Validator;

import java.time.LocalDateTime;

public class PrietenieFileRepository extends AbstractFileRepository<Long, Friendship> {
    public PrietenieFileRepository(Validator<Friendship> validator, String fileName) {
        super(validator, fileName);
    }

    @Override
    protected Friendship extractEntity(String line) {
        String[] parts = line.split(";", -1);
        Long id1 = Long.parseLong(parts[0]);
        Long id2 = Long.parseLong(parts[1]);

        Friendship friendship;
        if (parts.length > 2) {
            friendship = new Friendship(id1, id2, LocalDateTime.parse(parts[2]));
        } else {
            friendship = new Friendship(id1, id2);
        }

        friendship.setId(id1 * 1000 + id2);
        return friendship;
    }

    @Override
    protected String createEntityAsString(Friendship entity) {
        return entity.getIdUser1() + ";" + entity.getIdUser2() + ";" + entity.getDate().toString();
    }
}