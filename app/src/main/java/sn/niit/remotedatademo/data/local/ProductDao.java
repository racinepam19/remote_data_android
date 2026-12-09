package sn.niit.remotedatademo.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

/**
 * DAO (Data Access Object) Room définissant les opérations SQL sur la table {@code products}.
 *
 * <p>Toutes les requêtes SQL déclarées ici sont vérifiées par Room dès la compilation.</p>
 */
@Dao
public interface ProductDao {

    /**
     * Lit tous les produits présents dans le cache local, triés par identifiant croissant.
     *
     * @return la liste des entités {@link ProductEntity} stockées dans SQLite.
     */
    @Query("SELECT * FROM products ORDER BY id ASC")
    List<ProductEntity> getAll();

    /**
     * Insère une liste de produits en remplaçant toute entrée existante ayant le même {@code id}.
     *
     * @param products liste des produits à sauvegarder localement.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ProductEntity> products);

    /**
     * Supprime l'ensemble des produits du cache local.
     */
    @Query("DELETE FROM products")
    void deleteAll();
}
