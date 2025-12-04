/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplikasi_manajemen_inventaris_gudang.controller;

/**
 *
 * @author HP
 */
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.*;
import aplikasi_manajemen_inventaris_gudang.Util.DatabaseUtil;

public class RegisterController {
    @FXML private TextField nameField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Text errorMessage;

    @FXML
    protected void handleRegister() {
        String name = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            errorMessage.setText("All fields are required.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            errorMessage.setText("Passwords do not match.");
            return;
        }

        try {
            if (usernameExists(username)) {
                errorMessage.setText("Username already exists.");
                return;
            }

            if (registerUser(name, username, password)) {
                handleBackToLogin();
            } else {
                errorMessage.setText("Registration failed.");
            }
        } catch (SQLException e) {
            errorMessage.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean usernameExists(String username) throws SQLException {
        String query = "SELECT COUNT(*) FROM users WHERE username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            return false;
        }
    }

    private boolean registerUser(String name, String username, String password) throws SQLException {
        String query = "INSERT INTO users (full_name, username, password) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, name);
            stmt.setString(2, username);
            stmt.setString(3, password); // Gunakan hashing pada password untuk aplikasi nyata.
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    @FXML
    private void handleBackToLogin() {
        try {
            Parent loginPage = FXMLLoader.load(getClass().getResource("/aplikasi_manajemen_inventaris_gudang/view/login.fxml"));
            Scene loginScene = new Scene(loginPage);
            Stage currentStage = (Stage) nameField.getScene().getWindow();
            currentStage.setScene(loginScene);
            currentStage.show();
        } catch (IOException e) {
            errorMessage.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}


