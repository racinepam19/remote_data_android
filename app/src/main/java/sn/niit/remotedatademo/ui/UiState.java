package sn.niit.remotedatademo.ui;

import sn.niit.remotedatademo.model.DataSourceType;

/**
 * Conteneur immuable représentant l'état complet de l'interface utilisateur.
 *
 * <p>Permet à {@link MainActivity} de réagir proprement aux 4 états ({@link UiStatus})
 * tout en connaissant la provenance des données ({@link DataSourceType}).</p>
 *
 * @param <T> type de données transporté en cas de succès.
 */
public final class UiState<T> {

    private final UiStatus status;
    private final T data;
    private final DataSourceType source;
    private final String errorMessage;

    private UiState(UiStatus status, T data, DataSourceType source, String errorMessage) {
        this.status = status;
        this.data = data;
        this.source = source;
        this.errorMessage = errorMessage;
    }

    /** Crée un état de chargement ({@link UiStatus#LOADING}). */
    public static <T> UiState<T> loading() {
        return new UiState<>(UiStatus.LOADING, null, null, null);
    }

    /**
     * Crée un état de succès ({@link UiStatus#SUCCESS}).
     *
     * @param data   données prêtes à afficher.
     * @param source provenance des données ({@link DataSourceType#REMOTE} ou {@link DataSourceType#LOCAL_CACHE}).
     */
    public static <T> UiState<T> success(T data, DataSourceType source) {
        return new UiState<>(UiStatus.SUCCESS, data, source, null);
    }

    /** Crée un état vide ({@link UiStatus#EMPTY}). */
    public static <T> UiState<T> empty() {
        return new UiState<>(UiStatus.EMPTY, null, null, null);
    }

    /**
     * Crée un état d'erreur ({@link UiStatus#ERROR}).
     *
     * @param message message explicatif affiché à l'utilisateur.
     */
    public static <T> UiState<T> error(String message) {
        return new UiState<>(UiStatus.ERROR, null, null, message);
    }

    public UiStatus getStatus() {
        return status;
    }

    public T getData() {
        return data;
    }

    public DataSourceType getSource() {
        return source;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
