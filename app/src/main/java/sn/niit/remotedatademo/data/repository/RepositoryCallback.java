package sn.niit.remotedatademo.data.repository;

import sn.niit.remotedatademo.model.DataSourceType;

/**
 * Contrat générique de retour asynchrone du Repository vers la couche UI (ViewModel).
 */
public interface RepositoryCallback<T> {
    void onSuccess(T data, DataSourceType source);
    void onError(String message);
}
