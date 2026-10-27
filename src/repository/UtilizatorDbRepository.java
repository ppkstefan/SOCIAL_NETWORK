package repository;
import domain.User;
import domain.validators.Validator;
public class UtilizatorDbRepository implements Repository<Long, User> {
    public UtilizatorDbRepository(Validator<User> validator, String url, String user, String password) {}
    @Override public User findOne(Long id) { throw new UnsupportedOperationException(); }
    @Override public Iterable<User> findAll() { throw new UnsupportedOperationException(); }
    @Override public User save(User entity) { throw new UnsupportedOperationException(); }
    @Override public User delete(Long id) { throw new UnsupportedOperationException(); }
    @Override public User update(User entity) { throw new UnsupportedOperationException(); }
}