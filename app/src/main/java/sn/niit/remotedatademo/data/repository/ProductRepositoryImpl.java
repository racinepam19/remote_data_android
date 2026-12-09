package sn.niit.remotedatademo.data.repository;

import java.util.List;
import sn.niit.remotedatademo.data.local.ProductLocalDataSource;
import sn.niit.remotedatademo.data.mapper.ProductMapper;
import sn.niit.remotedatademo.data.remote.ProductDto;
import sn.niit.remotedatademo.data.remote.ProductRemoteDataSource;
import sn.niit.remotedatademo.data.remote.RemoteDataCallback;
import sn.niit.remotedatademo.model.DataSourceType;
import sn.niit.remotedatademo.model.Product;

/**
 * Implémentation du {@link ProductRepository} jouant le rôle de source unique de vérité.
 *
 * <p>Grâce à l'injection des sources de données par constructeur, cette classe ne dépend
 * ni de Retrofit ni du {@code Context} Android.</p>
 *
 * <p><b>Stratégie Offline-First :</b></p>
 * <ol>
 *     <li>Interroge la source distante ({@link ProductRemoteDataSource}) et met à jour le cache local Room en cas de succès.</li>
 *     <li>En cas d'échec réseau ou serveur, bascule automatiquement sur le cache local ({@link ProductLocalDataSource}).</li>
 *     <li>Si le cache local est vide, remonte le message d'erreur à la couche UI.</li>
 * </ol>
 */
public class ProductRepositoryImpl implements ProductRepository {

    private final ProductRemoteDataSource remoteDataSource;
    private final ProductLocalDataSource localDataSource;

    /**
     * Construit le repository en injectant ses deux sources de données.
     *
     * @param remoteDataSource source distante (API REST via Retrofit).
     * @param localDataSource  source locale (cache SQLite via Room).
     */
    public ProductRepositoryImpl(ProductRemoteDataSource remoteDataSource,
                                 ProductLocalDataSource localDataSource) {
        this.remoteDataSource = remoteDataSource;
        this.localDataSource = localDataSource;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void loadProducts(RepositoryCallback<List<Product>> callback) {
        remoteDataSource.fetchProducts(new RemoteDataCallback() {
            @Override
            public void onSuccess(List<ProductDto> dtos) {
                // 1. Persistance automatique dans Room pour les futures consultations hors ligne
                localDataSource.saveProducts(ProductMapper.dtosToEntities(dtos));
                // 2. Conversion en modèles métier et notification de l'UI (source REMOTE)
                callback.onSuccess(ProductMapper.dtosToModels(dtos), DataSourceType.REMOTE);
            }

            @Override
            public void onError(String errorMessage) {
                // Repli automatique sur le cache Room en cas d'échec réseau/HTTP
                fallbackToLocalCache(errorMessage, callback);
            }
        });
    }

    /**
     * Tente de servir les données depuis le cache Room lorsque la requête distante échoue.
     *
     * @param errorMessage message d'erreur initial à remonter si le cache est également vide.
     * @param callback     rappel vers le ViewModel.
     */
    private void fallbackToLocalCache(String errorMessage, RepositoryCallback<List<Product>> callback) {
        localDataSource.getCachedProducts(entities -> {
            if (entities != null && !entities.isEmpty()) {
                callback.onSuccess(ProductMapper.entitiesToModels(entities), DataSourceType.LOCAL_CACHE);
            } else {
                callback.onError(errorMessage);
            }
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clearCache(Runnable onCleared) {
        localDataSource.clearCache(onCleared);
    }
}
