package sn.niit.remotedatademo.data.remote;

import retrofit2.Call;
import retrofit2.http.GET;

/**
 * Contrat Retrofit déclarant les endpoints REST de l'API distante.
 *
 * <p>Retrofit génère automatiquement l'implémentation HTTP de cette interface
 * à l'exécution via {@code retrofit.create(ProductApi.class)}.</p>
 */
public interface ProductApi {

    /**
     * Prépare la requête HTTP {@code GET https://dummyjson.com/products}.
     *
     * @return un objet {@link Call} prêt à être exécuté de manière asynchrone via {@code enqueue()}.
     */
    @GET("products")
    Call<ProductResponse> getProducts();
}
