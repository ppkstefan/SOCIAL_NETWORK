package repository;

import domain.Friendship;
import domain.exceptions.ValidationException;
import domain.validators.Validator;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PrietenieDbRepository implements Repository<Long, Friendship> {
    private final Validator<Friendship> validator;
    private final String url;
    private final String username;
    private final String password;

    public PrietenieDbRepository(Validator<Friendship> validator, String url, String username, String password) {
        this.validator = validator;
        this.url = url;
        this.username = username;
        this.password = password;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    @Override
    public Optional<Friendship> findOne(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("IDcan t be null");
        }
        for (Friendship f : findAll()) {
            if (f.getId() != null && f.getId().equals(id)) {
                return Optional.of(f);
            }
        }
        return Optional.empty();
    }

    @Override
    public Iterable<Friendship> findAll() {
        List<Friendship> friendships = new ArrayList<>();
        String sql = "SELECT id1, id2, friends_from FROM friendships";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Long id1 = rs.getLong("id1");
                Long id2 = rs.getLong("id2");
                LocalDateTime friendsFrom = rs.getTimestamp("friends_from").toLocalDateTime();
                friendships.add(new Friendship(id1, id2, friendsFrom));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Error reading all the friendships " + e.getMessage(), e);
        }
        return friendships;
    }

    @Override
    public Optional<Friendship> save(Friendship entity) throws ValidationException {
        if (entity == null) {
            throw new IllegalArgumentException("Entity can t be null!");
        }
        validator.validate(entity);

        Long u1 = Math.min(entity.getIdUser1(), entity.getIdUser2());
        Long u2 = Math.max(entity.getIdUser1(), entity.getIdUser2());

        String sql = "INSERT INTO friendships (id1, id2, friends_from) VALUES (?, ?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, u1);
            ps.setLong(2, u2);
            ps.setTimestamp(3, Timestamp.valueOf(entity.getDate()));

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0 ? Optional.empty() : Optional.of(entity);
        } catch (SQLException e) {

            if ("23505".equals(e.getSQLState())) {
                throw new ValidationException("friendship already exists");
            }
            throw new RepositoryException("error adding friendship " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Friendship> delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID can t be null");
        }
        Optional<Friendship> toDelete = findOne(id);
        if (toDelete.isEmpty()) {
            return Optional.empty();
        }

        Friendship f = toDelete.get();
        Long u1 = Math.min(f.getIdUser1(), f.getIdUser2());
        Long u2 = Math.max(f.getIdUser1(), f.getIdUser2());

        String sql = "DELETE FROM friendships WHERE id1 = ? AND id2 = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, u1);
            ps.setLong(2, u2);
            ps.executeUpdate();
            return toDelete;
        } catch (SQLException e) {
            throw new RepositoryException("Error deleting friendship " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Friendship> update(Friendship entity) throws ValidationException {
        if (entity == null) {
            throw new IllegalArgumentException("Entity can t be null");
        }
        validator.validate(entity);

        Long u1 = Math.min(entity.getIdUser1(), entity.getIdUser2());
        Long u2 = Math.max(entity.getIdUser1(), entity.getIdUser2());

        String sql = "UPDATE friendships SET friends_from = ? WHERE id1 = ? AND id2 = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(entity.getDate()));
            ps.setLong(2, u1);
            ps.setLong(3, u2);

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0 ? Optional.empty() : Optional.of(entity);
        } catch (SQLException e) {
            throw new RepositoryException("error updating friendship " + e.getMessage(), e);
        }
    }
}