package fi.sade25.daotask;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fi.sade25.daotask.model.User;
import fi.sade25.daotask.repository.UserRepository;
import fi.sade25.daotask.repository.impl.DatabaseUserRepository;
import fi.sade25.daotask.repository.impl.JsonFileUserRepository;
import fi.sade25.daotask.repository.impl.SerializedFileUserRepository;

/**
 * Main class demonstrating the Repository pattern with three different implementations:
 * 1. SerializedFileUserRepository - stores data in serialized Java objects
 * 2. JsonFileUserRepository - stores data in JSON format
 * 3. DatabaseUserRepository - stores data in H2 database
 *
 * Repository pattern provides a more abstracted interface compared to DAO pattern,
 * focusing on domain objects and providing higher-level operations.
 */
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("Starting Repository Pattern Demonstration");
        System.out.println("=== Repository Pattern Demonstration ===");

        // Demonstrate Serialized File Repository
        demonstrateSerializedFileRepository();

        // Demonstrate JSON File Repository
        demonstrateJsonFileRepository();

        // Demonstrate Database Repository
        demonstrateDatabaseRepository();

        logger.info("Repository Pattern Demonstration completed");
        System.out.println("=== Demonstration completed ===");
    }

    /**
     * Demonstrates the SerializedFileUserRepository implementation
     */
    private static void demonstrateSerializedFileRepository() {
        logger.info("Starting SerializedFileUserRepository demonstration");
        System.out.println("\n--- Serialized File Repository Demo ---");

        UserRepository repository = new SerializedFileUserRepository();

        // Create some test users
        User user1 = new User("john_doe", "john@example.com", "John", "Doe");
        User user2 = new User("jane_smith", "jane@example.com", "Jane", "Smith");

        // Save users
        User savedUser1 = repository.save(user1);
        User savedUser2 = repository.save(user2);

        System.out.println("Saved users:");
        System.out.println("User 1: " + savedUser1);
        System.out.println("User 2: " + savedUser2);

        // Find user by ID
        User foundUser = repository.findById(savedUser1.getId()).orElse(null);
        System.out.println("Found user by ID: " + foundUser);

        // Find user by username
        User foundByUsername = repository.findByUsername("jane_smith").orElse(null);
        System.out.println("Found user by username: " + foundByUsername);

        // Update user
        savedUser1.setEmail("john.doe.updated@example.com");
        User updatedUser = repository.update(savedUser1);
        System.out.println("Updated user: " + updatedUser);

        // Count users
        long count = repository.count();
        System.out.println("Total users: " + count);

        // List all users
        List<User> allUsers = repository.findAll();
        System.out.println("All users:");
        allUsers.forEach(user -> System.out.println("  " + user));

        // Demonstrate additional repository methods
        List<User> johns = repository.findByFirstName("John");
        System.out.println("Users with first name 'John': " + johns.size());

        logger.info("SerializedFileUserRepository demonstration completed");
    }

    /**
     * Demonstrates the JsonFileUserRepository implementation
     */
    private static void demonstrateJsonFileRepository() {
        logger.info("Starting JsonFileUserRepository demonstration");
        System.out.println("\n--- JSON File Repository Demo ---");

        UserRepository repository = new JsonFileUserRepository();

        // Create some test users
        User user1 = new User("alice_wonder", "alice@example.com", "Alice", "Wonder");
        User user2 = new User("bob_builder", "bob@example.com", "Bob", "Builder");

        // Save users
        User savedUser1 = repository.save(user1);
        User savedUser2 = repository.save(user2);

        System.out.println("Saved users:");
        System.out.println("User 1: " + savedUser1);
        System.out.println("User 2: " + savedUser2);

        // Find user by email
        User foundByEmail = repository.findByEmail("bob@example.com").orElse(null);
        System.out.println("Found user by email: " + foundByEmail);

        // Check if user exists
        boolean exists = repository.existsById(savedUser1.getId());
        System.out.println("User exists: " + exists);

        // Delete user
        boolean deleted = repository.deleteByUsername("alice_wonder");
        System.out.println("User deleted: " + deleted);

        // Count remaining users
        long count = repository.count();
        System.out.println("Remaining users: " + count);

        // Demonstrate additional repository methods
        List<User> builders = repository.findByLastName("Builder");
        System.out.println("Users with last name 'Builder': " + builders.size());

        logger.info("JsonFileUserRepository demonstration completed");
    }

    /**
     * Demonstrates the DatabaseUserRepository implementation
     */
    private static void demonstrateDatabaseRepository() {
        logger.info("Starting DatabaseUserRepository demonstration");
        System.out.println("\n--- Database Repository Demo ---");

        UserRepository repository = new DatabaseUserRepository();

        // Create some test users
        User user1 = new User("charlie_brown", "charlie@example.com", "Charlie", "Brown");
        User user2 = new User("diana_prince", "diana@example.com", "Diana", "Prince");
        User user3 = new User("eve_adam", "eve@example.com", "Eve", "Adam");

        // Save users
        User savedUser1 = repository.save(user1);
        User savedUser2 = repository.save(user2);
        User savedUser3 = repository.save(user3);

        System.out.println("Saved users:");
        System.out.println("User 1: " + savedUser1);
        System.out.println("User 2: " + savedUser2);
        System.out.println("User 3: " + savedUser3);

        // Find user by ID
        User foundUser = repository.findById(savedUser2.getId()).orElse(null);
        System.out.println("Found user by ID: " + foundUser);

        // Update user
        savedUser3.setFirstName("Evelyn");
        savedUser3.setLastName("Adams");
        User updatedUser = repository.update(savedUser3);
        System.out.println("Updated user: " + updatedUser);

        // List all users
        List<User> allUsers = repository.findAll();
        System.out.println("All users in database:");
        allUsers.forEach(user -> System.out.println("  " + user));

        // Demonstrate additional repository methods
        List<User> charlies = repository.findByFirstName("Charlie");
        System.out.println("Users with first name 'Charlie': " + charlies.size());

        // Find users created after a specific time
        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(1);
        List<User> recentUsers = repository.findByCreatedAtAfter(cutoffTime);
        System.out.println("Users created in the last minute: " + recentUsers.size());

        // Delete a user
        boolean deleted = repository.deleteById(savedUser1.getId());
        System.out.println("User deleted: " + deleted);

        // Final count
        long finalCount = repository.count();
        System.out.println("Final user count: " + finalCount);

        logger.info("DatabaseUserRepository demonstration completed");
    }
}
