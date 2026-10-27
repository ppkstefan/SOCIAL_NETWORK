package repository;

import domain.Friendship;
import domain.validators.Validator;

public class PrietenieDbRepository implements Repository<Long, Friendship> {

    public PrietenieDbRepository(Validator<Friendship> validator, String url, String user, String password) {
        // Constructor schelet pregătit pentru conectarea JDBC la baza de date[cite: 9]
    }

    @Override
    public Friendship findOne(Long id) {
        throw new UnsupportedOperationException("Persistenta in baza de date nu este inca implementata.");
    }

    @Override
    public Iterable<Friendship> findAll() {
        throw new UnsupportedOperationException("Persistenta in baza de date nu este inca implementata.");
    }

    @Override
    public Friendship save(Friendship entity) {
        throw new UnsupportedOperationException("Persistenta in baza de date nu este inca implementata.");
    }

    @Override
    public Friendship delete(Long id) {
        throw new UnsupportedOperationException("Persistenta in baza de date nu este inca implementata.");
    }

    @Override
    public Friendship update(Friendship entity) {
        throw new UnsupportedOperationException("Persistenta in baza de date nu este inca implementata.");
    }
}