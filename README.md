# 🌍 TravelRent — Plateforme Premium de Location de Matériel de Voyage

**TravelRent** est une application web moderne et robuste conçue pour simplifier la location d'équipements de voyage, camping, trekking, plage et loisirs. Construite sur un écosystème **Spring Boot**, elle intègre une esthétique de design soignée inspirée du glassmorphisme et une expérience utilisateur fluide.

---

## 📸 Aperçu de l'Application

### 📊 Tableau de Bord Administrateur (Mode Sombre)
![Dashboard Administrateur](screenshots/dashboard_screenshot.png)

### 🛍️ Catalogue de Matériels & Réservation (Mode Clair)
![Catalogue de Matériels](screenshots/catalog_screenshot.png)

### 👤 Espace Client & Gestion des Réservations
![Espace Client](screenshots/profile_screenshot.png)

---

## ✨ Fonctionnalités Majeures

### 🛒 Espace Utilisateur (Client)
- **Catalogue Dynamique** : Galerie de matériels paginée avec tri par prix, nom, note ou popularité.
- **Moteur de Recherche & Filtres** : Recherche par mots-clés et filtrage instantané par catégorie (`CAMPING`, `RANDONNEE`, `PLAGE`, etc.).
- **Réservation de Matériel** : Formulaire interactif avec calcul de prix en temps réel sur le client et vérification de stock en temps réel sur le serveur.
- **Gestion des Réservations** : Espace dédié pour consulter l'historique et filtrer les réservations par statut (En cours, Terminées, En retard, Annulées).
- **Annulation Sécurisée** : Possibilité d'annuler une réservation non encore débutée ou en cours.
- **Gestion de Profil** : Modification des informations personnelles et sélection d'un avatar thématique.
- **Système d'Avis & Commentaires** : Les clients peuvent évaluer et commenter chaque matériel avec mise à jour automatique de la note globale.

### ⚙️ Espace Administration (Admin)
- **KPIs en Temps Réel** : Visualisation instantanée des revenus totaux, nombre de clients, matériels et pénalités actives.
- **Graphiques Interactifs (Chart.js)** : Visualisation dynamique des réservations par statut (doughnut chart) et de la distribution des matériels par catégorie (bar chart).
- **Gestion du Stock & Catalogue** : CRUD complet sur les matériels avec contrôle d'intégrité (impossibilité de supprimer un matériel ayant des réservations actives).
- **Gestion des Retours & Pénalités** : Enregistrement des retours de matériels en un clic. En cas de retard, une pénalité financière est automatiquement calculée et appliquée.
- **Gestion des Utilisateurs** : Visualisation des comptes et suppression sécurisée des comptes inactifs (hors admin).

### 🔒 Validation, Sécurité & Gestion des Erreurs
- **Spring Security** : Authentification et autorisation robustes basées sur les rôles (`ROLE_USER`, `ROLE_ADMIN`).
- **Validation Formulaire en Temps Réel** : Retour visuel immédiat côté client (javascript) couplé à des annotations de validation strictes côté serveur (`@Valid`, `@Email`, `@Min`, etc.).
- **Gestionnaire Global d'Exceptions** : Intercepteur d'erreurs global avec de jolies pages personnalisées pour les erreurs 404 (Ressource introuvable) et 500 (Erreur serveur).

---

## 🛠️ Stack Technique

- **Framework Principal** : Spring Boot 3+ (Java 17)
- **Sécurité** : Spring Security
- **Moteur de Gabarit** : Thymeleaf (HTML5 / CSS3 / JavaScript)
- **Base de Données** : MySQL (ou H2 en mémoire pour les tests)
- **Persistance & ORM** : Spring Data JPA / Hibernate
- **Librairie Graphique** : Chart.js
- **Stylisation** : CSS natif premium (variables de design system, animations fluides)

---

## 🚀 Installation & Configuration Rapide

### 1. Prérequis
- **Java JDK 17** installé.
- **Maven 3+** ou utilisation du wrapper Maven inclus (`./mvnw`).
- **MySQL** configuré et démarré.

### 2. Base de Données
Créez la base de données MySQL vide nommée `travelrent_db` (ou laissez le driver la créer automatiquement si configuré ainsi dans `application.properties`) :
```sql
CREATE DATABASE travelrent_db;
```

### 3. Fichier de Configuration (`src/main/resources/application.properties`)
Ajustez vos identifiants de connexion MySQL si nécessaire :
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/travelrent_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=votre_mot_de_passe
```

### 4. Initialisation Automatique du Projet (Demo Data)
Au premier lancement de l'application, la base de données est automatiquement réinitialisée et pré-remplie avec :
- **18 matériels** détaillés avec photos d'illustration dans toutes les catégories.
- **5 comptes clients** de test.
- **16 réservations** réalistes illustrant divers statuts (en cours, terminées, en retard avec pénalité, annulées).
- **12 avis clients** rédigés.

### 5. Démarrage du Serveur
Lancez l'application en exécutant la commande suivante à la racine du projet :
```bash
# Windows
$env:JAVA_HOME="C:\Program Files\Java\jdk-17"; .\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Accédez ensuite à l'application via : **`http://localhost:8088`**

#### 🔑 Comptes de Test :
* **Compte Administrateur** :
  - Identifiant : `admin`
  - Mot de passe : `admin123`
* **Compte Utilisateur (Client)** :
  - Identifiant : `yassine`
  - Mot de passe : `123456`

---

## 🖥️ Structure du Projet

```text
Travel-Rent/
├── src/
│   ├── main/
│   │   ├── java/com/travelrent/trip/
│   │   │   ├── config/            # Initialisation des données (DataInitializer)
│   │   │   ├── controller/        # Contrôleurs web (AdminController, UserController, AuthController)
│   │   │   ├── entity/            # Entités JPA (User, Materiel, Reservation, Review, Penalite)
│   │   │   ├── enums/             # Enums métiers (StatutReservation, CategorieMateriel, EtatMateriel)
│   │   │   ├── exception/         # Exception handler global
│   │   │   ├── repository/        # Repositories Spring Data JPA
│   │   │   ├── security/          # Configuration Spring Security
│   │   │   └── service/           # Services et logique métier
│   │   └── resources/
│   │       ├── static/            # Fichiers statiques (CSS, JS)
│   │       └── templates/         # Vues Thymeleaf (admin/*, user/*, fragments/*, login.html)
├── screenshots/                   # Visuels pour le README
├── pom.xml                        # Fichier de dépendances Maven
└── README.md                      # Fichier d'accueil et documentation
```

---

## 👥 Licence & Droits
Projet développé dans le cadre d'un projet académique/personnel de location de matériel outdoor.
Libre d'utilisation et d'adaptation.
