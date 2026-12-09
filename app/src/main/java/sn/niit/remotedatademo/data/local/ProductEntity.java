package sn.niit.remotedatademo.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entité Room (SQLite) représentant un produit stocké localement sur l'appareil.
 */
@Entity(tableName = "products")
public class ProductEntity {

    @PrimaryKey
    public int id;
    public String title;
    public String description;
    public String category;
    public double price;

    public ProductEntity(int id, String title, String description, String category, double price) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.price = price;
    }
}
