package sn.niit.remotedatademo.data.mapper;

import java.util.ArrayList;
import java.util.List;
import sn.niit.remotedatademo.data.local.ProductEntity;
import sn.niit.remotedatademo.data.remote.ProductDto;
import sn.niit.remotedatademo.model.Product;

/**
 * Classe utilitaire de conversion (Mapper) entre les trois représentations d'un produit :
 * <ul>
 *     <li>{@link ProductDto} : format JSON reçu de l'API distante (couche Remote).</li>
 *     <li>{@link ProductEntity} : ligne SQLite stockée par Room (couche Local).</li>
 *     <li>{@link Product} : modèle métier immuable affiché par l'UI (couche Présentation).</li>
 * </ul>
 */
public final class ProductMapper {

    private ProductMapper() {
    }

    /**
     * Convertit une liste de DTOs réseau en entités Room prêtes à être sauvegardées en base locale.
     *
     * @param dtos liste de DTOs reçus de l'API (peut être {@code null}).
     * @return liste d'entités {@link ProductEntity} (jamais {@code null}).
     */
    public static List<ProductEntity> dtosToEntities(List<ProductDto> dtos) {
        List<ProductEntity> entities = new ArrayList<>();
        if (dtos == null) return entities;
        for (ProductDto dto : dtos) {
            entities.add(new ProductEntity(
                    dto.getId(),
                    dto.getTitle(),
                    dto.getDescription(),
                    dto.getCategory(),
                    dto.getPrice()
            ));
        }
        return entities;
    }

    /**
     * Convertit une liste de DTOs réseau en modèles métier {@link Product} pour l'interface utilisateur.
     *
     * @param dtos liste de DTOs reçus de l'API (peut être {@code null}).
     * @return liste de modèles {@link Product} (jamais {@code null}).
     */
    public static List<Product> dtosToModels(List<ProductDto> dtos) {
        List<Product> models = new ArrayList<>();
        if (dtos == null) return models;
        for (ProductDto dto : dtos) {
            models.add(new Product(
                    dto.getId(),
                    dto.getTitle(),
                    dto.getDescription(),
                    dto.getCategory(),
                    dto.getPrice()
            ));
        }
        return models;
    }

    /**
     * Convertit une liste d'entités Room en modèles métier {@link Product} (utilisé en mode hors ligne).
     *
     * @param entities liste d'entités lues depuis SQLite (peut être {@code null}).
     * @return liste de modèles {@link Product} (jamais {@code null}).
     */
    public static List<Product> entitiesToModels(List<ProductEntity> entities) {
        List<Product> models = new ArrayList<>();
        if (entities == null) return models;
        for (ProductEntity entity : entities) {
            models.add(new Product(
                    entity.id,
                    entity.title,
                    entity.description,
                    entity.category,
                    entity.price
            ));
        }
        return models;
    }
}
