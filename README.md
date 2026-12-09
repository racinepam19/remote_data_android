<div align="center">

<img src="docs/images/android-hero.jpg" alt="Android Remote Data Demo" width="260" style="border-radius: 14px;" />

# Catalogue Produits — Remote Data sur Android (Java)

**Mini-projet Android de démonstration · NIIT Sénégal**  
*API REST (Retrofit + Gson) · Cache Local (Room / SQLite) · Architecture MVVM + Repository (Offline-First)*

<p>
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17" />
  <img src="https://img.shields.io/badge/Android-API%2024--34-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android" />
  <img src="https://img.shields.io/badge/Retrofit-2.11.0-00338D?style=for-the-badge&logo=square&logoColor=white" alt="Retrofit" />
  <img src="https://img.shields.io/badge/Gson-JSON-4285F4?style=for-the-badge&logo=json&logoColor=white" alt="Gson" />
  <img src="https://img.shields.io/badge/Room-SQLite%202.6.1-0F766E?style=for-the-badge&logo=sqlite&logoColor=white" alt="Room SQLite" />
  <img src="https://img.shields.io/badge/Jetpack-ViewModel%20%26%20LiveData-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack" />
  <img src="https://img.shields.io/badge/Material%203-UI-757575?style=for-the-badge&logo=materialdesign&logoColor=white" alt="Material 3" />
  <img src="https://img.shields.io/badge/Gradle-8.7-02303A?style=for-the-badge&logo=gradle&logoColor=white" alt="Gradle" />
</p>

</div>

---

## Présentation

Ce **mini-projet** Android a été réalisé dans le cadre de l'exposé **« Les données distantes (Remote Data) en développement mobile Android »** à **NIIT Sénégal**.

Il montre concrètement comment consommer une API REST en **Java**, sauvegarder les données dans un cache local **Room (SQLite)** selon une stratégie **Offline-First**, organiser le code proprement en **MVVM + Repository**, et piloter les **4 états d'interface (UI States)**.

---

## Principe du Remote Data

L'application interroge l'API REST publique `https://dummyjson.com/products` via HTTPS (`GET /products`) et reçoit une réponse JSON convertie automatiquement en objets Java par **Gson**.

<p align="center">
  <img src="docs/images/remote-data-flow.png" alt="Fonctionnement Remote Data : échange requête HTTP et réponse JSON" width="850" />
</p>

---

## Fonctionnalités clés

* **Données distantes (Remote Data)** : appels REST asynchrones avec **Retrofit** (`Call.enqueue()`) et désérialisation automatique avec **Gson**.
* **Données locales (Local Data & Offline-First)** : sauvegarde automatique des produits dans **Room (SQLite)** (`remote_data_demo.db`) avec bascule transparente hors ligne.
* **Architecture MVVM + Repository** :
  * `MainActivity` (Vue) ne contient aucune logique réseau ni SQL.
  * `ProductViewModel` survit aux rotations d'écran et expose `LiveData<UiState<List<Product>>>`.
  * `ProductRepository` (interface) et `ProductRepositoryImpl` arbitrent entre la source distante et la source locale.
* **Asynchronisme hors Main Thread** :
  * Réseau sur un thread d'arrière-plan via `enqueue()` (Retrofit / OkHttp).
  * SQLite sur un thread dédié via `Executors.newSingleThreadExecutor()` (Room).
* **4 états d'interface (UI States)** : `LOADING`, `SUCCESS`, `EMPTY` et `ERROR`, avec un bandeau visuel indiquant la source des données (**Bleu** = API REST en ligne, **Vert** = Cache Room hors ligne).
* **Découplage complet des modèles** : `ProductDto` (JSON) ↔ `ProductEntity` (SQLite) ↔ `Product` (UI) via `ProductMapper`.

---

## Architecture : MVVM et Repository

<p align="center">
  <img src="docs/images/architecture-mvvm-repository.jpg" alt="Architecture MVVM et Repository" width="850" />
</p>

### Organisation des packages (`sn.niit.remotedatademo`)

<p align="center">
  <img src="docs/images/project-structure.png" alt="Arborescence du projet dans Android Studio" width="320" />
</p>

| Package | Fichiers | Rôle |
| :--- | :--- | :--- |
| `model/` | `Product.java`, `DataSourceType.java` | Modèle métier affiché par l'UI et provenance (`REMOTE` / `LOCAL_CACHE`). |
| `data/remote/` | `ProductApi.java`, `RetrofitClient.java`, `ProductDto.java`, `ProductResponse.java`, `RemoteDataCallback.java`, `ProductRemoteDataSource.java` | Client Retrofit (Singleton), endpoint `@GET("products")`, parsing JSON (Gson) et appels asynchrones via `enqueue()`. |
| `data/local/` | `ProductEntity.java`, `ProductDao.java`, `AppDatabase.java`, `LocalDataCallback.java`, `ProductLocalDataSource.java` | Table SQLite `products`, requêtes vérifiées à la compilation, Singleton thread-safe Room et exécution hors Main Thread (`ExecutorService`). |
| `data/mapper/` | `ProductMapper.java` | Conversion entre `ProductDto`, `ProductEntity` et `Product`. |
| `data/repository/` | `ProductRepository.java`, `ProductRepositoryImpl.java`, `RepositoryCallback.java` | Contrat du repository et stratégie Offline-First (Remote → sauvegarde Room → fallback Local). |
| `ui/` | `UiStatus.java`, `UiState.java`, `ProductViewModel.java`, `ProductAdapter.java`, `MainActivity.java` | Gestion réactive des 4 états d'écran, affichage `RecyclerView` et actions utilisateur. |

---

## Stack technique

| Technologie | Version | Rôle dans le projet |
| :--- | :---: | :--- |
| ![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white) **Java** | `17` | Langage principal du projet |
| ![Android](https://img.shields.io/badge/Android_SDK-3DDC84?style=flat-square&logo=android&logoColor=white) **Android SDK** | `24 – 34` | Plateforme cible (`minSdk 24`, `targetSdk 34`) |
| ![Retrofit](https://img.shields.io/badge/Retrofit-00338D?style=flat-square&logo=square&logoColor=white) **Retrofit** | `2.11.0` | Client HTTP REST déclaratif |
| ![Gson](https://img.shields.io/badge/Gson-4285F4?style=flat-square&logo=json&logoColor=white) **Converter Gson** | `2.11.0` | Conversion automatique JSON ↔ Objets Java |
| ![Room](https://img.shields.io/badge/Room_SQLite-0F766E?style=flat-square&logo=sqlite&logoColor=white) **AndroidX Room** | `2.6.1` | Base de données locale SQLite (cache hors ligne) |
| ![Jetpack](https://img.shields.io/badge/Lifecycle-4285F4?style=flat-square&logo=android&logoColor=white) **ViewModel & LiveData** | `2.8.4` | Gestion réactive d'état et survie aux rotations |
| ![Material](https://img.shields.io/badge/Material_3-757575?style=flat-square&logo=materialdesign&logoColor=white) **Material Components** | `1.12.0` | Composants UI modernes et `RecyclerView` |

---

## Installation et lancement

### Prérequis
* **Android Studio** (Hedgehog / Iguana / Ladybug ou plus récent)
* **JDK 17** (inclus avec Android Studio)
* Un émulateur Android (API 24+) ou un smartphone physique avec débogage USB

### Étapes
1. Cloner le dépôt :
   ```bash
   git clone https://github.com/racinepam19/remote_data_android.git
   cd RemoteDataDemoAndroid
   ```
2. Ouvrir le dossier `RemoteDataDemoAndroid` dans **Android Studio**.
3. Laisser **Gradle** synchroniser les dépendances.
4. Cliquer sur **Run** (`Shift + F10`) pour installer et lancer l'application sur l'émulateur.

> **Note :** la permission `<uses-permission android:name="android.permission.INTERNET" />` est déclarée dans `app/src/main/AndroidManifest.xml` (obligatoire pour tout appel réseau sur Android).

---

## Scénario de démonstration

| Étape | Action sur l'application | Comportement attendu |
| :--- | :--- | :--- |
| **1. En ligne (Remote Data)** | Lancer l'application avec Internet actif | Appel Retrofit → liste des produits affichée + bandeau **bleu** `Source : Remote Data (API REST · En ligne)` + sauvegarde automatique dans Room. |
| **2. Hors ligne (Local Data)** | Activer le **Mode Avion** puis cliquer sur **Actualiser** | Échec réseau → repli automatique sur Room → produits toujours affichés + bandeau **vert** `Source : Local Data (Cache Room · Hors ligne)`. |
| **3. Hors ligne sans cache (Error)** | Toujours en **Mode Avion**, cliquer sur **Vider cache** | La table Room est vidée et l'API est inaccessible → écran **Erreur réseau** avec le bouton **Réessayer**. |

> **Astuce Android Studio :** pendant l'exécution, ouvrez **App Inspection → Database Inspector** pour observer en temps réel la table `products` de la base `remote_data_demo.db` se remplir puis se vider.

### Captures d'écran de la démonstration

<div align="center">

| 1. Données chargées (En ligne) | 2. Connexion coupée (Cache Room) | 3. Cache vidé sans connexion (`ERROR`) |
| :---: | :---: | :---: |
| <img src="docs/images/demo-remote-online.png" alt="1. Données chargées depuis l'API REST" width="240" /> | <img src="docs/images/demo-local-offline.png" alt="2. Données locales synchronisées dans Room" width="240" /> | <img src="docs/images/demo-error-offline.png" alt="3. État erreur lorsque le cache est vidé hors ligne" width="240" /> |
| *Chargement depuis l'API REST (bandeau bleu) et synchronisation automatique dans Room* | *Connexion coupée : affichage des données locales déjà synchronisées (bandeau vert)* | *Cache Room vidé sans Internet : affichage de l'écran d'erreur avec bouton Réessayer* |

</div>

---

## Auteurs

* **Rasse Sy Pam**
* **Ndeye Fatou Kassé**

*NIIT Sénégal — Développement Mobile Android (Java)*
