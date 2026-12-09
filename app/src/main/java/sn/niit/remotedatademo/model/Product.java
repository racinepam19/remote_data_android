package sn.niit.remotedatademo.model;

/**
 * Modèle métier manipulé par l'interface utilisateur (découplé du DTO réseau et de l'Entity Room).
 */
public class Product {
    private final int id;
    private final String title;
    private final String description;
    private final String category;
    private final double price;

    public Product(int id, String title, String description, String category, double price) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }
}
