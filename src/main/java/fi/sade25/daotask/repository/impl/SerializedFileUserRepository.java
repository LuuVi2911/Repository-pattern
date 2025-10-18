package fi.sade25.daotask.repository.impl;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fi.sade25.daotask.model.User;
import fi.sade25.daotask.repository.UserRepository;

/**
 * Repository implementation that stores user data in serialized Java objects.
 * Uses ObjectOutputStream and ObjectInputStream for persistence.
 */
public class SerializedFileUserRepository implements UserRepository {
    private static final Logger logger = LoggerFactory.getLogger(SerializedFileUserRepository.class);
    private static final String DATA_FILE = "users.ser";

    private Map<Long, User> users;
    private AtomicLong nextId;

    public SerializedFileUserRepository() {
        this.users = new HashMap<>();
        this.nextId = new AtomicLong(1);
        loadData();
    }

    @Override
    public User save(User user) {
        if (user.getId() == null) {
            user.setId(nextId.getAndIncrement());
            user.setCreatedAt(LocalDateTime.now());
        }
        user.setUpdatedAt(LocalDateTime.now());
        users.put(user.getId(), user);
        saveData();
        logger.info("Saved user: {}", user);
        return user;
    }

    @Override
    public Optional<User> findById(Long id) {
        User user = users.get(id);
        logger.debug("Found user by ID {}: {}", id, user);
        return Optional.ofNullable(user);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        User user = users.values().stream()
                .filter(u -> username.equals(u.getUsername()))
                .findFirst()
                .orElse(null);
        logger.debug("Found user by username {}: {}", username, user);
        return Optional.ofNullable(user);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        User user = users.values().stream()
                .filter(u -> email.equals(u.getEmail()))
                .findFirst()
                .orElse(null);
        logger.debug("Found user by email {}: {}", email, user);
        return Optional.ofNullable(user);
    }

    @Override
    public List<User> findAll() {
        List<User> allUsers = new ArrayList<>(users.values());
        logger.debug("Found {} users", allUsers.size());
        return allUsers;
    }

    @Override
    public User update(User user) {
        if (user.getId() == null || !users.containsKey(user.getId())) {
            throw new IllegalArgumentException("User not found for update");
        }
        user.setUpdatedAt(LocalDateTime.now());
        users.put(user.getId(), user);
        saveData();
        logger.info("Updated user: {}", user);
        return user;
    }

    @Override
    public boolean deleteById(Long id) {
        User removed = users.remove(id);
        if (removed != null) {
            saveData();
            logger.info("Deleted user with ID: {}", id);
            return true;
        }
        logger.debug("User with ID {} not found for deletion", id);
        return false;
    }

    @Override
    public boolean deleteByUsername(String username) {
        Optional<User> user = findByUsername(username);
        if (user.isPresent()) {
            return deleteById(user.get().getId());
        }
        return false;
    }

    @Override
    public boolean existsById(Long id) {
        boolean exists = users.containsKey(id);
        logger.debug("User with ID {} exists: {}", id, exists);
        return exists;
    }

    @Override
    public long count() {
        long count = users.size();
        logger.debug("Total user count: {}", count);
        return count;
    }

    @Override
    public List<User> findByFirstName(String firstName) {
        List<User> usersByFirstName = this.users.values().stream()
                .filter(u -> firstName.equals(u.getFirstName()))
                .collect(Collectors.toList());
        logger.debug("Found {} users with first name: {}", usersByFirstName.size(), firstName);
        return usersByFirstName;
    }

    @Override
    public List<User> findByLastName(String lastName) {
        List<User> usersByLastName = this.users.values().stream()
                .filter(u -> lastName.equals(u.getLastName()))
                .collect(Collectors.toList());
        logger.debug("Found {} users with last name: {}", usersByLastName.size(), lastName);
        return usersByLastName;
    }

    @Override
    public List<User> findByCreatedAtAfter(LocalDateTime date) {
        List<User> usersByDate = this.users.values().stream()
                .filter(u -> u.getCreatedAt().isAfter(date))
                .collect(Collectors.toList());
        logger.debug("Found {} users created after: {}", usersByDate.size(), date);
        return usersByDate;
    }

    private void loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            @SuppressWarnings("unchecked")
            Map<Long, User> loadedUsers = (Map<Long, User>) ois.readObject();
            this.users = loadedUsers;

            // Find the highest ID to set nextId appropriately
            long maxId = users.keySet().stream().mapToLong(Long::longValue).max().orElse(0);
            this.nextId = new AtomicLong(maxId + 1);

            logger.info("Loaded {} users from serialized file", users.size());
        } catch (FileNotFoundException e) {
            logger.info("Data file not found, starting with empty repository");
        } catch (IOException | ClassNotFoundException e) {
            logger.error("Error loading data from file", e);
        }
    }

    private void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(users);
            logger.debug("Saved {} users to serialized file", users.size());
        } catch (IOException e) {
            logger.error("Error saving data to file", e);
        }
    }
}
