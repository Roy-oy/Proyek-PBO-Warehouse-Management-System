/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplikasi_manajemen_inventaris_gudang.model;

/**
 *
 * @author HP
 */
import java.time.LocalDateTime;

public class StockTransaction {
    private int id;
    private int itemId;
    private int quantityChange;
    private String type; // "IN" or "OUT"
    private String description;
    private LocalDateTime createdAt;

    // Constructor
    public StockTransaction(int id, int itemId, int quantityChange, String type, String description, LocalDateTime createdAt) {
        this.id = id;
        this.itemId = itemId;
        this.quantityChange = quantityChange;
        this.type = type;
        this.description = description;
        this.createdAt = createdAt;
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getItemId() {
        return itemId;
    }

    public int getQuantityChange() {
        return quantityChange;
    }

    public String getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Setters (if needed)
    public void setId(int id) {
        this.id = id;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public void setQuantityChange(int quantityChange) {
        this.quantityChange = quantityChange;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "StockTransaction{" +
                "id=" + id +
                ", itemId=" + itemId +
                ", quantityChange=" + quantityChange +
                ", type='" + type + '\'' +
                ", description='" + description + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
