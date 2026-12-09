package sn.niit.remotedatademo.data.repository;

import java.util.List;
import sn.niit.remotedatademo.model.Product;

/**
 * Contrat (interface) du Repository Produits.
 *
 * <p>Respecte le principe d'inversion de dépendance (DIP) : la couche présentation
 * ({@code ProductViewModel}) dépend de cette abstraction plutôt que d'une implémentation concrète,
 * ce qui facilite les tests unitaires avec un faux repository.</p>
 */
public interface ProductRepository {

    /**
     * Charge la liste des produits selon la stratégie Offline-First (Remote puis fallback Local).
     *
     * @param callback contrat de retour appelé avec les produits et leur source, ou un message d'erreur.
     */
    void loadProducts(RepositoryCallback<List<Product>> callback);

    /**
     * Supprime toutes les données stockées dans le cache local Room.
     *
     * @param onCleared action exécutée une fois le cache vidé (peut être {@code null}).
     */
    void clearCache(Runnable onCleared);
}
