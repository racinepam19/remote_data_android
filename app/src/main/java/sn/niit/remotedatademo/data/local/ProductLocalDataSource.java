package sn.niit.remotedatademo.data.local;

import android.content.Context;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Source de données locale (Local Data Source) basée sur Room (SQLite).
 *
 * <p>Exécute toutes les lectures et écritures disque sur un thread dédié ({@link ExecutorService})
 * afin de ne jamais bloquer le Main Thread Android.</p>
 */
public class ProductLocalDataSource {

    private final ProductDao productDao;

    /** Thread unique dédié au disque : garantit que les opérations s'exécutent dans l'ordre sans conflit. */
    private final ExecutorService diskExecutor = Executors.newSingleThreadExecutor();

    /**
     * Initialise la source locale à partir du Singleton {@link AppDatabase}.
     *
     * @param context contexte Android utilisé pour ouvrir la base Room.
     */
    public ProductLocalDataSource(Context context) {
        this.productDao = AppDatabase.getInstance(context).productDao();
    }

    /**
     * Lit les produits enregistrés dans Room en arrière-plan.
     *
     * @param callback rappel invoqué sur le thread disque avec la liste des entités trouvées.
     */
    public void getCachedProducts(LocalDataCallback callback) {
        diskExecutor.execute(() -> {
            List<ProductEntity> cached = productDao.getAll();
            callback.onLoaded(cached);
        });
    }

    /**
     * Remplace entièrement le contenu du cache local par les nouvelles données reçues du serveur.
     *
     * @param entities liste des entités à persister dans SQLite.
     */
    public void saveProducts(List<ProductEntity> entities) {
        diskExecutor.execute(() -> {
            productDao.deleteAll();
            productDao.insertAll(entities);
        });
    }

    /**
     * Vide la table locale {@code products} puis exécute une action de suite une fois la suppression terminée.
     *
     * @param onCleared action optionnelle exécutée après la suppression du cache (ex. relancer un chargement).
     */
    public void clearCache(Runnable onCleared) {
        diskExecutor.execute(() -> {
            productDao.deleteAll();
            if (onCleared != null) {
                onCleared.run();
            }
        });
    }
}
