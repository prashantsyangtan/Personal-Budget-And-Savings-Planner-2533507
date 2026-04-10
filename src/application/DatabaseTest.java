package application;

import java.sql.Connection;

/**
 * Test class to verify database connection and basic operations
 * Run this first to ensure everything is set up correctly
 */
public class DatabaseTest {
    
    public static void main(String[] args) {
        System.out.println("=== Budget Tracker Database Test ===\n");
        
        // Test 1: Database Connection
        System.out.println("Test 1: Testing database connection...");
        if (DBConnection.testConnection()) {
            System.out.println("✓ Database connection successful!\n");
        } else {
            System.out.println("✗ Database connection failed!");
            System.out.println("Please check:");
            System.out.println("  - MySQL server is running");
            System.out.println("  - Database 'budget_tracker' exists");
            System.out.println("  - Username and password in DBConnection.java are correct");
            return;
        }
        
        // Test 2: UserDAO Operations
        System.out.println("Test 2: Testing UserDAO operations...");
        UserDAO userDAO = new UserDAO();
        
        // Test username check (should return false for non-existent user)
        String testUsername = "test_user_" + System.currentTimeMillis();
        boolean usernameExists = userDAO.usernameExists(testUsername);
        if (!usernameExists) {
            System.out.println("✓ Username check working (user doesn't exist)\n");
        } else {
            System.out.println("✗ Username check issue\n");
        }
        
        // Test 3: User Registration
        System.out.println("Test 3: Testing user registration...");
        User testUser = new User();
        testUser.setUsername(testUsername);
        testUser.setEmail(testUsername + "@test.com");
        testUser.setPassword("testpass123");
        testUser.setFullName("Test User");
        
        boolean registered = userDAO.registerUser(testUser);
        if (registered) {
            System.out.println("✓ User registration successful!");
            System.out.println("  Created user: " + testUsername + "\n");
        } else {
            System.out.println("✗ User registration failed\n");
        }
        
        // Test 4: User Authentication
        System.out.println("Test 4: Testing user authentication...");
        User authenticatedUser = userDAO.authenticateUser(testUsername, "testpass123");
        if (authenticatedUser != null) {
            System.out.println("✓ User authentication successful!");
            System.out.println("  Authenticated user: " + authenticatedUser.getUsername());
            System.out.println("  User ID: " + authenticatedUser.getUserId());
            System.out.println("  Email: " + authenticatedUser.getEmail());
            System.out.println("  Full Name: " + authenticatedUser.getFullName() + "\n");
        } else {
            System.out.println("✗ User authentication failed\n");
        }
        
        // Test 5: Duplicate Username Check
        System.out.println("Test 5: Testing duplicate username prevention...");
        boolean duplicateExists = userDAO.usernameExists(testUsername);
        if (duplicateExists) {
            System.out.println("✓ Duplicate username detection working\n");
        } else {
            System.out.println("✗ Duplicate username detection issue\n");
        }
        
        // Test 6: Wrong Password
        System.out.println("Test 6: Testing wrong password...");
        User wrongPasswordUser = userDAO.authenticateUser(testUsername, "wrongpassword");
        if (wrongPasswordUser == null) {
            System.out.println("✓ Wrong password correctly rejected\n");
        } else {
            System.out.println("✗ Security issue: wrong password accepted\n");
        }
        
        System.out.println("\n=== All Tests Completed ===");
        System.out.println("\nNote: A test user was created with username: " + testUsername);
        System.out.println("You can delete it from the database if needed.");
        System.out.println("\nYou can now run LoginPage.java to test the GUI!");
    }
}
