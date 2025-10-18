package fi.sade25.daotask;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fi.sade25.daotask.model.User;
import fi.sade25.daotask.repository.UserRepository;
import fi.sade25.daotask.repository.impl.DatabaseUserRepository;
import fi.sade25.daotask.repository.impl.JsonFileUserRepository;
import fi.sade25.daotask.repository.impl.SerializedFileUserRepository;

/**
 * Test class for Repository pattern implementations.
 * Tests all three repository implementations with common operations.
 */
public class RepositoryPatternTest {

    private UserRepository serializedRepo;
    private UserRepository jsonRepo;
    private UserRepository databaseRepo;

    @BeforeEach
    void setUp() {
        serializedRepo = new SerializedFileUserRepository();
        jsonRepo = new JsonFileUserRepository();
        databaseRepo = new DatabaseUserRepository();
    }

    @Test
    void testSerializedFileRepository() {
        testRepositoryOperations(serializedRepo);
    }

    @Test
    void testJsonFileRepository() {
        testRepositoryOperations(jsonRepo);
    }

    @Test
    void testDatabaseRepository() {
        testRepositoryOperations(databaseRepo);
    }

    private void testRepositoryOperations(UserRepository repository) {
        // Test save operation
        User user = new User("test_user", "test@example.com", "Test", "User");
        User savedUser = repository.save(user);

        assertNotNull(savedUser.getId());
        assertEquals("test_user", savedUser.getUsername());
        assertEquals("test@example.com", savedUser.getEmail());
        assertEquals("Test", savedUser.getFirstName());
        assertEquals("User", savedUser.getLastName());
        assertNotNull(savedUser.getCreatedAt());
        assertNotNull(savedUser.getUpdatedAt());

        // Test findById
        Optional<User> foundUser = repository.findById(savedUser.getId());
        assertTrue(foundUser.isPresent());
        assertEquals(savedUser.getId(), foundUser.get().getId());

        // Test findByUsername
        Optional<User> foundByUsername = repository.findByUsername("test_user");
        assertTrue(foundByUsername.isPresent());
        assertEquals("test_user", foundByUsername.get().getUsername());

        // Test findByEmail
        Optional<User> foundByEmail = repository.findByEmail("test@example.com");
        assertTrue(foundByEmail.isPresent());
        assertEquals("test@example.com", foundByEmail.get().getEmail());

        // Test existsById
        assertTrue(repository.existsById(savedUser.getId()));
        assertFalse(repository.existsById(999L));

        // Test count
        assertEquals(1, repository.count());

        // Test findAll
        List<User> allUsers = repository.findAll();
        assertEquals(1, allUsers.size());
        assertEquals(savedUser.getId(), allUsers.get(0).getId());

        // Test update
        savedUser.setEmail("updated@example.com");
        User updatedUser = repository.update(savedUser);
        assertEquals("updated@example.com", updatedUser.getEmail());

        // Test additional repository methods
        List<User> usersByFirstName = repository.findByFirstName("Test");
        assertEquals(1, usersByFirstName.size());

        List<User> usersByLastName = repository.findByLastName("User");
        assertEquals(1, usersByLastName.size());

        // Test deleteById
        boolean deleted = repository.deleteById(savedUser.getId());
        assertTrue(deleted);
        assertEquals(0, repository.count());

        // Test deleteByUsername (with new user)
        User newUser = new User("delete_user", "delete@example.com", "Delete", "User");
        repository.save(newUser);
        assertEquals(1, repository.count());

        boolean deletedByUsername = repository.deleteByUsername("delete_user");
        assertTrue(deletedByUsername);
        assertEquals(0, repository.count());
    }

    @Test
    void testRepositoryConsistency() {
        // Test that all repositories behave consistently
        User user1 = new User("consistency_user", "consistency@example.com", "Consistency", "Test");

        // Create fresh repository instances for consistency test
        UserRepository serializedRepo = new SerializedFileUserRepository();
        UserRepository jsonRepo = new JsonFileUserRepository();
        UserRepository databaseRepo = new DatabaseUserRepository();

        User saved1 = serializedRepo.save(user1);
        User saved2 = jsonRepo.save(user1);
        User saved3 = databaseRepo.save(user1);

        // All should have IDs assigned
        assertNotNull(saved1.getId());
        assertNotNull(saved2.getId());
        assertNotNull(saved3.getId());

        // All should be findable by username
        assertTrue(serializedRepo.findByUsername("consistency_user").isPresent());
        assertTrue(jsonRepo.findByUsername("consistency_user").isPresent());
        assertTrue(databaseRepo.findByUsername("consistency_user").isPresent());

        // All should have same count
        assertEquals(1, serializedRepo.count());
        assertEquals(1, jsonRepo.count());
        assertEquals(1, databaseRepo.count());
    }
}
