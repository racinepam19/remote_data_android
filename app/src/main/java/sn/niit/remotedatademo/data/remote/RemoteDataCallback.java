package sn.niit.remotedatademo.data.remote;

import java.util.List;

/**
 * Contrat neutre de retour de la source distante (masque Retrofit au reste de l'application).
 */
public interface RemoteDataCallback {
    void onSuccess(List<ProductDto> dtos);
    void onError(String errorMessage);
}
