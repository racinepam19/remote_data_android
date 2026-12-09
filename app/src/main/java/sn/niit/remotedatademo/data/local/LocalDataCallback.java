package sn.niit.remotedatademo.data.local;

import java.util.List;

/**
 * Contrat de retour asynchrone de la source locale Room.
 */
public interface LocalDataCallback {
    void onLoaded(List<ProductEntity> entities);
}
