# Catalogue Produits — Remote Data sur Android (Java)

* **Auteurs :** Rasse Sy Pam & Ndeye Fatou Kassé
* **Établissement :** NIIT Sénégal
* **Sujet :** Les données distantes (*Remote Data*) en développement mobile Android (**Java**)

---

## 1. Architecture du projet

Application Android consommant l'API REST publique `https://dummyjson.com/products` avec une architecture **MVVM + Repository (Offline-First : Retrofit + Room)** :

* `app/src/main/AndroidManifest.xml` : déclare la permission `android.permission.INTERNET`.
* `model/` :
  * `Product.java` : modèle métier utilisé par l'UI (découplé du JSON et de SQLite).
  * `DataSourceType.java` : `enum` indiquant la provenance des données (`REMOTE` ou `LOCAL_CACHE`).
* `data/remote/` :
  * `ProductDto.java`, `ProductResponse.java` : modèles JSON (Gson).
  * `ProductApi.java` : interface Retrofit (`@GET("products")`).
  * `RetrofitClient.java` : singleton Retrofit + `GsonConverterFactory`.
  * `RemoteDataCallback.java` : contrat neutre masquant Retrofit au Repository.
  * `ProductRemoteDataSource.java` : exécute les appels Retrofit hors du Main Thread via `enqueue()`.
* `data/local/` :
  * `ProductEntity.java` : table SQLite `products` (`@Entity`).
  * `ProductDao.java` : requêtes SQL vérifiées à la compilation (`@Query`, `@Insert`).
  * `AppDatabase.java` : singleton thread-safe Room (`remote_data_demo.db`).
  * `LocalDataCallback.java` : contrat de retour asynchrone de la source locale.
  * `ProductLocalDataSource.java` : exécute les opérations Room hors du Main Thread via `ExecutorService`.
* `data/mapper/` :
  * `ProductMapper.java` : convertit `ProductDto` ↔ `ProductEntity` ↔ `Product`.
* `data/repository/` :
  * `ProductRepository.java` : interface du repository.
  * `RepositoryCallback.java` : contrat générique de retour vers le `ViewModel`.
  * `ProductRepositoryImpl.java` : source unique de vérité (stratégie **Offline-First**) :
    1. Interroge la source distante (`ProductRemoteDataSource`), sauvegarde automatiquement dans Room et renvoie `DataSourceType.REMOTE`.
    2. En cas d'échec réseau ou serveur, bascule sur Room (`ProductLocalDataSource`) et renvoie `DataSourceType.LOCAL_CACHE` si le cache est non vide.
    3. Si le cache local est vide, remonte l'erreur à l'UI.
* `ui/` :
  * `UiStatus.java` : `enum` des 4 états d'écran (`LOADING`, `SUCCESS`, `EMPTY`, `ERROR`).
  * `UiState.java` : état complet exposé à la vue + provenance (`DataSourceType`).
  * `ProductViewModel.java` : `AndroidViewModel` dépendant de `ProductRepository` et exposant `LiveData<UiState<List<Product>>>`.
  * `ProductAdapter.java` : `RecyclerView.Adapter` affichant les cartes `Product`.
  * `MainActivity.java` : observe le `LiveData`, affiche le bandeau de source (Bleu = Remote / Vert = Local Room) et gère les boutons **Actualiser**, **Vider cache** et **Réessayer**.

---

## 2. Scénario de démonstration

1. **En ligne (Remote Data)** : lancer l'app → bandeau bleu `Source : Remote Data (API REST · En ligne)` + sauvegarde automatique dans Room.
2. **Hors ligne / Mode Avion + Actualiser (Local Data)** : bandeau vert `Source : Local Data (Cache Room · Hors ligne)`.
3. **Mode Avion + Vider cache (État `ERROR`)** : écran `Erreur réseau` + bouton `Réessayer`.
