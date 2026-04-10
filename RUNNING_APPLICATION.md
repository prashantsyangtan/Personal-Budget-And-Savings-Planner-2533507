# Budget Tracker - Running the Application

## Quick Start

### Option 1: Using the Batch File (EASIEST)
1. Double-click `run_app.bat` in the project root directory
2. The application will launch automatically

### Option 2: Using Eclipse IDE
1. Right-click on the project in Eclipse
2. Select "Run As" > "Run Configurations..."
3. Create a new JavaFX Application configuration
4. Set the main class to: `application.BudgetTrackerGUI`
5. In the Arguments tab, add VM arguments:
   ```
   --module-path C:/javafx-sdk-26/lib --add-modules javafx.controls,javafx.fxml
   ```
6. Click "Run"

### Option 3: Using Command Line
```bash
cd C:\Users\lamap\eclipse-workspace\Final

"C:\Program Files\Java\jdk-25\bin\java" ^
  --module-path "C:/javafx-sdk-26/lib" ^
  --add-modules javafx.controls,javafx.fxml ^
  -cp "bin;C:/javafx-sdk-26/lib/*;D:/PCPS/ST/mysql-connector-j-9.6.0/mysql-connector-j-9.6.0.jar" ^
  application.BudgetTrackerGUI
```

## System Requirements

- **Java Runtime**: JDK 25 (installed at `C:\Program Files\Java\jdk-25`)
- **JavaFX SDK**: 26 (installed at `C:\javafx-sdk-26`)
- **MySQL**: Running with database `budget_tracker` 
- **MySQL Connector**: `mysql-connector-j-9.6.0.jar` (located at `D:\PCPS\ST\mysql-connector-j-9.6.0\`)

## Compilation

If you need to recompile the code:

```bash
cd C:\Users\lamap\eclipse-workspace\Final

"C:\Program Files\Java\jdk-25\bin\javac" ^
  -cp "C:/javafx-sdk-26/lib/*;D:/PCPS/ST/mysql-connector-j-9.6.0/mysql-connector-j-9.6.0.jar" ^
  -d bin ^
  src/application/*.java
```

## Database Setup

Before running the application:

1. Ensure MySQL is running
2. Run the database initialization SQL:
   - Either let the application auto-create tables (recommended)
   - Or manually run `reset_database.sql` using MySQL

## Default Login

- **Username**: prashant
- **Password**: password

## Troubleshooting

### "Could not find or load main class application.BudgetTrackerGUI"
- Ensure the application is compiled (check `bin/application/` directory)
- Run `run_app.bat` or recompile using the command above

### "JavaFX JMODS are not found"
- Use the `run_app.bat` file which handles the module path correctly
- Or ensure you're using JDK 25 with the correct module path

### Database Connection Errors
- Check that MySQL is running
- Verify the database exists: `CREATE DATABASE budget_tracker;`
- Run `reset_database.sql` if tables are missing

### Port Already in Use
- The application may already be running
- Close any existing instances and try again

## Files in Project

- `run_app.bat` - Application launcher
- `reset_database.sql` - Database initialization script
- `DATABASE_FIX_SUMMARY.md` - Database troubleshooting guide
- `src/` - Source code
- `bin/` - Compiled class files

