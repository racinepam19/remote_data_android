package sn.niit.remotedatademo.data.remote;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Source de données distante (Remote Data Source).
 *
 * <p>Encapsule totalement Retrofit afin que le reste de l'application (notamment le Repository)
 * ne dépende jamais directement de la librairie réseau.</p>
 */
public class ProductRemoteDataSource {

    private final ProductApi api;

    /**
     * Initialise la source distante avec le Singleton {@link RetrofitClient}.
     */
    public ProductRemoteDataSource() {
        this.api = RetrofitClient.getProductApi();
    }

    /**
     * Récupère la liste des produits depuis l'API REST de manière asynchrone.
     *
     * <p>Utilise {@code enqueue()} pour exécuter la requête sur un thread d'arrière-plan
     * géré par OkHttp/Retrofit (évite {@code NetworkOnMainThreadException} sur le Main Thread),
     * puis transmet le résultat au {@link RemoteDataCallback}.</p>
     *
     * @param callback contrat de retour appelé en cas de succès ou d'erreur réseau/HTTP.
     */
    public void fetchProducts(RemoteDataCallback callback) {
        api.getProducts().enqueue(new Callback<ProductResponse>() {
            @Override
            public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {
                // onResponse est aussi appelé pour les codes 4xx/5xx : toujours vérifier isSuccessful()
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body().getProducts());
                } else {
                    callback.onError("Erreur serveur (HTTP " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ProductResponse> call, Throwable t) {
                // Coupure réseau, Mode Avion, timeout ou serveur injoignable
                callback.onError("Pas de connexion Internet et aucun cache local disponible.");
            }
        });
    }
}
