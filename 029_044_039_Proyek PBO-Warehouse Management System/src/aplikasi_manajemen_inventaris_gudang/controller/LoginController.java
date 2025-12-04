/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplikasi_manajemen_inventaris_gudang.controller;

/**
 *
 * @author HP
 */
import aplikasi_manajemen_inventaris_gudang.Util.DatabaseUtil;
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

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Text errorMessage;

    @FXML
    protected void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        
        if (username.isEmpty() || password.isEmpty()) {
            errorMessage.setText("Please enter username and password");
            return;
        }

        try {
            if (validateLogin(username, password)) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/aplikasi_manajemen_inventaris_gudang/view/dashboard.fxml"));
                Parent dashboard = loader.load();
                
                DashboardController dashboardController = loader.getController();
                dashboardController.initData(username);
                
                Scene scene = new Scene(dashboard);
                Stage stage = (Stage) usernameField.getScene().getWindow();
                stage.setScene(scene);
                stage.show();
            } else {
                errorMessage.setText("Invalid username or password");
            }
        } catch (SQLException | IOException e) {
            errorMessage.setText("Error: " + e.getMessage());
        }
    }

    private boolean validateLogin(String username, String password) throws SQLException {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, username);
            stmt.setString(2, password); // In real application, use password hashing
            
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        }
    }

    @FXML
    private void navigateToRegister() {
        try {
            // Muat halaman register
            Parent registerPage = FXMLLoader.load(getClass().getResource("/aplikasi_manajemen_inventaris_gudang/view/register.fxml"));
            Scene registerScene = new Scene(registerPage);
            
            Stage currentStage = (Stage) usernameField.getScene().getWindow();
            currentStage.setScene(registerScene);
            currentStage.show();
        } catch (IOException e) {
            errorMessage.setText("Error: " + e.getMessage());
        }
    }
}


