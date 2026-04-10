package application;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Database Manager for Personal Budget Tracker
 * Handles all MySQL database operations
 */
public class DatabaseManager {
    
    // Use the actual database name; updated to 'prashant'
    private static final String DB_URL = "jdbc:mysql://localhost:3306/budget_tracker";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "732201";
    
    private Connection connection;
    
    public DatabaseManager() {
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
        }
    }
    
    /**
     * Establish database connection
     */
    public boolean connect() {
        try {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Database connected successfully!");
            return true;
        } catch (SQLException e) {
            System.err.println("Failed to connect to database!");
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Close database connection
     */
    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Initialize database schema
     */
    public void initializeDatabase() {
        try {
            Statement stmt = connection.createStatement();
            
            // Create users table first
            String createUsersTable = 
                "CREATE TABLE IF NOT EXISTS users (" +
                "user_id INT PRIMARY KEY AUTO_INCREMENT, " +
                "username VARCHAR(100) NOT NULL UNIQUE, " +
                "email VARCHAR(100) NOT NULL UNIQUE, " +
                "password VARCHAR(255) NOT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
            stmt.executeUpdate(createUsersTable);
            
            // Create transactions table
            String createTransactionsTable = 
                "CREATE TABLE IF NOT EXISTS transactions (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "user_id INT NOT NULL, " +
                "type VARCHAR(50) NOT NULL, " +
                "category VARCHAR(100) NOT NULL, " +
                "description TEXT, " +
                "amount DECIMAL(10, 2) NOT NULL, " +
                "date DATE NOT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE" +
                ")";
            stmt.executeUpdate(createTransactionsTable);
            
            // Create budgets table
            String createBudgetsTable = 
                "CREATE TABLE IF NOT EXISTS budgets (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "user_id INT NOT NULL, " +
                "category VARCHAR(100) NOT NULL, " +
                "budget_limit DECIMAL(10, 2) NOT NULL, " +
                "spent DECIMAL(10, 2) DEFAULT 0, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE, " +
                "UNIQUE KEY unique_user_category (user_id, category)" +
                ")";
            stmt.executeUpdate(createBudgetsTable);
            
            // Create savings_goals table
            String createGoalsTable = 
                "CREATE TABLE IF NOT EXISTS savings_goals (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "user_id INT NOT NULL, " +
                "name VARCHAR(200) NOT NULL, " +
                "target_amount DECIMAL(10, 2) NOT NULL, " +
                "current_amount DECIMAL(10, 2) DEFAULT 0, " +
                "deadline DATE, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE, " +
                "UNIQUE KEY unique_user_goal (user_id, name)" +
                ")";
            stmt.executeUpdate(createGoalsTable);
            
             System.out.println("Database tables initialized successfully!");
             stmt.close();
             
             // Create default user if none exists
             createDefaultUser();
             
         } catch (SQLException e) {
             System.err.println("Failed to initialize database!");
             e.printStackTrace();
         }
    }
    
    /**
     * Create a default user if no users exist
     */
    private void createDefaultUser() {
        try {
            // Check if any users exist
            String checkSql = "SELECT COUNT(*) FROM users";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(checkSql);
            
            int userCount = 0;
            if (rs.next()) {
                userCount = rs.getInt(1);
            }
            
            // If no users, create default user
            if (userCount == 0) {
                String insertSql = "INSERT INTO users (username, email, password) VALUES (?, ?, ?)";
                PreparedStatement pstmt = connection.prepareStatement(insertSql);
                pstmt.setString(1, "prashant");
                pstmt.setString(2, "prashant@example.com");
                pstmt.setString(3, "password");
                pstmt.executeUpdate();
                pstmt.close();
                System.out.println("Default user created successfully!");
            }
            
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // ========== TRANSACTION OPERATIONS ==========
    
    /**
     * Add a new transaction
     */
    public boolean addTransaction(BudgetTrackerGUI.Transaction transaction) {
        String sql = "INSERT INTO transactions (user_id, type, category, description, amount, date) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, transaction.getUserId());
            pstmt.setString(2, transaction.getType());
            pstmt.setString(3, transaction.getCategory());
            pstmt.setString(4, transaction.getDescription());
            pstmt.setDouble(5, transaction.getAmount());
            pstmt.setString(6, transaction.getDate());
            
            int rowsAffected = pstmt.executeUpdate();
            
            // Update budget spent if it's an expense
            if (transaction.getType().equals("Expense")) {
                updateBudgetSpent(transaction.getUserId(), transaction.getCategory(), transaction.getAmount());
            }
            
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get all transactions
     */
    public List<BudgetTrackerGUI.Transaction> getAllTransactions(int userId) {
        List<BudgetTrackerGUI.Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE user_id = ? ORDER BY date DESC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                transactions.add(new BudgetTrackerGUI.Transaction(
                    rs.getInt("user_id"),
                    rs.getString("type"),
                    rs.getString("category"),
                    rs.getString("description"),
                    rs.getDouble("amount"),
                    rs.getString("date")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return transactions;
    }
    
    /**
     * Delete a transaction
     */
    public boolean deleteTransaction(BudgetTrackerGUI.Transaction transaction) {
        String sql = "DELETE FROM transactions WHERE type = ? AND category = ? AND description = ? AND amount = ? AND date = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, transaction.getType());
            pstmt.setString(2, transaction.getCategory());
            pstmt.setString(3, transaction.getDescription());
            pstmt.setDouble(4, transaction.getAmount());
            pstmt.setString(5, transaction.getDate());
            
            int rowsAffected = pstmt.executeUpdate();
            
            // Update budget spent if it's an expense
            if (transaction.getType().equals("Expense")) {
                updateBudgetSpent(transaction.getUserId(), transaction.getCategory(), -transaction.getAmount());
            }
            
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // ========== BUDGET OPERATIONS ==========
    
    /**
     * Add a new budget
     */
    public boolean addBudget(BudgetTrackerGUI.Budget budget) {
        String sql = "INSERT INTO budgets (user_id, category, budget_limit, spent) VALUES (?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE budget_limit = ?, spent = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, budget.getUserId());
            pstmt.setString(2, budget.getCategory());
            pstmt.setDouble(3, budget.getLimit());
            pstmt.setDouble(4, budget.getSpent());
            pstmt.setDouble(5, budget.getLimit());
            pstmt.setDouble(6, budget.getSpent());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get all budgets
     */
    public List<BudgetTrackerGUI.Budget> getAllBudgets(int userId) {
        List<BudgetTrackerGUI.Budget> budgets = new ArrayList<>();
        String sql = "SELECT * FROM budgets WHERE user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                budgets.add(new BudgetTrackerGUI.Budget(
                    rs.getInt("user_id"),
                    rs.getString("category"),
                    rs.getDouble("budget_limit"),
                    rs.getDouble("spent")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return budgets;
    }
    
    /**
     * Update budget limit
     */
    public boolean updateBudgetLimit(int userId, String category, double newLimit) {
        String sql = "UPDATE budgets SET budget_limit = ? WHERE category = ? AND user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDouble(1, newLimit);
            pstmt.setString(2, category);
            pstmt.setInt(3, userId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Update budget spent amount
     */
    private void updateBudgetSpent(int userId, String category, double amount) {
        String sql = "UPDATE budgets SET spent = spent + ? WHERE category = ? AND user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDouble(1, amount);
            pstmt.setString(2, category);
            pstmt.setInt(3, userId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Delete a budget
     */
    public boolean deleteBudget(int userId, String category) {
        String sql = "DELETE FROM budgets WHERE category = ? AND user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, category);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // ========== SAVINGS GOAL OPERATIONS ==========
    
    /**
     * Add a new savings goal
     */
    public boolean addSavingsGoal(BudgetTrackerGUI.SavingsGoal goal) {
        String sql = "INSERT INTO savings_goals (user_id, name, target_amount, current_amount, deadline) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, goal.getUserId());
            pstmt.setString(2, goal.getName());
            pstmt.setDouble(3, goal.getTargetAmount());
            pstmt.setDouble(4, goal.getCurrentAmount());
            pstmt.setString(5, goal.getDeadline());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get all savings goals
     */
    public List<BudgetTrackerGUI.SavingsGoal> getAllSavingsGoals(int userId) {
        List<BudgetTrackerGUI.SavingsGoal> goals = new ArrayList<>();
        String sql = "SELECT * FROM savings_goals WHERE user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                goals.add(new BudgetTrackerGUI.SavingsGoal(
                    rs.getInt("user_id"),
                    rs.getString("name"),
                    rs.getDouble("target_amount"),
                    rs.getDouble("current_amount"),
                    rs.getString("deadline")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return goals;
    }
    
    /**
     * Update savings goal amount
     */
    public boolean updateSavingsGoalAmount(int userId, String name, double newAmount) {
        String sql = "UPDATE savings_goals SET current_amount = ? WHERE name = ? AND user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDouble(1, newAmount);
            pstmt.setString(2, name);
            pstmt.setInt(3, userId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Delete a savings goal
     */
    public boolean deleteSavingsGoal(int userId, String name) {
        String sql = "DELETE FROM savings_goals WHERE name = ? AND user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Recalculate all budget spent amounts from transactions
     */
    public void recalculateBudgets(int userId) {
        String sql = "UPDATE budgets b SET spent = (" +
                     "SELECT COALESCE(SUM(amount), 0) FROM transactions " +
                     "WHERE category = b.category AND type = 'Expense' AND user_id = b.user_id) " +
                     "WHERE user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
            System.out.println("Budgets recalculated successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}