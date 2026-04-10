import mysql.connector
from mysql.connector import Error

try:
    # Connect to MySQL without specifying a database
    connection = mysql.connector.connect(
        host='localhost',
        user='root',
        password='732201'
    )
    
    if connection.is_connected():
        cursor = connection.cursor()
        
        # Drop existing database
        print("Dropping existing budget_tracker database...")
        cursor.execute("DROP DATABASE IF EXISTS budget_tracker")
        print("✓ Database dropped")
        
        # Create new database
        print("Creating new budget_tracker database...")
        cursor.execute("CREATE DATABASE budget_tracker")
        print("✓ Database created")
        
        # Select the database
        cursor.execute("USE budget_tracker")
        
        # Create users table
        print("Creating users table...")
        users_table = """
        CREATE TABLE users (
            user_id INT PRIMARY KEY AUTO_INCREMENT,
            username VARCHAR(100) NOT NULL UNIQUE,
            email VARCHAR(100) NOT NULL UNIQUE,
            password VARCHAR(255) NOT NULL,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        )
        """
        cursor.execute(users_table)
        print("✓ Users table created")
        
        # Create transactions table
        print("Creating transactions table...")
        transactions_table = """
        CREATE TABLE transactions (
            id INT PRIMARY KEY AUTO_INCREMENT,
            user_id INT NOT NULL,
            type VARCHAR(50) NOT NULL,
            category VARCHAR(100) NOT NULL,
            description TEXT,
            amount DECIMAL(10, 2) NOT NULL,
            date DATE NOT NULL,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
        )
        """
        cursor.execute(transactions_table)
        print("✓ Transactions table created")
        
        # Create budgets table
        print("Creating budgets table...")
        budgets_table = """
        CREATE TABLE budgets (
            id INT PRIMARY KEY AUTO_INCREMENT,
            user_id INT NOT NULL,
            category VARCHAR(100) NOT NULL,
            budget_limit DECIMAL(10, 2) NOT NULL,
            spent DECIMAL(10, 2) DEFAULT 0,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
            UNIQUE KEY unique_user_category (user_id, category)
        )
        """
        cursor.execute(budgets_table)
        print("✓ Budgets table created")
        
        # Create savings_goals table
        print("Creating savings_goals table...")
        goals_table = """
        CREATE TABLE savings_goals (
            id INT PRIMARY KEY AUTO_INCREMENT,
            user_id INT NOT NULL,
            name VARCHAR(200) NOT NULL,
            target_amount DECIMAL(10, 2) NOT NULL,
            current_amount DECIMAL(10, 2) DEFAULT 0,
            deadline DATE,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
            UNIQUE KEY unique_user_goal (user_id, name)
        )
        """
        cursor.execute(goals_table)
        print("✓ Savings_goals table created")
        
        # Insert default user
        print("Creating default user...")
        insert_user = "INSERT INTO users (username, email, password) VALUES (%s, %s, %s)"
        cursor.execute(insert_user, ('prashant', 'prashant@example.com', 'password'))
        connection.commit()
        print("✓ Default user 'prashant' created")
        
        print("\n✅ Database reset completed successfully!")
        print("You can now run the application. Default login:")
        print("  Username: prashant")
        print("  Password: password")
        
        cursor.close()
        
except Error as e:
    print(f"❌ Error: {e}")
    
finally:
    if connection.is_connected():
        connection.close()
        print("\n✓ MySQL connection closed")
