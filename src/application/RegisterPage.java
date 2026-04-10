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

public class RegisterPage extends Application {
    
    private UserDAO userDAO = new UserDAO();
    private Stage primaryStage;
    
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Budget Tracker - Register");
        
        // Main container with scrolling capability
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: linear-gradient(to bottom, #667eea 0%, #764ba2 100%);");
        
        VBox mainContainer = new VBox(20);
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setPadding(new Insets(40));
        mainContainer.setStyle("-fx-background-color: transparent;");
        
        // Register form container
        VBox registerBox = new VBox(15);
        registerBox.setAlignment(Pos.CENTER);
        registerBox.setPadding(new Insets(40));
        registerBox.setMaxWidth(400);
        registerBox.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 5);"
        );
        
        // Title
        Label titleLabel = new Label("Create Account");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#667eea"));
        
        Label subtitleLabel = new Label("Join Budget Tracker today");
        subtitleLabel.setFont(Font.font("Arial", 14));
        subtitleLabel.setTextFill(Color.GRAY);
        
        // Full Name field
        Label fullNameLabel = new Label("Full Name");
        fullNameLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 12));
        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Enter your full name");
        fullNameField.setPrefHeight(40);
        fullNameField.setStyle(
            "-fx-background-radius: 5;" +
            "-fx-border-color: #ddd;" +
            "-fx-border-radius: 5;" +
            "-fx-padding: 10;" +
            "-fx-font-size: 14;"
        );
        
        // Username field
        Label usernameLabel = new Label("Username");
        usernameLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 12));
        TextField usernameField = new TextField();
        usernameField.setPromptText("Choose a username");
        usernameField.setPrefHeight(40);
        usernameField.setStyle(
            "-fx-background-radius: 5;" +
            "-fx-border-color: #ddd;" +
            "-fx-border-radius: 5;" +
            "-fx-padding: 10;" +
            "-fx-font-size: 14;"
        );
        
        // Email field
        Label emailLabel = new Label("Email");
        emailLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 12));
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setPrefHeight(40);
        emailField.setStyle(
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
        passwordField.setPromptText("Create a password");
        passwordField.setPrefHeight(40);
        passwordField.setStyle(
            "-fx-background-radius: 5;" +
            "-fx-border-color: #ddd;" +
            "-fx-border-radius: 5;" +
            "-fx-padding: 10;" +
            "-fx-font-size: 14;"
        );
        
        // Confirm Password field
        Label confirmPasswordLabel = new Label("Confirm Password");
        confirmPasswordLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 12));
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm your password");
        confirmPasswordField.setPrefHeight(40);
        confirmPasswordField.setStyle(
            "-fx-background-radius: 5;" +
            "-fx-border-color: #ddd;" +
            "-fx-border-radius: 5;" +
            "-fx-padding: 10;" +
            "-fx-font-size: 14;"
        );
        
        // Terms and conditions checkbox
        CheckBox termsCheckbox = new CheckBox("I agree to the Terms and Conditions");
        termsCheckbox.setFont(Font.font("Arial", 12));
        
        // Register button
        Button registerButton = new Button("Create Account");
        registerButton.setPrefWidth(320);
        registerButton.setPrefHeight(45);
        registerButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #667eea, #764ba2);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 5;" +
            "-fx-cursor: hand;"
        );
        
        // Hover effect
        registerButton.setOnMouseEntered(e -> registerButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #5568d3, #6941a0);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 5;" +
            "-fx-cursor: hand;"
        ));
        registerButton.setOnMouseExited(e -> registerButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #667eea, #764ba2);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 5;" +
            "-fx-cursor: hand;"
        ));
        
        // Error/Success label
        Label messageLabel = new Label();
        messageLabel.setFont(Font.font("Arial", 12));
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(320);
        messageLabel.setVisible(false);
        
        // Register button action
        registerButton.setOnAction(e -> handleRegistration(
            fullNameField.getText(),
            usernameField.getText(),
            emailField.getText(),
            passwordField.getText(),
            confirmPasswordField.getText(),
            termsCheckbox.isSelected(),
            messageLabel
        ));
        
        // Login link
        HBox loginBox = new HBox(5);
        loginBox.setAlignment(Pos.CENTER);
        Label loginLabel = new Label("Already have an account?");
        loginLabel.setFont(Font.font("Arial", 12));
        
        Hyperlink loginLink = new Hyperlink("Sign In");
        loginLink.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        loginLink.setTextFill(Color.web("#667eea"));
        loginLink.setOnAction(e -> openLoginPage());
        
        loginBox.getChildren().addAll(loginLabel, loginLink);
        
        // Add all elements to register box
        registerBox.getChildren().addAll(
            titleLabel,
            subtitleLabel,
            new VBox(5, fullNameLabel, fullNameField),
            new VBox(5, usernameLabel, usernameField),
            new VBox(5, emailLabel, emailField),
            new VBox(5, passwordLabel, passwordField),
            new VBox(5, confirmPasswordLabel, confirmPasswordField),
            termsCheckbox,
            messageLabel,
            registerButton,
            loginBox
        );
        
        mainContainer.getChildren().add(registerBox);
        scrollPane.setContent(mainContainer);
        
        Scene scene = new Scene(scrollPane, 600, 750);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    private void handleRegistration(String fullName, String username, String email, 
                                    String password, String confirmPassword, 
                                    boolean termsAccepted, Label messageLabel) {
        messageLabel.setVisible(false);
        
        // Validation
        if (fullName.trim().isEmpty() || username.trim().isEmpty() || 
            email.trim().isEmpty() || password.trim().isEmpty()) {
            showMessage(messageLabel, "Please fill in all fields", Color.RED);
            return;
        }
        
        if (!isValidEmail(email)) {
            showMessage(messageLabel, "Please enter a valid email address", Color.RED);
            return;
        }
        
        if (username.length() < 3) {
            showMessage(messageLabel, "Username must be at least 3 characters", Color.RED);
            return;
        }
        
        if (password.length() < 6) {
            showMessage(messageLabel, "Password must be at least 6 characters", Color.RED);
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showMessage(messageLabel, "Passwords do not match", Color.RED);
            return;
        }
        
        if (!termsAccepted) {
            showMessage(messageLabel, "Please accept the Terms and Conditions", Color.RED);
            return;
        }
        
        // Check if username exists
        if (userDAO.usernameExists(username)) {
            showMessage(messageLabel, "Username already taken", Color.RED);
            return;
        }
        
        // Check if email exists
        if (userDAO.emailExists(email)) {
            showMessage(messageLabel, "Email already registered", Color.RED);
            return;
        }
        
        // Register user
        User newUser = new User(username, email, password, fullName);
        boolean success = userDAO.registerUser(newUser);
        
        if (success) {
            showAlert(Alert.AlertType.INFORMATION, "Registration Successful", 
                     "Your account has been created successfully! Please login.");
            openLoginPage();
        } else {
            showMessage(messageLabel, "Registration failed. Please try again.", Color.RED);
        }
    }
    
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }
    
    private void showMessage(Label label, String message, Color color) {
        label.setText(message);
        label.setTextFill(color);
        label.setVisible(true);
    }
    
    private void openLoginPage() {
        LoginPage loginPage = new LoginPage();
        Stage loginStage = new Stage();
        try {
            loginPage.start(loginStage);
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
