package sn.niit.remotedatademo.ui;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.List;
import sn.niit.remotedatademo.data.local.ProductLocalDataSource;
import sn.niit.remotedatademo.data.remote.ProductRemoteDataSource;
import sn.niit.remotedatademo.data.repository.ProductRepository;
import sn.niit.remotedatademo.data.repository.ProductRepositoryImpl;
import sn.niit.remotedatademo.data.repository.RepositoryCallback;
import sn.niit.remotedatademo.model.DataSourceType;
import sn.niit.remotedatademo.model.Product;

/**
 * ViewModel (architecture MVVM) pilotant l'écran du catalogue produits.
 *
 * <p>Expose l'état de l'écran via un {@link LiveData} immuable en lecture seule pour la Vue,
 * dépend uniquement de l'interface {@link ProductRepository} et survit aux rotations d'écran
 * sans relancer inutilement les appels réseau.</p>
 */
public class ProductViewModel extends AndroidViewModel {

    private final ProductRepository repository;
    private final MutableLiveData<UiState<List<Product>>> uiState = new MutableLiveData<>();

    /**
     * Constructeur par défaut utilisé par {@code ViewModelProvider}.
     *
     * @param application instance de l'application Android.
     */
    public ProductViewModel(@NonNull Application application) {
        this(application, new ProductRepositoryImpl(
                new ProductRemoteDataSource(),
                new ProductLocalDataSource(application)
        ));
    }

    /**
     * Constructeur avec injection du {@link ProductRepository} (utile pour les tests unitaires).
     *
     * @param application instance de l'application Android.
     * @param repository  implémentation du contrat {@link ProductRepository}.
     */
    public ProductViewModel(@NonNull Application application, ProductRepository repository) {
        super(application);
        this.repository = repository;
        loadProducts();
    }

    /**
     * Retourne le {@link LiveData} observé par {@link MainActivity}.
     *
     * @return flux réactif des états {@link UiState} de la liste de produits.
     */
    public LiveData<UiState<List<Product>>> getUiState() {
        return uiState;
    }

    /**
     * Passe l'écran en état {@link UiStatus#LOADING} puis demande les produits au Repository.
     *
     * <p>Utilise {@code postValue()} (thread-safe) car le repli sur Room s'exécute
     * sur un thread d'arrière-plan ({@code diskExecutor}).</p>
     */
    public void loadProducts() {
        uiState.postValue(UiState.loading());

        repository.loadProducts(new RepositoryCallback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> products, DataSourceType source) {
                if (products == null || products.isEmpty()) {
                    uiState.postValue(UiState.empty());
                } else {
                    uiState.postValue(UiState.success(products, source));
                }
            }

            @Override
            public void onError(String message) {
                uiState.postValue(UiState.error(message));
            }
        });
    }

    /**
     * Vide le cache Room puis relance automatiquement {@link #loadProducts()}
     * une fois la suppression effective.
     */
    public void clearCacheAndReload() {
        repository.clearCache(this::loadProducts);
    }
}
