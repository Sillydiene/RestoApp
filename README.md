# RestoApp 🍽️

RestoApp est une application Android que j'ai développée dans le cadre de mon projet. L'idée est simple : aider les utilisateurs à trouver des restaurants autour d'une ville ou d'une adresse, consulter quelques informations utiles et garder leurs restaurants préférés dans une liste.

J'ai réalisé ce projet avec **Kotlin** et **Jetpack Compose** pour travailler l'interface Android, **Supabase** pour la gestion des comptes et des favoris, ainsi que **Google Places API** pour récupérer les informations sur les restaurants.

## 📱 Aperçu de l'application

### Création de compte et connexion

L'utilisateur peut créer un compte avec son nom, son adresse e-mail et un mot de passe, puis se connecter à son espace personnel.

<p align="center">
  <img src="docs/screenshots/Restoappimg1.png" width="250" alt="Écran de création de compte" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/RestoAppimg2.png" width="250" alt="Écran de connexion" />
</p>

### Accueil et profil

Après la connexion, l'utilisateur arrive sur la page d'accueil. Il peut accéder à son profil, consulter ses favoris, rechercher des restaurants ou se déconnecter. La page de profil permet de consulter et de modifier ses informations personnelles.

<p align="center">
  <img src="docs/screenshots/RestoAppimg3.png" width="250" alt="Page d'accueil" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/RestoAppimg4.png" width="250" alt="Page de profil" />
</p>

### Recherche de restaurants

La recherche se fait à partir d'une ville ou d'une adresse. L'application utilise Google Places pour afficher les restaurants trouvés avec leur nom, leur adresse, leur note et le nombre d'avis. L'utilisateur peut aussi ajouter un restaurant à ses favoris.

<p align="center">
  <img src="docs/screenshots/RestoAppimg6.png" width="250" alt="Recherche de restaurants" />
</p>

### Favoris et détails

Les restaurants enregistrés sont accessibles dans la section **Mes favoris**. L'utilisateur peut ouvrir la fiche d'un restaurant pour consulter ses informations et le retirer de sa liste s'il le souhaite.

<p align="center">
  <img src="docs/screenshots/RestoAppimg7.png" width="250" alt="Liste des favoris" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/RestoAppimg8.png" width="250" alt="Détails d'un restaurant" />
</p>

## ✨ Fonctionnalités principales

- Création de compte et connexion.
- Déconnexion de l'utilisateur.
- Consultation et modification du profil.
- Recherche de restaurants à partir d'une ville ou d'une adresse.
- Affichage du nom, de l'adresse, de la note et du nombre d'avis.
- Ajout et suppression de restaurants dans les favoris.
- Consultation des détails d'un restaurant.
- Sauvegarde des favoris dans Supabase pour les retrouver après une nouvelle connexion.

## 🛠️ Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Kotlin | Langage de développement |
| Jetpack Compose | Création des interfaces Android |
| Android Studio | Environnement de développement |
| Supabase | Authentification, profil utilisateur et stockage des favoris |
| Google Places API (New) | Recherche et informations sur les restaurants |
| Gradle | Gestion de la compilation et des dépendances |
| Git / GitHub | Gestion des versions et hébergement du projet |

## ⚙️ Installation du projet

### 1. Récupérer le projet

```bash
git clone https://github.com/Sillydiene/RestoApp.git
```

Ouvrir ensuite le dossier `RestoApp` dans Android Studio et laisser Gradle synchroniser le projet.

### 2. Configurer Google Places

Pour utiliser la recherche de restaurants, il faut disposer d'une clé API Google Cloud et activer **Places API (New)** dans le projet Google Cloud.

La clé est utilisée par le projet avec `BuildConfig.MAPS_API_KEY`. Ajoutez-la dans le fichier local `local.properties` à la racine du projet, selon la configuration Gradle du projet.

Exemple de propriété :

```properties
MAPS_API_KEY=VOTRE_CLE_API
```

Il faut également vérifier les restrictions de la clé dans Google Cloud. Pour une application Android, la clé devrait être limitée au nom de package de l'application et à l'empreinte SHA-1 de signature appropriée.

**Important :** ne publiez jamais votre vraie clé API dans GitHub.

### 3. Configurer Supabase

Créez un projet Supabase, puis configurez dans le projet Android les informations de connexion Supabase nécessaires (URL du projet et clé publique/anon ou publishable key), selon les paramètres utilisés dans `SupabaseClient.kt`.

La base de données doit contenir les tables utilisées par l'application, notamment :

- `profiles` : informations du profil utilisateur.
- `favorites` : favoris associés à un utilisateur et à l'identifiant Google Places du restaurant (`place_id`).

Les politiques de sécurité RLS doivent permettre à chaque utilisateur connecté de consulter et de modifier uniquement ses propres données. Le déclencheur de création du profil doit aussi être configuré si vous utilisez celui du projet.

### 4. Lancer l'application

Connectez un téléphone Android ou démarrez un émulateur depuis Android Studio, puis lancez l'application avec **Run**.

## 🗂️ Organisation du projet

Les principales parties du code se trouvent dans le dossier :

```text
app/
└── src/
    └── main/
        ├── java/com/example/restoapp/
        │   ├── MainActivity.kt
        │   ├── PlacesClient.kt
        │   ├── Restaurant.kt
        │   ├── RestaurantRepository.kt
        │   ├── RestaurantSearchScreen.kt
        │   ├── FavoritesScreen.kt
        │   └── FavoritesRepository.kt
        └── AndroidManifest.xml
```

Cette structure présente les principaux fichiers liés à la navigation, à la recherche de restaurants et aux favoris. D'autres fichiers du projet gèrent notamment l'authentification, le profil et les écrans associés.

## 🔐 Sécurité

Les clés et les informations privées de configuration ne doivent pas être envoyées sur GitHub. Le fichier `local.properties` doit rester local et être ignoré par Git. Il faut aussi garder les règles RLS activées dans Supabase afin de protéger les données de chaque compte.

## 🎓 À propos du projet

Ce projet m'a permis de mettre en pratique le développement Android avec Kotlin et Jetpack Compose, la navigation entre plusieurs écrans, l'intégration de services externes et la connexion à une base de données distante.

Il m'a aussi permis de mieux comprendre comment organiser une application qui combine une interface mobile, une API externe et la gestion des données des utilisateurs.

---

**Projet étudiant – RestoApp**
