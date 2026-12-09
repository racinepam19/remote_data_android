package sn.niit.remotedatademo.data.remote;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Singleton de configuration du client réseau Retrofit + Gson.
 *
 * <p>La classe est {@code final} avec un constructeur privé afin d'empêcher
 * toute instanciation ou héritage et garantir une seule instance réseau partagée.</p>
 */
public final class RetrofitClient {

    /** URL racine de l'API REST publique (doit obligatoirement se terminer par '/'). */
    private static final String BASE_URL = "https://dummyjson.com/";

    /** Instance unique (Singleton) de l'API générée par Retrofit. */
    private static ProductApi productApi;

    private RetrofitClient() {
    }

    /**
     * Retourne l'instance unique de {@link ProductApi}, en la créant au premier appel
     * (initialisation paresseuse).
     *
     * @return l'implémentation Retrofit prête à exécuter les requêtes REST.
     */
    public static ProductApi getProductApi() {
        if (productApi == null) {
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    // Branche Gson pour convertir automatiquement le JSON en objets Java (DTO)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            productApi = retrofit.create(ProductApi.class);
        }
        return productApi;
    }
}
