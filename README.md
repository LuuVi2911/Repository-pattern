# Repository Pattern Implementation

This project demonstrates the **Repository Pattern** implementation with three different persistence mechanisms:

1. **SerializedFileUserRepository** - stores data in serialized Java objects
2. **JsonFileUserRepository** - stores data in JSON format
3. **DatabaseUserRepository** - stores data in H2 database

## Project Structure

```
src/main/java/fi/sade25/daotask/
├── model/
│   └── User.java                    # User entity
├── repository/
│   ├── UserRepository.java          # Repository interface
│   └── impl/
│       ├── SerializedFileUserRepository.java
│       ├── JsonFileUserRepository.java
│       └── DatabaseUserRepository.java
└── Main.java                        # Demonstration class
```

## Features

### Core Operations

- `save(User)` - Save or update a user
- `findById(Long)` - Find user by ID
- `findByUsername(String)` - Find user by username
- `findByEmail(String)` - Find user by email
- `findAll()` - Get all users
- `update(User)` - Update existing user
- `deleteById(Long)` - Delete user by ID
- `deleteByUsername(String)` - Delete user by username
- `existsById(Long)` - Check if user exists
- `count()` - Count total users

### Additional Repository Methods

- `findByFirstName(String)` - Find users by first name
- `findByLastName(String)` - Find users by last name
- `findByCreatedAtAfter(LocalDateTime)` - Find users created after date

## Running the Application

### Prerequisites

- Java 17+
- Maven 3.6+

### Build and Run

```bash
# Compile the project
mvn compile

# Run the demonstration
mvn exec:java

# Run tests
mvn test
```

## Persistence Mechanisms

### 1. Serialized File Storage

- **File**: `users.ser`
- **Format**: Java serialization
- **Pros**: Simple, preserves object state
- **Cons**: Not human-readable, Java-specific

### 2. JSON File Storage

- **File**: `users.json`
- **Format**: JSON
- **Pros**: Human-readable, language-agnostic
- **Cons**: Larger file size, type information lost

### 3. Database Storage

- **Database**: H2 in-memory
- **Format**: Relational tables
- **Pros**: ACID properties, complex queries
- **Cons**: Requires database setup

## Logging

The application uses SLF4J with Logback for logging. Logs are written to:

- Console output
- `logs/repository-application.log` file

## Design Patterns Used

1. **Repository Pattern** - Main pattern for data access abstraction
2. **Strategy Pattern** - Different repository implementations
3. **Template Method Pattern** - Common operations across implementations

## Benefits of Repository Pattern

1. **Abstraction**: Hides data access complexity
2. **Testability**: Easy to mock for unit testing
3. **Flexibility**: Can switch implementations easily
4. **Domain Focus**: Business-oriented operations
5. **Consistency**: Uniform interface across different data sources
