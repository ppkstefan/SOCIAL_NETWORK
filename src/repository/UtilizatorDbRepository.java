package repository;

import domain.User;
import domain.validators.Validator;
import java.util.Optional;

public class UtilizatorDbRepository implements Repository<Long, User> {

    public UtilizatorDbRepository(Validator<User> validator, String url, String user, String password) {
        // Constructor schelet
    }

    @Override
    public Optional<User> findOne(Long id) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterable<User> findAll() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Optional<User> save(User entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Optional<User> delete(Long id) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Optional<User> update(User entity) {
        throw new UnsupportedOperationException();
    }
}