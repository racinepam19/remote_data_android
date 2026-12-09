package sn.niit.remotedatademo.data.remote;

/**
 * DTO représentant un produit renvoyé au format JSON par l'API REST.
 */
public class ProductDto {
    private int id;
    private String title;
    private String description;
    private String category;
    private double price;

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
