package sn.niit.remotedatademo.data.remote;

import java.util.List;

/**
 * Enveloppe JSON renvoyée par GET https://dummyjson.com/products.
 */
public class ProductResponse {
    private List<ProductDto> products;

    public List<ProductDto> getProducts() {
        return products;
    }
}
