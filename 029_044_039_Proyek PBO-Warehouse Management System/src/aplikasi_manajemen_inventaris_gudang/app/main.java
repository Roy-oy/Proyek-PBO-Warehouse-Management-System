/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this templateR
 */
package aplikasi_manajemen_inventaris_gudang.app;

/**
 *
 * @author HP
 */
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Memuat file FXML untuk layar login
            Parent root = FXMLLoader.load(getClass().getResource("/aplikasi_manajemen_inventaris_gudang/view/login.fxml"));
            
            // Set judul aplikasi
            primaryStage.setTitle("Warehouse Management System");
            
            // Set scene dan tampilkan aplikasi
            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.setResizable(false); // Jika aplikasi tidak mendukung resize
            primaryStage.show();
        } catch (IOException e) {
            System.err.println("Error loading FXML file: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // Meluncurkan aplikasi JavaFX
        launch(args);
    }
}
