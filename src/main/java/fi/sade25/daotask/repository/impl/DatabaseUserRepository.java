package fi.sade25.daotask.repository.impl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fi.sade25.daotask.model.User;
import fi.sade25.daotask.repository.UserRepository;

/**
 * Repository implementation that stores user data in H2 database.
 * Uses JDBC for database operations.
 */
public class DatabaseUserRepository implements UserRepository {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseUserRepository.class);
    private static final String DB_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";

    public DatabaseUserRepository() {
        initializeDatabase();
    }

    @Override
    public User save(User user) {
        String sql;
        if (user.getId() == null) {
            sql = "INSERT INTO users (username, email, first_name, last_name, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?)";
        } else {
            sql = "UPDATE users SET username = ?, email = ?, first_name = ?, last_name = ?, updated_at = ? WHERE id = ?";
        }

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getFirstName());
            stmt.setString(4, user.getLastName());

            if (user.getId() == null) {
                user.setCreatedAt(LocalDateTime.now());
                user.setUpdatedAt(LocalDateTime.now());
                stmt.setTimestamp(5, Timestamp.valueOf(user.getCreatedAt()));
                stmt.setTimestamp(6, Timestamp.valueOf(user.getUpdatedAt()));
            } else {
                user.setUpdatedAt(LocalDateTime.now());
                stmt.setTimestamp(5, Timestamp.valueOf(user.getUpdatedAt()));
                stmt.setLong(6, user.getId());
            }

            int affectedRows = stmt.executeUpdate();

            if (user.getId() == null && affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        user.setId(generatedKeys.getLong(1));
                    }
                }
            }

            logger.info("Saved user: {}", user);
            return user;

        } catch (SQLException e) {
            logger.error("Error saving user", e);
            throw new RuntimeException("Failed to save user", e);
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        String sql = "SELECT * FROM users WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = mapResultSetToUser(rs);
                    logger.debug("Found user by ID {}: {}", id, user);
                    return Optional.of(user);
                }
            }

        } catch (SQLException e) {
            logger.error("Error finding user by ID", e);
        }

        logger.debug("User with ID {} not found", id);
        return Optional.empty();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = mapResultSetToUser(rs);
                    logger.debug("Found user by username {}: {}", username, user);
                    return Optional.of(user);
                }
            }

        } catch (SQLException e) {
            logger.error("Error finding user by username", e);
        }

        logger.debug("User with username {} not found", username);
        return Optional.empty();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = mapResultSetToUser(rs);
                    logger.debug("Found user by email {}: {}", email, user);
                    return Optional.of(user);
                }
            }

        } catch (SQLException e) {
            logger.error("Error finding user by email", e);
        }

        logger.debug("User with email {} not found", email);
        return Optional.empty();
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT * FROM users ORDER BY id";
        List<User> users = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }

        } catch (SQLException e) {
            logger.error("Error finding all users", e);
        }

        logger.debug("Found {} users", users.size());
        return users;
    }

    @Override
    public User update(User user) {
        return save(user); // save method handles both insert and update
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Deleted user with ID: {}", id);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error deleting user by ID", e);
        }

        logger.debug("User with ID {} not found for deletion", id);
        return false;
    }

    @Override
    public boolean deleteByUsername(String username) {
        String sql = "DELETE FROM users WHERE username = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Deleted user with username: {}", username);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error deleting user by username", e);
        }

        logger.debug("User with username {} not found for deletion", username);
        return false;
    }

    @Override
    public boolean existsById(Long id) {
        String sql = "SELECT COUNT(*) FROM users WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    boolean exists = rs.getInt(1) > 0;
                    logger.debug("User with ID {} exists: {}", id, exists);
                    return exists;
                }
            }

        } catch (SQLException e) {
            logger.error("Error checking if user exists by ID", e);
        }

        return false;
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM users";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                long count = rs.getLong(1);
                logger.debug("Total user count: {}", count);
                return count;
            }

        } catch (SQLException e) {
            logger.error("Error counting users", e);
        }

        return 0;
    }

    @Override
    public List<User> findByFirstName(String firstName) {
        String sql = "SELECT * FROM users WHERE first_name = ? ORDER BY id";
        List<User> users = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, firstName);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }

        } catch (SQLException e) {
            logger.error("Error finding users by first name", e);
        }

        logger.debug("Found {} users with first name: {}", users.size(), firstName);
        return users;
    }

    @Override
    public List<User> findByLastName(String lastName) {
        String sql = "SELECT * FROM users WHERE last_name = ? ORDER BY id";
        List<User> users = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, lastName);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }

        } catch (SQLException e) {
            logger.error("Error finding users by last name", e);
        }

        logger.debug("Found {} users with last name: {}", users.size(), lastName);
        return users;
    }

    @Override
    public List<User> findByCreatedAtAfter(LocalDateTime date) {
        String sql = "SELECT * FROM users WHERE created_at > ? ORDER BY created_at";
        List<User> users = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(date));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }

        } catch (SQLException e) {
            logger.error("Error finding users created after date", e);
        }

        logger.debug("Found {} users created after: {}", users.size(), date);
        return users;
    }

    private void initializeDatabase() {
        String createTableSql = """
            CREATE TABLE IF NOT EXISTS users (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(50) UNIQUE NOT NULL,
                email VARCHAR(100) UNIQUE NOT NULL,
                first_name VARCHAR(50) NOT NULL,
                last_name VARCHAR(50) NOT NULL,
                created_at TIMESTAMP NOT NULL,
                updated_at TIMESTAMP NOT NULL
            )
            """;

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement()) {

            stmt.execute(createTableSql);
            logger.info("Database table initialized successfully");

        } catch (SQLException e) {
            logger.error("Error initializing database", e);
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        user.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return user;
    }
}
