package repository;

import domain.User;
import domain.exceptions.ValidationException;
import domain.validators.Validator;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UtilizatorDbRepository implements Repository<Long, User> {
    private final Validator<User> validator;
    private final String url;
    private final String username;
    private final String password;

    public UtilizatorDbRepository(Validator<User> validator, String url, String username, String password) {
        this.validator = validator;
        this.url = url;
        this.username = username;
        this.password = password;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Finds a user by ID in the PostgreSQL database.
     *
     * @param id the ID of the user to find
     * @return an Optional containing the found user, or empty if not found
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Optional<User> findOne(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID can t be null!");
        }
        String sql = "SELECT id, first_name, last_name FROM users WHERE id = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User(rs.getString("first_name"), rs.getString("last_name"));
                    user.setId(rs.getLong("id"));
                    return Optional.of(user);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("error finding the user " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    /**
     * Retrieves all users from the database.
     *
     * @return an Iterable containing all users
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Iterable<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, first_name, last_name FROM users";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                User user = new User(rs.getString("first_name"), rs.getString("last_name"));
                user.setId(rs.getLong("id"));
                users.add(user);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erro reading all the users " + e.getMessage(), e);
        }
        return users;
    }

    /**
     * Saves a new user and assigns the database-generated ID to the entity.
     *
     * @param entity the user to save
     * @return Optional.empty() if saved successfully
     * @throws IllegalArgumentException if entity is null
     * @throws ValidationException      if the user is invalid
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Optional<User> save(User entity) throws ValidationException {
        if (entity == null) {
            throw new IllegalArgumentException("Entity can t be null");
        }
        validator.validate(entity);

        String sql = "INSERT INTO users (first_name, last_name) VALUES (?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        entity.setId(generatedKeys.getLong(1));
                    }
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Error adding an user " + e.getMessage(), e);
        }
        return Optional.of(entity);
    }

    /**
     * Deletes a user by ID.
     *
     * @param id the ID of the user to delete
     * @return an Optional containing the deleted user, or empty if the ID did not exist
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Optional<User> delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID can t be null!");
        }
        Optional<User> userToDelete = findOne(id);
        if (userToDelete.isEmpty()) {
            return Optional.empty();
        }

        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
            return userToDelete;
        } catch (SQLException e) {
            throw new RepositoryException("error deleting user " + e.getMessage(), e);
        }
    }

    /**
     * Updates an existing user in the database.
     *
     * @param entity the user with updated fields
     * @return Optional.empty() if updated, or Optional containing the entity if ID does not exist
     * @throws IllegalArgumentException if entity is null
     * @throws ValidationException      if the user is invalid
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Optional<User> update(User entity) throws ValidationException {
        if (entity == null) {
            throw new IllegalArgumentException("Entity can t be null!");
        }
        validator.validate(entity);

        String sql = "UPDATE users SET first_name = ?, last_name = ? WHERE id = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());
            ps.setLong(3, entity.getId());

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0 ? Optional.empty() : Optional.of(entity);
        } catch (SQLException e) {
            throw new RepositoryException("error updating " + e.getMessage(), e);
        }
    }
}