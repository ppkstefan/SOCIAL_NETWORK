package repository.db;

import domain.Friendship;
import domain.exceptions.ValidationException;
import domain.validators.Validator;
import domain.User;
import repository.Repository;
import repository.RepositoryException;
import util.paging.Page;
import util.paging.Pageable;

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
            throw new IllegalArgumentException("ID can t be null");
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

    /**
     * Retrieves a paginated list of friends for a given user using a single SQL JOIN query.
     *
     * @param userId   the ID of the user whose friends are queried
     * @param pageable the pagination parameters (pageNumber and pageSize)
     * @return a Page containing the friends on the requested page and the total number of friends
     * @throws IllegalArgumentException if userId is null
     * @throws RepositoryException      if a database access error occurs
     */
    public Page<User> findFriendsOnPage(Long userId, Pageable pageable) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null!");
        }

        List<User> friends = new ArrayList<>();
        int totalCount = 0;

        String countSql = "SELECT COUNT(*) AS total FROM friendships WHERE id1 = ? OR id2 = ?";
        String selectSql = "SELECT u.id, u.first_name, u.last_name " +
                "FROM users u " +
                "JOIN friendships f ON (u.id = f.id1 OR u.id = f.id2) " +
                "WHERE (f.id1 = ? OR f.id2 = ?) AND u.id <> ? " +
                "ORDER BY u.id LIMIT ? OFFSET ?";

        try (Connection connection = getConnection()) {
            try (PreparedStatement countPs = connection.prepareStatement(countSql)) {
                countPs.setLong(1, userId);
                countPs.setLong(2, userId);
                try (ResultSet countRs = countPs.executeQuery()) {
                    if (countRs.next()) {
                        totalCount = countRs.getInt("total");
                    }
                }
            }

            try (PreparedStatement selectPs = connection.prepareStatement(selectSql)) {
                selectPs.setLong(1, userId);
                selectPs.setLong(2, userId);
                selectPs.setLong(3, userId);
                selectPs.setInt(4, pageable.getPageSize());
                selectPs.setInt(5, pageable.getPageNumber() * pageable.getPageSize());

                try (ResultSet rs = selectPs.executeQuery()) {
                    while (rs.next()) {
                        User friend = new User(rs.getString("first_name"), rs.getString("last_name"));
                        friend.setId(rs.getLong("id"));
                        friends.add(friend);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Database error while fetching paginated friends: " + e.getMessage(), e);
        }

        return new Page<>(friends, totalCount);
    }
}