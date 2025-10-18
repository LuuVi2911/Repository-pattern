package fi.sade25.daotask.repository;

import java.util.List;
import java.util.Optional;

import fi.sade25.daotask.model.User;

/**
 * Repository interface for User entities.
 * Defines the contract for user data persistence operations using Repository pattern.
 * Repository pattern provides a more abstracted interface compared to DAO pattern.
 */
public interface UserRepository {

    /**
     * Save a user to the data store.
     * If the user has no ID, it will be assigned one.
     * If the user has an ID, it will be updated.
     *
     * @param user the user to save
     * @return the saved user with assigned ID
     */
    User save(User user);

    /**
     * Find a user by their ID.
     *
     * @param id the user ID
     * @return Optional containing the user if found, empty otherwise
     */
    Optional<User> findById(Long id);

    /**
     * Find a user by their username.
     *
     * @param username the username
     * @return Optional containing the user if found, empty otherwise
     */
    Optional<User> findByUsername(String username);

    /**
     * Find a user by their email.
     *
     * @param email the email address
     * @return Optional containing the user if found, empty otherwise
     */
    Optional<User> findByEmail(String email);

    /**
     * Get all users from the data store.
     *
     * @return list of all users
     */
    List<User> findAll();

    /**
     * Update an existing user.
     *
     * @param user the user to update
     * @return the updated user
     */
    User update(User user);

    /**
     * Delete a user by their ID.
     *
     * @param id the user ID
     * @return true if the user was deleted, false if not found
     */
    boolean deleteById(Long id);

    /**
     * Delete a user by their username.
     *
     * @param username the username
     * @return true if the user was deleted, false if not found
     */
    boolean deleteByUsername(String username);

    /**
     * Check if a user exists by ID.
     *
     * @param id the user ID
     * @return true if the user exists, false otherwise
     */
    boolean existsById(Long id);

    /**
     * Count the total number of users.
     *
     * @return the number of users
     */
    long count();

    /**
     * Find users by first name.
     *
     * @param firstName the first name to search for
     * @return list of users with matching first name
     */
    List<User> findByFirstName(String firstName);

    /**
     * Find users by last name.
     *
     * @param lastName the last name to search for
     * @return list of users with matching last name
     */
    List<User> findByLastName(String lastName);

    /**
     * Find users created after a specific date.
     *
     * @param date the date to search from
     * @return list of users created after the specified date
     */
    List<User> findByCreatedAtAfter(java.time.LocalDateTime date);
}
