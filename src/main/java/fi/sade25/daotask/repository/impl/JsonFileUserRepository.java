package fi.sade25.daotask.repository.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import fi.sade25.daotask.model.User;
import fi.sade25.daotask.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Repository implementation that stores user data in JSON format.
 * Uses Jackson ObjectMapper for JSON serialization/deserialization.
 */
public class JsonFileUserRepository implements UserRepository {
    private static final Logger logger = LoggerFactory.getLogger(JsonFileUserRepository.class);
    private static final String DATA_FILE = "users.json";

    private Map<Long, User> users;
    private AtomicLong nextId;
    private final ObjectMapper objectMapper;

    public JsonFileUserRepository() {
        this.users = new HashMap<>();
        this.nextId = new AtomicLong(1);
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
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
        try {
            File file = new File(DATA_FILE);
            if (file.exists()) {
                List<User> userList = objectMapper.readValue(file, new TypeReference<List<User>>() {});
                this.users = userList.stream()
                        .collect(Collectors.toMap(User::getId, user -> user));

                // Find the highest ID to set nextId appropriately
                long maxId = users.keySet().stream().mapToLong(Long::longValue).max().orElse(0);
                this.nextId = new AtomicLong(maxId + 1);

                logger.info("Loaded {} users from JSON file", users.size());
            } else {
                logger.info("JSON file not found, starting with empty repository");
            }
        } catch (IOException e) {
            logger.error("Error loading data from JSON file", e);
        }
    }

    private void saveData() {
        try {
            List<User> userList = new ArrayList<>(users.values());
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(DATA_FILE), userList);
            logger.debug("Saved {} users to JSON file", users.size());
        } catch (IOException e) {
            logger.error("Error saving data to JSON file", e);
        }
    }
}
