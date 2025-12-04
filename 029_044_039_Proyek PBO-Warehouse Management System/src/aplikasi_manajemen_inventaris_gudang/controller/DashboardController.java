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
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.layout.GridPane;
import javafx.application.Platform;
import javafx.geometry.Insets;
import aplikasi_manajemen_inventaris_gudang.model.Item;
import aplikasi_manajemen_inventaris_gudang.Util.DatabaseUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardController {
    @FXML
    private TableView<Item> itemTable;
    @FXML
    private TableColumn<Item, Integer> idColumn;
    @FXML
    private TableColumn<Item, String> nameColumn;
    @FXML
    private TableColumn<Item, String> categoryColumn;
    @FXML
    private TableColumn<Item, Integer> stockColumn;
    @FXML
    private TableColumn<Item, String> locationColumn;
    @FXML
    private TextField searchField;

    private ObservableList<Item> items = FXCollections.observableArrayList();
    private String username;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        stockColumn.setCellValueFactory(new PropertyValueFactory<>("stock"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));

        loadItemsFromDatabase();
    }

    private void loadItemsFromDatabase() {
        items.clear();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM items WHERE is_deleted = FALSE");
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                items.add(new Item(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getInt("stock"),
                        rs.getString("location")
                ));
            }
        } catch (SQLException e) {
            showAlert("Error", "Failed to load items from database: " + e.getMessage());
        }
        itemTable.setItems(items);
    }

    public void initData(String username) {
        this.username = username;
        System.out.println("Username logged in: " + username);
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            Parent login = FXMLLoader.load(getClass().getResource("/aplikasi_manajemen_inventaris_gudang/view/login.fxml"));
            Scene scene = new Scene(login);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().toLowerCase();
        items.clear();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT * FROM items WHERE is_deleted = FALSE AND (LOWER(name) LIKE ? OR LOWER(category) LIKE ?)")) {
            stmt.setString(1, "%" + searchText + "%");
            stmt.setString(2, "%" + searchText + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new Item(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("category"),
                            rs.getInt("stock"),
                            rs.getString("location")
                    ));
                }
            }
        } catch (SQLException e) {
            showAlert("Error", "Failed to search items: " + e.getMessage());
        }
        itemTable.setItems(items);
    }

@FXML
private void handleAddItem() {
    // Dialog untuk menambah item baru
    Dialog<Item> dialog = new Dialog<>();
    dialog.setTitle("Add Item");
    dialog.setHeaderText("Enter new item details:");

    // Tombol untuk dialog
    ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
    dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

    // GridPane untuk tata letak vertikal
    GridPane grid = new GridPane();
    grid.setHgap(10);
    grid.setVgap(10);
    grid.setPadding(new Insets(20, 150, 10, 10));

    TextField nameField = new TextField();
    nameField.setPromptText("Name");
    TextField categoryField = new TextField();
    categoryField.setPromptText("Category");
    TextField stockField = new TextField();
    stockField.setPromptText("Stock");
    TextField locationField = new TextField();
    locationField.setPromptText("Location");

    grid.add(new Label("Name:"), 0, 0);
    grid.add(nameField, 1, 0);
    grid.add(new Label("Category:"), 0, 1);
    grid.add(categoryField, 1, 1);
    grid.add(new Label("Stock:"), 0, 2);
    grid.add(stockField, 1, 2);
    grid.add(new Label("Location:"), 0, 3);
    grid.add(locationField, 1, 3);

    dialog.getDialogPane().setContent(grid);

    // Fokus awal ke field pertama
    Platform.runLater(nameField::requestFocus);

    // Konversi input ke objek Item
    dialog.setResultConverter(dialogButton -> {
        if (dialogButton == addButtonType) {
            try {
                return new Item(
                        0, // ID diatur otomatis oleh database
                        nameField.getText(),
                        categoryField.getText(),
                        Integer.parseInt(stockField.getText()),
                        locationField.getText()
                );
            } catch (NumberFormatException e) {
                showAlert("Error", "Stock must be a valid number.");
            }
        }
        return null;
    });

    // Menampilkan dialog dan memproses hasil
    dialog.showAndWait().ifPresent(item -> {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO items (name, category, stock, location, is_deleted) VALUES (?, ?, ?, ?, FALSE)",
                     PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, item.getName());
            stmt.setString(2, item.getCategory());
            stmt.setInt(3, item.getStock());
            stmt.setString(4, item.getLocation());

            stmt.executeUpdate();

            // Logika untuk stok perubahan
            ResultSet generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                int newItemId = generatedKeys.getInt(1);
                logStockChange(newItemId, item.getStock(), "IN", "Added new item");
            }

            loadItemsFromDatabase();
            showAlert("Success", "Item added successfully!");
        } catch (SQLException e) {
            showAlert("Error", "Failed to add item: " + e.getMessage());
        }
    });
}

@FXML
private void handleEditItem() {
    Item selectedItem = itemTable.getSelectionModel().getSelectedItem();
    if (selectedItem == null) {
        showAlert("Error", "Please select an item to edit.");
        return;
    }

    // Dialog untuk mengedit item
    Dialog<Item> dialog = new Dialog<>();
    dialog.setTitle("Edit Item");
    dialog.setHeaderText("Edit item details:");

    // Tombol untuk dialog
    ButtonType editButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
    dialog.getDialogPane().getButtonTypes().addAll(editButtonType, ButtonType.CANCEL);

    // GridPane untuk tata letak vertikal
    GridPane grid = new GridPane();
    grid.setHgap(10);
    grid.setVgap(10);
    grid.setPadding(new Insets(20, 150, 10, 10));

    TextField nameField = new TextField(selectedItem.getName());
    TextField categoryField = new TextField(selectedItem.getCategory());
    TextField stockField = new TextField(String.valueOf(selectedItem.getStock()));
    TextField locationField = new TextField(selectedItem.getLocation());

    grid.add(new Label("Name:"), 0, 0);
    grid.add(nameField, 1, 0);
    grid.add(new Label("Category:"), 0, 1);
    grid.add(categoryField, 1, 1);
    grid.add(new Label("Stock:"), 0, 2);
    grid.add(stockField, 1, 2);
    grid.add(new Label("Location:"), 0, 3);
    grid.add(locationField, 1, 3);

    dialog.getDialogPane().setContent(grid);

    // Fokus awal ke field pertama
    Platform.runLater(nameField::requestFocus);

    // Konversi input ke objek Item
    dialog.setResultConverter(dialogButton -> {
        if (dialogButton == editButtonType) {
            try {
                return new Item(
                        selectedItem.getId(),
                        nameField.getText(),
                        categoryField.getText(),
                        Integer.parseInt(stockField.getText()),
                        locationField.getText()
                );
            } catch (NumberFormatException e) {
                showAlert("Error", "Stock must be a valid number.");
            }
        }
        return null;
    });

    // Menampilkan dialog dan memproses hasil
    dialog.showAndWait().ifPresent(editedItem -> {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "UPDATE items SET name = ?, category = ?, stock = ?, location = ? WHERE id = ? AND is_deleted = FALSE")) {

            stmt.setString(1, editedItem.getName());
            stmt.setString(2, editedItem.getCategory());
            stmt.setInt(3, editedItem.getStock());
            stmt.setString(4, editedItem.getLocation());
            stmt.setInt(5, editedItem.getId());

            stmt.executeUpdate();

            int quantityChange = editedItem.getStock() - selectedItem.getStock();
            if (quantityChange != 0) {
                logStockChange(selectedItem.getId(), Math.abs(quantityChange), quantityChange > 0 ? "IN" : "OUT", "Edited item stock");
            }

            loadItemsFromDatabase();
            showAlert("Success", "Item updated successfully!");
        } catch (SQLException e) {
            showAlert("Error", "Failed to update item: " + e.getMessage());
        }
    });
}

    @FXML
    private void handleDeleteItem() {
        Item selectedItem = itemTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showAlert("Error", "Please select an item to delete.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Item");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to delete this item?");

        if (alert.showAndWait().get() == ButtonType.OK) {
            try (Connection conn = DatabaseUtil.getConnection()) {
                conn.setAutoCommit(false);

                // Log deletion into stock_history
                logStockChange(selectedItem.getId(), selectedItem.getStock(), "OUT", "Item deleted");

                // Mark the item as deleted instead of actually deleting it
                try (PreparedStatement updateItemStmt = conn.prepareStatement(
                        "UPDATE items SET is_deleted = TRUE WHERE id = ?")) {
                    updateItemStmt.setInt(1, selectedItem.getId());
                    updateItemStmt.executeUpdate();
                }

                conn.commit();
                loadItemsFromDatabase();
                showAlert("Success", "Delete Item successfully!");
            } catch (SQLException e) {
                showAlert("Error", "Failed to delete item: " + e.getMessage());
            }
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void logStockChange(int itemId, int quantityChange, String type, String description) {
        String insertQuery = "INSERT INTO stock_history (item_id, quantity_change, type, description) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(insertQuery)) {
            stmt.setInt(1, itemId);
            stmt.setInt(2, quantityChange);
            stmt.setString(3, type);
            stmt.setString(4, description);
            stmt.executeUpdate();
        } catch (SQLException e) {
            showAlert("Error", "Failed to log stock change: " + e.getMessage());
        }
    }
}
