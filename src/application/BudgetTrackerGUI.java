package application;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Personal Budget and Expense Tracker - JavaFX GUI Application with MySQL Integration
 * 
 * This JavaFX application provides a graphical user interface for the
 * Personal Budget and Expense Tracker system with MySQL database support, demonstrating:
 * - Event-driven programming
 * - MVC pattern implementation
 * - Database integration with MySQL
 * - Data visualization with charts
 * - Form validation
 * - User interaction design
 * 
 */
public class BudgetTrackerGUI extends Application {
    
    // Database Manager
    private DatabaseManager dbManager;
    
    // Data storage (Observable lists for UI binding)
    private ObservableList<Transaction> transactions = FXCollections.observableArrayList();
    private ObservableList<Budget> budgets = FXCollections.observableArrayList();
    private ObservableList<SavingsGoal> savingsGoals = FXCollections.observableArrayList();
    
    // UI Components
    private TabPane tabPane;
    private TableView<Transaction> transactionTable;
    private TableView<Budget> budgetTable;
    private TableView<SavingsGoal> goalsTable;
    private PieChart expensePieChart;
    private BarChart<String, Number> budgetBarChart;
    private Label totalIncomeLabel;
    private Label totalExpenseLabel;
    private Label netBalanceLabel;
    private Label healthScoreLabel;
    
    // User Profile
    private String userName = "User";
    private int userId = 1; // Default user ID
    private double monthlyIncome = 0.0;

    // Allow the login flow to set the active user's display name
    public void setUserName(String userName) {
        if (userName != null && !userName.trim().isEmpty()) {
            this.userName = userName;
        }
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Personal Budget & Expense Tracker");
        
        // Initialize database connection
        dbManager = new DatabaseManager();
        if (dbManager.connect()) {
            dbManager.initializeDatabase();
            loadDataFromDatabase();
        } else {
            showAlert("Database Error", "Failed to connect to database. Using in-memory storage.");
        }
        
        // Create main container
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        
        // Create header (will include logged-in user's name if set)
        VBox header = createHeader();
        root.setTop(header);
        
        // Create tab pane
        tabPane = new TabPane();
        tabPane.getTabs().addAll(
            createDashboardTab(),
            createTransactionsTab(),
            createBudgetsTab(),
            createGoalsTab(),
            createReportsTab()
        );
        root.setCenter(tabPane);
        
        // Create scene
        Scene scene = new Scene(root, 1200, 700);
        scene.getStylesheets().add(getStylesheet());
        
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // Set close handler to disconnect database
        primaryStage.setOnCloseRequest(e -> {
            if (dbManager != null) {
                dbManager.disconnect();
            }
        });
        
        // Update dashboard with loaded data
        updateDashboard();
    }
    
    /**
     * Load all data from database
     */
    private void loadDataFromDatabase() {
        transactions.clear();
        budgets.clear();
        savingsGoals.clear();
        
        transactions.addAll(dbManager.getAllTransactions(userId));
        budgets.addAll(dbManager.getAllBudgets(userId));
        savingsGoals.addAll(dbManager.getAllSavingsGoals(userId));
        
        System.out.println("Loaded " + transactions.size() + " transactions from database");
        System.out.println("Loaded " + budgets.size() + " budgets from database");
        System.out.println("Loaded " + savingsGoals.size() + " savings goals from database");
    }
    
    /**
     * Create the application header with title and summary info
     */
    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(10));
        header.setStyle("-fx-background-color: #2C3E50; -fx-background-radius: 5;");
        
        // Title (include user name when available)
        Label titleLabel = new Label("💰 Personal Budget & Expense Tracker (MySQL) - Welcome, " + userName);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.WHITE);
        
        // Summary bar
        HBox summaryBar = new HBox(30);
        summaryBar.setAlignment(Pos.CENTER);
        summaryBar.setPadding(new Insets(10, 0, 0, 0));
        
        totalIncomeLabel = createSummaryLabel("Income: NPR 0.00", "#2ECC71");
        totalExpenseLabel = createSummaryLabel("Expenses: NPR 0.00", "#E74C3C");
        netBalanceLabel = createSummaryLabel("Balance: NPR 0.00", "#3498DB");
        healthScoreLabel = createSummaryLabel("Health: 0/100", "#F39C12");
        
        summaryBar.getChildren().addAll(totalIncomeLabel, totalExpenseLabel, 
                                        netBalanceLabel, healthScoreLabel);
        
        header.getChildren().addAll(titleLabel, summaryBar);
        return header;
    }
    
    private Label createSummaryLabel(String text, String color) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        label.setTextFill(Color.web(color));
        return label;
    }
    
    /**
     * Create Dashboard Tab with overview and charts
     */
    private Tab createDashboardTab() {
        Tab tab = new Tab("📊 Dashboard");
        tab.setClosable(false);
        
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(15);
        grid.setVgap(15);
        
        // Expense Distribution Pie Chart
        VBox pieChartBox = new VBox(10);
        Label pieChartTitle = new Label("Expense Distribution by Category");
        pieChartTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        expensePieChart = new PieChart();
        expensePieChart.setTitle("Expenses by Category");
        expensePieChart.setPrefSize(400, 300);
        
        pieChartBox.getChildren().addAll(pieChartTitle, expensePieChart);
        grid.add(pieChartBox, 0, 0);
        
        // Budget Status Bar Chart
        VBox barChartBox = new VBox(10);
        Label barChartTitle = new Label("Budget Status");
        barChartTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        budgetBarChart = new BarChart<>(xAxis, yAxis);
        budgetBarChart.setTitle("Budget vs Actual Spending");
        budgetBarChart.setPrefSize(400, 300);
        
        barChartBox.getChildren().addAll(barChartTitle, budgetBarChart);
        grid.add(barChartBox, 1, 0);
        
        // Quick Stats
        VBox statsBox = createQuickStatsBox();
        grid.add(statsBox, 0, 1, 2, 1);
        
        ScrollPane scrollPane = new ScrollPane(grid);
        scrollPane.setFitToWidth(true);
        tab.setContent(scrollPane);
        
        return tab;
    }
    
    private VBox createQuickStatsBox() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(15));
        box.setStyle("-fx-background-color: #ECF0F1; -fx-background-radius: 5;");
        
        Label title = new Label("Quick Statistics");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(30);
        statsGrid.setVgap(10);
        
        statsGrid.add(new Label("Total Transactions:"), 0, 0);
        statsGrid.add(new Label("0"), 1, 0);
        
        statsGrid.add(new Label("Active Budgets:"), 0, 1);
        statsGrid.add(new Label("0"), 1, 1);
        
        statsGrid.add(new Label("Savings Goals:"), 0, 2);
        statsGrid.add(new Label("0"), 1, 2);
        
        statsGrid.add(new Label("Avg. Daily Spending:"), 0, 3);
        statsGrid.add(new Label("NPR 0.00"), 1, 3);
        
        box.getChildren().addAll(title, statsGrid);
        return box;
    }
    
    /**
     * Create Transactions Tab for income and expense management
     */
    private Tab createTransactionsTab() {
        Tab tab = new Tab("💳 Transactions");
        tab.setClosable(false);
        
        BorderPane content = new BorderPane();
        content.setPadding(new Insets(15));
        
        // Transaction table
        transactionTable = createTransactionTable();
        
        // Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(10, 0, 10, 0));
        
        Button addIncomeBtn = new Button("➕ Add Income");
        addIncomeBtn.setStyle("-fx-background-color: #2ECC71; -fx-text-fill: white;");
        addIncomeBtn.setOnAction(e -> showAddIncomeDialog());
        
        Button addExpenseBtn = new Button("➖ Add Expense");
        addExpenseBtn.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white;");
        addExpenseBtn.setOnAction(e -> showAddExpenseDialog());
        
        Button deleteBtn = new Button("🗑️ Delete");
        deleteBtn.setOnAction(e -> deleteSelectedTransaction());
        
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setOnAction(e -> {
            loadDataFromDatabase();
            updateDashboard();
        });
        
        buttonBox.getChildren().addAll(addIncomeBtn, addExpenseBtn, deleteBtn, refreshBtn);
        
        content.setTop(buttonBox);
        content.setCenter(transactionTable);
        
        tab.setContent(content);
        return tab;
    }
    
    private TableView<Transaction> createTransactionTable() {
        TableView<Transaction> table = new TableView<>();
        table.setItems(transactions);
        
        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getDate()));
        dateCol.setPrefWidth(100);
        
        TableColumn<Transaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getType()));
        typeCol.setPrefWidth(80);
        
        TableColumn<Transaction, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getCategory()));
        categoryCol.setPrefWidth(120);
        
        TableColumn<Transaction, String> descriptionCol = new TableColumn<>("Description");
        descriptionCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getDescription()));
        descriptionCol.setPrefWidth(250);
        
        TableColumn<Transaction, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(
                String.format("NPR %.2f", data.getValue().getAmount())));
        amountCol.setPrefWidth(120);
        
        table.getColumns().addAll(dateCol, typeCol, categoryCol, descriptionCol, amountCol);
        
        return table;
    }
    
    /**
     * Create Budgets Tab for budget management
     */
    private Tab createBudgetsTab() {
        Tab tab = new Tab("📈 Budgets");
        tab.setClosable(false);
        
        BorderPane content = new BorderPane();
        content.setPadding(new Insets(15));
        
        // Budget table
        budgetTable = createBudgetTable();
        
        // Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(10, 0, 10, 0));
        
        Button addBudgetBtn = new Button("➕ Create Budget");
        addBudgetBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white;");
        addBudgetBtn.setOnAction(e -> showAddBudgetDialog());
        
        Button editBudgetBtn = new Button("✏️ Edit");
        editBudgetBtn.setOnAction(e -> editSelectedBudget());
        
        Button deleteBudgetBtn = new Button("🗑️ Delete");
        deleteBudgetBtn.setOnAction(e -> deleteSelectedBudget());
        
        Button recalculateBtn = new Button("🔄 Recalculate");
        recalculateBtn.setOnAction(e -> {
            dbManager.recalculateBudgets(userId);
            loadDataFromDatabase();
            updateDashboard();
            showAlert("Success", "Budgets recalculated from transactions!");
        });
        
        buttonBox.getChildren().addAll(addBudgetBtn, editBudgetBtn, deleteBudgetBtn, recalculateBtn);
        
        content.setTop(buttonBox);
        content.setCenter(budgetTable);
        
        tab.setContent(content);
        return tab;
    }
    
    private TableView<Budget> createBudgetTable() {
        TableView<Budget> table = new TableView<>();
        table.setItems(budgets);
        
        TableColumn<Budget, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getCategory()));
        categoryCol.setPrefWidth(150);
        
        TableColumn<Budget, String> limitCol = new TableColumn<>("Budget Limit");
        limitCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(
                String.format("NPR %.2f", data.getValue().getLimit())));
        limitCol.setPrefWidth(120);
        
        TableColumn<Budget, String> spentCol = new TableColumn<>("Spent");
        spentCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(
                String.format("NPR %.2f", data.getValue().getSpent())));
        spentCol.setPrefWidth(120);
        
        TableColumn<Budget, String> remainingCol = new TableColumn<>("Remaining");
        remainingCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(
                String.format("NPR %.2f", data.getValue().getRemaining())));
        remainingCol.setPrefWidth(120);
        
        TableColumn<Budget, String> percentCol = new TableColumn<>("% Used");
        percentCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(
                String.format("%.1f%%", data.getValue().getPercentageUsed())));
        percentCol.setPrefWidth(100);
        
        TableColumn<Budget, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus()));
        statusCol.setPrefWidth(100);
        
        table.getColumns().addAll(categoryCol, limitCol, spentCol, remainingCol, 
                                   percentCol, statusCol);
        
        return table;
    }
    
    /**
     * Create Savings Goals Tab
     */
    private Tab createGoalsTab() {
        Tab tab = new Tab("🎯 Savings Goals");
        tab.setClosable(false);
        
        BorderPane content = new BorderPane();
        content.setPadding(new Insets(15));
        
        // Goals table
        goalsTable = createGoalsTable();
        
        // Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(10, 0, 10, 0));
        
        Button addGoalBtn = new Button("➕ Create Goal");
        addGoalBtn.setStyle("-fx-background-color: #F39C12; -fx-text-fill: white;");
        addGoalBtn.setOnAction(e -> showAddGoalDialog());
        
        Button addSavingsBtn = new Button("💰 Add Savings");
        addSavingsBtn.setStyle("-fx-background-color: #2ECC71; -fx-text-fill: white;");
        addSavingsBtn.setOnAction(e -> addToSavingsGoal());
        
        Button deleteGoalBtn = new Button("🗑️ Delete");
        deleteGoalBtn.setOnAction(e -> deleteSelectedGoal());
        
        buttonBox.getChildren().addAll(addGoalBtn, addSavingsBtn, deleteGoalBtn);
        
        content.setTop(buttonBox);
        content.setCenter(goalsTable);
        
        tab.setContent(content);
        return tab;
    }
    
    private TableView<SavingsGoal> createGoalsTable() {
        TableView<SavingsGoal> table = new TableView<>();
        table.setItems(savingsGoals);
        
        TableColumn<SavingsGoal, String> nameCol = new TableColumn<>("Goal Name");
        nameCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        nameCol.setPrefWidth(200);
        
        TableColumn<SavingsGoal, String> targetCol = new TableColumn<>("Target");
        targetCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(
                String.format("NPR %.2f", data.getValue().getTargetAmount())));
        targetCol.setPrefWidth(120);
        
        TableColumn<SavingsGoal, String> currentCol = new TableColumn<>("Current");
        currentCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(
                String.format("NPR %.2f", data.getValue().getCurrentAmount())));
        currentCol.setPrefWidth(120);
        
        TableColumn<SavingsGoal, String> progressCol = new TableColumn<>("Progress");
        progressCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(
                String.format("%.1f%%", data.getValue().getProgress())));
        progressCol.setPrefWidth(100);
        
        TableColumn<SavingsGoal, String> deadlineCol = new TableColumn<>("Deadline");
        deadlineCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getDeadline()));
        deadlineCol.setPrefWidth(120);
        
        TableColumn<SavingsGoal, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus()));
        statusCol.setPrefWidth(100);
        
        table.getColumns().addAll(nameCol, targetCol, currentCol, progressCol, 
                                   deadlineCol, statusCol);
        
        return table;
    }
    
    /**
     * Create Reports Tab with analytics
     */
    private Tab createReportsTab() {
        Tab tab = new Tab("📄 Reports");
        tab.setClosable(false);
        
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        
        Label title = new Label("Financial Reports & Analytics");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        // Monthly Summary Section
        VBox monthlySummary = createMonthlySummarySection();
        
        // Category Breakdown Section
        VBox categoryBreakdown = createCategoryBreakdownSection();
        
        // Generate Report Button
        Button generateBtn = new Button("📊 Generate Detailed Report");
        generateBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-font-size: 14;");
        generateBtn.setOnAction(e -> generateDetailedReport());
        
        content.getChildren().addAll(title, monthlySummary, categoryBreakdown, generateBtn);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        tab.setContent(scrollPane);
        
        return tab;
    }
    
    private VBox createMonthlySummarySection() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(15));
        box.setStyle("-fx-background-color: #ECF0F1; -fx-background-radius: 5;");
        
        Label title = new Label("Monthly Summary");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(10);
        
        grid.add(new Label("Total Income:"), 0, 0);
        grid.add(new Label("NPR 0.00"), 1, 0);
        
        grid.add(new Label("Total Expenses:"), 0, 1);
        grid.add(new Label("NPR 0.00"), 1, 1);
        
        grid.add(new Label("Net Savings:"), 0, 2);
        grid.add(new Label("NPR 0.00"), 1, 2);
        
        grid.add(new Label("Savings Rate:"), 0, 3);
        grid.add(new Label("0%"), 1, 3);
        
        box.getChildren().addAll(title, grid);
        return box;
    }
    
    private VBox createCategoryBreakdownSection() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(15));
        box.setStyle("-fx-background-color: #ECF0F1; -fx-background-radius: 5;");
        
        Label title = new Label("Expense Breakdown by Category");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        TextArea breakdown = new TextArea();
        breakdown.setEditable(false);
        breakdown.setPrefRowCount(8);
        breakdown.setText("No transactions yet...");
        
        box.getChildren().addAll(title, breakdown);
        return box;
    }
    
    // Dialog Methods
    
    private void showAddIncomeDialog() {
        Dialog<Transaction> dialog = new Dialog<>();
        dialog.setTitle("Add Income");
        dialog.setHeaderText("Enter income details");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField amountField = new TextField();
        amountField.setPromptText("Amount");
        
        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll("Salary", "Freelance", "Investment", "Business", "Gift", "Other");
        categoryCombo.setValue("Salary");
        
        TextField descField = new TextField();
        descField.setPromptText("Description");
        
        DatePicker datePicker = new DatePicker(LocalDate.now());
        
        grid.add(new Label("Amount:"), 0, 0);
        grid.add(amountField, 1, 0);
        grid.add(new Label("Category:"), 0, 1);
        grid.add(categoryCombo, 1, 1);
        grid.add(new Label("Description:"), 0, 2);
        grid.add(descField, 1, 2);
        grid.add(new Label("Date:"), 0, 3);
        grid.add(datePicker, 1, 3);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                try {
                    double amount = Double.parseDouble(amountField.getText());
                    return new Transaction(1, "Income", categoryCombo.getValue(), 
                                         descField.getText(), amount, 
                                         datePicker.getValue().toString());
                } catch (NumberFormatException e) {
                    showAlert("Invalid Input", "Please enter a valid amount.");
                    return null;
                }
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(transaction -> {
            if (transaction != null) {
                if (dbManager.addTransaction(transaction)) {
                    transactions.add(transaction);
                    updateDashboard();
                    showAlert("Success", "Income added successfully!");
                } else {
                    showAlert("Error", "Failed to add income to database.");
                }
            }
        });
    }
    
    private void showAddExpenseDialog() {
        Dialog<Transaction> dialog = new Dialog<>();
        dialog.setTitle("Add Expense");
        dialog.setHeaderText("Enter expense details");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField amountField = new TextField();
        amountField.setPromptText("Amount");
        
        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll("Food & Dining", "Transportation", "Utilities", 
                                       "Entertainment", "Shopping", "Healthcare", 
                                       "Education", "Housing", "Other");
        categoryCombo.setValue("Food & Dining");
        
        TextField descField = new TextField();
        descField.setPromptText("Description");
        
        DatePicker datePicker = new DatePicker(LocalDate.now());
        
        grid.add(new Label("Amount:"), 0, 0);
        grid.add(amountField, 1, 0);
        grid.add(new Label("Category:"), 0, 1);
        grid.add(categoryCombo, 1, 1);
        grid.add(new Label("Description:"), 0, 2);
        grid.add(descField, 1, 2);
        grid.add(new Label("Date:"), 0, 3);
        grid.add(datePicker, 1, 3);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                try {
                    double amount = Double.parseDouble(amountField.getText());
                    Transaction trans = new Transaction(1, "Expense", categoryCombo.getValue(), 
                                                       descField.getText(), amount, 
                                                       datePicker.getValue().toString());
                    
                    // Update budget in list if exists
                    for (Budget budget : budgets) {
                        if (budget.getCategory().equals(categoryCombo.getValue())) {
                            budget.addExpense(amount);
                            break;
                        }
                    }
                    
                    return trans;
                } catch (NumberFormatException e) {
                    showAlert("Invalid Input", "Please enter a valid amount.");
                    return null;
                }
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(transaction -> {
            if (transaction != null) {
                if (dbManager.addTransaction(transaction)) {
                    transactions.add(transaction);
                    loadDataFromDatabase(); // Reload to get updated budget spent values
                    updateDashboard();
                    showAlert("Success", "Expense added successfully!");
                } else {
                    showAlert("Error", "Failed to add expense to database.");
                }
            }
        });
    }
    
    private void showAddBudgetDialog() {
        Dialog<Budget> dialog = new Dialog<>();
        dialog.setTitle("Create Budget");
        dialog.setHeaderText("Set budget limit for a category");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll("Food & Dining", "Transportation", "Utilities", 
                                       "Entertainment", "Shopping", "Healthcare", 
                                       "Education", "Housing", "Other");
        categoryCombo.setValue("Food & Dining");
        
        TextField limitField = new TextField();
        limitField.setPromptText("Budget Limit");
        
        grid.add(new Label("Category:"), 0, 0);
        grid.add(categoryCombo, 1, 0);
        grid.add(new Label("Limit:"), 0, 1);
        grid.add(limitField, 1, 1);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                try {
                    double limit = Double.parseDouble(limitField.getText());
                    
                    // Calculate current spending for this category
                    double spent = transactions.stream()
                        .filter(t -> t.getType().equals("Expense") && 
                                   t.getCategory().equals(categoryCombo.getValue()))
                        .mapToDouble(Transaction::getAmount)
                        .sum();
                    
                    return new Budget(1, categoryCombo.getValue(), limit, spent);
                } catch (NumberFormatException e) {
                    showAlert("Invalid Input", "Please enter a valid amount.");
                    return null;
                }
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(budget -> {
            if (budget != null) {
                if (dbManager.addBudget(budget)) {
                    budgets.add(budget);
                    updateDashboard();
                    showAlert("Success", "Budget created successfully!");
                } else {
                    showAlert("Error", "Failed to create budget in database.");
                }
            }
        });
    }
    
    private void showAddGoalDialog() {
        Dialog<SavingsGoal> dialog = new Dialog<>();
        dialog.setTitle("Create Savings Goal");
        dialog.setHeaderText("Set a savings goal");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField nameField = new TextField();
        nameField.setPromptText("Goal Name");
        
        TextField targetField = new TextField();
        targetField.setPromptText("Target Amount");
        
        TextField currentField = new TextField("0");
        currentField.setPromptText("Current Amount");
        
        DatePicker deadlinePicker = new DatePicker(LocalDate.now().plusMonths(12));
        
        grid.add(new Label("Goal Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Target Amount:"), 0, 1);
        grid.add(targetField, 1, 1);
        grid.add(new Label("Current Amount:"), 0, 2);
        grid.add(currentField, 1, 2);
        grid.add(new Label("Deadline:"), 0, 3);
        grid.add(deadlinePicker, 1, 3);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                try {
                    double target = Double.parseDouble(targetField.getText());
                    double current = Double.parseDouble(currentField.getText());
                    
                    return new SavingsGoal(1, nameField.getText(), target, current, 
                                          deadlinePicker.getValue().toString());
                } catch (NumberFormatException e) {
                    showAlert("Invalid Input", "Please enter valid amounts.");
                    return null;
                }
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(goal -> {
            if (goal != null) {
                if (dbManager.addSavingsGoal(goal)) {
                    savingsGoals.add(goal);
                    updateDashboard();
                    showAlert("Success", "Savings goal created successfully!");
                } else {
                    showAlert("Error", "Failed to create savings goal in database.");
                }
            }
        });
    }
    
    private void addToSavingsGoal() {
        SavingsGoal selected = goalsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a savings goal.");
            return;
        }
        
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add to Savings");
        dialog.setHeaderText("Add money to: " + selected.getName());
        dialog.setContentText("Amount:");
        
        dialog.showAndWait().ifPresent(amountStr -> {
            try {
                double amount = Double.parseDouble(amountStr);
                selected.addSavings(amount);
                
                if (dbManager.updateSavingsGoalAmount(selected.getUserId(), selected.getName(), selected.getCurrentAmount())) {
                    goalsTable.refresh();
                    updateDashboard();
                    showAlert("Success", String.format("Added NPR %.2f to %s", amount, selected.getName()));
                } else {
                    showAlert("Error", "Failed to update savings goal in database.");
                }
            } catch (NumberFormatException e) {
                showAlert("Invalid Input", "Please enter a valid amount.");
            }
        });
    }
    
    // Utility Methods
    
    private void deleteSelectedTransaction() {
        Transaction selected = transactionTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            if (dbManager.deleteTransaction(selected)) {
                transactions.remove(selected);
                loadDataFromDatabase(); // Reload to get updated budget spent values
                updateDashboard();
                showAlert("Success", "Transaction deleted successfully!");
            } else {
                showAlert("Error", "Failed to delete transaction from database.");
            }
        }
    }
    
    private void editSelectedBudget() {
        Budget selected = budgetTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a budget to edit.");
            return;
        }
        
        TextInputDialog dialog = new TextInputDialog(String.valueOf(selected.getLimit()));
        dialog.setTitle("Edit Budget");
        dialog.setHeaderText("Edit budget for: " + selected.getCategory());
        dialog.setContentText("New Limit:");
        
        dialog.showAndWait().ifPresent(newLimit -> {
            try {
                double limit = Double.parseDouble(newLimit);
                selected.setLimit(limit);
                
                if (dbManager.updateBudgetLimit(selected.getUserId(), selected.getCategory(), limit)) {
                    budgetTable.refresh();
                    updateDashboard();
                    showAlert("Success", "Budget updated successfully!");
                } else {
                    showAlert("Error", "Failed to update budget in database.");
                }
            } catch (NumberFormatException e) {
                showAlert("Invalid Input", "Please enter a valid amount.");
            }
        });
    }
    
    private void deleteSelectedBudget() {
        Budget selected = budgetTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            if (dbManager.deleteBudget(selected.getUserId(), selected.getCategory())) {
                budgets.remove(selected);
                updateDashboard();
                showAlert("Success", "Budget deleted successfully!");
            } else {
                showAlert("Error", "Failed to delete budget from database.");
            }
        }
    }
    
    private void deleteSelectedGoal() {
        SavingsGoal selected = goalsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            if (dbManager.deleteSavingsGoal(selected.getUserId(), selected.getName())) {
                savingsGoals.remove(selected);
                updateDashboard();
                showAlert("Success", "Savings goal deleted successfully!");
            } else {
                showAlert("Error", "Failed to delete savings goal from database.");
            }
        }
    }
    
    private void updateDashboard() {
        // Calculate totals
        double totalIncome = transactions.stream()
            .filter(t -> t.getType().equals("Income"))
            .mapToDouble(Transaction::getAmount)
            .sum();
        
        double totalExpense = transactions.stream()
            .filter(t -> t.getType().equals("Expense"))
            .mapToDouble(Transaction::getAmount)
            .sum();
        
        double netBalance = totalIncome - totalExpense;
        
        // Update summary labels
        totalIncomeLabel.setText(String.format("Income: NPR %.2f", totalIncome));
        totalExpenseLabel.setText(String.format("Expenses: NPR %.2f", totalExpense));
        netBalanceLabel.setText(String.format("Balance: NPR %.2f", netBalance));
        
        // Calculate health score
        double savingsRate = totalIncome > 0 ? (netBalance / totalIncome * 100) : 0;
        double budgetCompliance = calculateBudgetCompliance();
        double healthScore = (savingsRate * 0.5 + budgetCompliance * 0.5);
        healthScoreLabel.setText(String.format("Health: %.0f/100", Math.min(100, healthScore)));
        
        // Update pie chart
        updateExpensePieChart();
        
        // Update bar chart
        updateBudgetBarChart();
        
        // Refresh tables
        transactionTable.refresh();
        budgetTable.refresh();
        goalsTable.refresh();
    }
    
    private double calculateBudgetCompliance() {
        if (budgets.isEmpty()) return 100.0;
        
        long withinBudget = budgets.stream()
            .filter(b -> !b.isExceeded())
            .count();
        
        return (double) withinBudget / budgets.size() * 100;
    }
    
    private void updateExpensePieChart() {
        Map<String, Double> categoryTotals = new HashMap<>();
        
        transactions.stream()
            .filter(t -> t.getType().equals("Expense"))
            .forEach(t -> categoryTotals.merge(t.getCategory(), t.getAmount(), Double::sum));
        
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        categoryTotals.forEach((category, total) -> 
            pieData.add(new PieChart.Data(category, total)));
        
        expensePieChart.setData(pieData);
    }
    
    private void updateBudgetBarChart() {
        XYChart.Series<String, Number> budgetSeries = new XYChart.Series<>();
        budgetSeries.setName("Budget Limit");
        
        XYChart.Series<String, Number> spentSeries = new XYChart.Series<>();
        spentSeries.setName("Actual Spent");
        
        for (Budget budget : budgets) {
            budgetSeries.getData().add(new XYChart.Data<>(budget.getCategory(), budget.getLimit()));
            spentSeries.getData().add(new XYChart.Data<>(budget.getCategory(), budget.getSpent()));
        }
        
        budgetBarChart.getData().clear();
        budgetBarChart.getData().addAll(budgetSeries, spentSeries);
    }
    
    private void generateDetailedReport() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Detailed Report");
        alert.setHeaderText("Financial Report - " + LocalDate.now().format(
            DateTimeFormatter.ofPattern("MMMM yyyy")));
        
        StringBuilder report = new StringBuilder();
        report.append("=== INCOME SUMMARY ===\n");
        double totalIncome = transactions.stream()
            .filter(t -> t.getType().equals("Income"))
            .mapToDouble(Transaction::getAmount)
            .sum();
        report.append(String.format("Total Income: NPR %.2f\n\n", totalIncome));
        
        report.append("=== EXPENSE SUMMARY ===\n");
        double totalExpense = transactions.stream()
            .filter(t -> t.getType().equals("Expense"))
            .mapToDouble(Transaction::getAmount)
            .sum();
        report.append(String.format("Total Expenses: NPR %.2f\n\n", totalExpense));
        
        report.append("=== NET BALANCE ===\n");
        report.append(String.format("Balance: NPR %.2f\n\n", totalIncome - totalExpense));
        
        report.append("=== BUDGET STATUS ===\n");
        for (Budget budget : budgets) {
            report.append(String.format("%s: %.1f%% used %s\n", 
                budget.getCategory(), 
                budget.getPercentageUsed(),
                budget.isExceeded() ? "⚠️ EXCEEDED" : "✓"));
        }
        
        report.append("\n=== DATABASE INFO ===\n");
        report.append(String.format("Total Records in DB:\n"));
        report.append(String.format("- Transactions: %d\n", transactions.size()));
        report.append(String.format("- Budgets: %d\n", budgets.size()));
        report.append(String.format("- Savings Goals: %d\n", savingsGoals.size()));
        
        TextArea textArea = new TextArea(report.toString());
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefRowCount(20);
        
        alert.getDialogPane().setContent(textArea);
        alert.showAndWait();
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    private String getStylesheet() {
        return "data:text/css," +
            ".root { -fx-font-family: 'Arial'; }" +
            ".tab-pane { -fx-background-color: white; }" +
            ".table-view { -fx-background-color: white; }" +
            ".button { -fx-padding: 8 15; -fx-cursor: hand; }";
    }
    
    public static void main(String[] args) {
        launch(args);
    }
    
    // Inner Classes for Data Models
    
    public static class Transaction {
        private int userId;
        private String type;
        private String category;
        private String description;
        private double amount;
        private String date;
        
        public Transaction(int userId, String type, String category, String description, 
                          double amount, String date) {
            this.userId = userId;
            this.type = type;
            this.category = category;
            this.description = description;
            this.amount = amount;
            this.date = date;
        }
        
        public int getUserId() { return userId; }
        public String getType() { return type; }
        public String getCategory() { return category; }
        public String getDescription() { return description; }
        public double getAmount() { return amount; }
        public String getDate() { return date; }
    }
    
    public static class Budget {
        private int userId;
        private String category;
        private double limit;
        private double spent;
        
        public Budget(int userId, String category, double limit, double spent) {
            this.userId = userId;
            this.category = category;
            this.limit = limit;
            this.spent = spent;
        }
        
        public int getUserId() { return userId; }
        public String getCategory() { return category; }
        public double getLimit() { return limit; }
        public void setLimit(double limit) { this.limit = limit; }
        public double getSpent() { return spent; }
        public void addExpense(double amount) { this.spent += amount; }
        public double getRemaining() { return limit - spent; }
        public double getPercentageUsed() { return (spent / limit) * 100; }
        public boolean isExceeded() { return spent > limit; }
        public String getStatus() { 
            return isExceeded() ? "⚠️ EXCEEDED" : 
                   getPercentageUsed() > 80 ? "⚠️ WARNING" : "✓ OK"; 
        }
    }
    
    public static class SavingsGoal {
        private int userId;
        private String name;
        private double targetAmount;
        private double currentAmount;
        private String deadline;
        
        public SavingsGoal(int userId, String name, double targetAmount, double currentAmount, 
                          String deadline) {
            this.userId = userId;
            this.name = name;
            this.targetAmount = targetAmount;
            this.currentAmount = currentAmount;
            this.deadline = deadline;
        }
        
        public int getUserId() { return userId; }
        public String getName() { return name; }
        public double getTargetAmount() { return targetAmount; }
        public double getCurrentAmount() { return currentAmount; }
        public void addSavings(double amount) { this.currentAmount += amount; }
        public double getProgress() { return (currentAmount / targetAmount) * 100; }
        public String getDeadline() { return deadline; }
        public boolean isAchieved() { return currentAmount >= targetAmount; }
        public String getStatus() { 
            return isAchieved() ? "✓ ACHIEVED" : "In Progress"; 
        }
    }
}
