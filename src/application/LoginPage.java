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

public class LoginPage extends Application {
    
    private UserDAO userDAO = new UserDAO();
    private Stage primaryStage;
    
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Budget Tracker - Login");
        
        // Main container
        VBox mainContainer = new VBox(20);
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setPadding(new Insets(40));
        mainContainer.setStyle("-fx-background-color: linear-gradient(to bottom, #667eea 0%, #764ba2 100%);");
        
        // Login form container
        VBox loginBox = new VBox(15);
        loginBox.setAlignment(Pos.CENTER);
        loginBox.setPadding(new Insets(40));
        loginBox.setMaxWidth(400);
        loginBox.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 5);"
        );
        
        // Title
        Label titleLabel = new Label("Budget Tracker");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#667eea"));
        
        Label subtitleLabel = new Label("Sign in to your account");
        subtitleLabel.setFont(Font.font("Arial", 14));
        subtitleLabel.setTextFill(Color.GRAY);
        
        // Username field
        Label usernameLabel = new Label("Username or Email");
        usernameLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 12));
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username or email");
        usernameField.setPrefHeight(40);
        usernameField.setStyle(
            "-fx-background-radius: 5;" +
            "-fx-border-color: #ddd;" +
            "-fx-border-radius: 5;" +
            "-fx-padding: 10;" +
            "-fx-font-size: 14;"
        );
        
        // Password field
        Label passwordLabel = new Label("Password");
        passwordLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 12));
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(40);
        passwordField.setStyle(
            "-fx-background-radius: 5;" +
            "-fx-border-color: #ddd;" +
            "-fx-border-radius: 5;" +
            "-fx-padding: 10;" +
            "-fx-font-size: 14;"
        );
        
        // Remember me checkbox
        CheckBox rememberMeCheckbox = new CheckBox("Remember me");
        rememberMeCheckbox.setFont(Font.font("Arial", 12));
        
        // Login button
        Button loginButton = new Button("Sign In");
        loginButton.setPrefWidth(320);
        loginButton.setPrefHeight(45);
        loginButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #667eea, #764ba2);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 5;" +
            "-fx-cursor: hand;"
        );
        
        // Hover effect for login button
        loginButton.setOnMouseEntered(e -> loginButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #5568d3, #6941a0);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 5;" +
            "-fx-cursor: hand;"
        ));
        loginButton.setOnMouseExited(e -> loginButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #667eea, #764ba2);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 5;" +
            "-fx-cursor: hand;"
        ));
        
        // Error label
        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);
        errorLabel.setFont(Font.font("Arial", 12));
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(320);
        errorLabel.setVisible(false);
        
        // Login button action
        loginButton.setOnAction(e -> handleLogin(usernameField.getText(), passwordField.getText(), errorLabel));
        
        // Allow Enter key to login
        passwordField.setOnAction(e -> handleLogin(usernameField.getText(), passwordField.getText(), errorLabel));
        
        // Register link
        HBox registerBox = new HBox(5);
        registerBox.setAlignment(Pos.CENTER);
        Label registerLabel = new Label("Don't have an account?");
        registerLabel.setFont(Font.font("Arial", 12));
        
        Hyperlink registerLink = new Hyperlink("Sign Up");
        registerLink.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        registerLink.setTextFill(Color.web("#667eea"));
        registerLink.setOnAction(e -> openRegisterPage());
        
        registerBox.getChildren().addAll(registerLabel, registerLink);
        
        // Add all elements to login box
        loginBox.getChildren().addAll(
            titleLabel,
            subtitleLabel,
            new VBox(5, usernameLabel, usernameField),
            new VBox(5, passwordLabel, passwordField),
            rememberMeCheckbox,
            errorLabel,
            loginButton,
            registerBox
        );
        
        mainContainer.getChildren().add(loginBox);
        
        Scene scene = new Scene(mainContainer, 600, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // Test database connection on startup
        if (!DBConnection.testConnection()) {
            showAlert(Alert.AlertType.ERROR, "Database Error", 
                     "Could not connect to database. Please check your connection settings.");
        }
    }
    
    private void handleLogin(String username, String password, Label errorLabel) {
        errorLabel.setVisible(false);
        
        // Validation
        if (username.trim().isEmpty() || password.trim().isEmpty()) {
            errorLabel.setText("Please fill in all fields");
            errorLabel.setVisible(true);
            return;
        }
        
        // Authenticate user
        User user = userDAO.authenticateUser(username, password);
        
        if (user != null) {
            showAlert(Alert.AlertType.INFORMATION, "Login Successful", 
                     "Welcome back, " + user.getFullName() + "!");
            // Open the main application (dashboard)
            try {
                BudgetTrackerGUI mainApp = new BudgetTrackerGUI();
                // pass the user's display name to the main app
                mainApp.setUserName(user.getFullName());
                mainApp.setUserId(user.getUserId());
                Stage mainStage = new Stage();
                mainApp.start(mainStage);
                primaryStage.close();
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to open dashboard.");
            }
        } else {
            errorLabel.setText("Invalid username or password");
            errorLabel.setVisible(true);
        }
    }
    
    private void openRegisterPage() {
        RegisterPage registerPage = new RegisterPage();
        Stage registerStage = new Stage();
        try {
            registerPage.start(registerStage);
            primaryStage.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}