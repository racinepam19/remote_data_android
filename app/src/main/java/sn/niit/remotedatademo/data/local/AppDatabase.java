package sn.niit.remotedatademo.data.local;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/**
 * Base de données SQLite locale gérée par Room (Singleton thread-safe).
 *
 * <p>Room génère automatiquement l'implémentation concrète ({@code AppDatabase_Impl})
 * à la compilation et crée le fichier {@code remote_data_demo.db} dans le stockage privé
 * de l'application sur l'appareil Android.</p>
 */
@Database(entities = {ProductEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    /**
     * Instance unique partagée par toute l'application.
     * {@code volatile} garantit la visibilité immédiate entre tous les threads.
     */
    private static volatile AppDatabase INSTANCE;

    /**
     * Fournit le DAO généré par Room pour interroger la table {@code products}.
     *
     * @return l'instance de {@link ProductDao}.
     */
    public abstract ProductDao productDao();

    /**
     * Retourne l'instance unique de {@link AppDatabase} selon le pattern
     * Double-Checked Locking (thread-safe).
     *
     * @param context contexte Android (converti en {@code ApplicationContext} pour éviter toute fuite mémoire).
     * @return l'instance unique de la base locale Room.
     */
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "remote_data_demo.db"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}
