package repository;

import domain.Friendship;
import domain.validators.Validator;
import java.util.Optional;

public class PrietenieDbRepository implements Repository<Long, Friendship> {

    public PrietenieDbRepository(Validator<Friendship> validator, String url, String user, String password) {
        // Constructor schelet
    }

    @Override
    public Optional<Friendship> findOne(Long id) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterable<Friendship> findAll() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Optional<Friendship> save(Friendship entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Optional<Friendship> delete(Long id) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Optional<Friendship> update(Friendship entity) {
        throw new UnsupportedOperationException();
    }
}