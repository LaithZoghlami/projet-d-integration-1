# MotoTaxi TN — Plateforme de Transport Rapide & Économique (Grand Tunis)

Projet Fullstack de réservation de mototaxis et taxis pour le Grand Tunis avec architecture **Spring Boot 3**, Frontend Web **Angular 17** responsive, et application mobile **Android native (Kotlin & Jetpack Compose)**.

---

## 🏛️ Architecture Technique

```
┌──────────────────────────────────────────────────────────────────────┐
│                              CLIENTS                                 │
│  • Web Desktop / Mobile Responsive (Angular 17 - Port 4200)          │
│  • Application Android Native (Kotlin + Jetpack Compose + osmdroid)  │
└──────────────────┬───────────────────────────────┬───────────────────┘
                   │ HTTP REST (JWT)               │ WebSocket (ws://)
                   ▼                               ▼
┌──────────────────────────────────────────────────────────────────────┐
│               BACKEND UNIQUE : SPRING BOOT 3 (Port 8080)             │
│  • Spring Data JPA & Transactions MySQL                              │
│  • Spring Security 6 & JWT Authentication                            │
│  • Spring WebSocket (Realtime GPS, Dispatch, SOS)                    │
│  • Haversine Dynamic Pricing & Geolocation Engine                    │
└──────────────────────────────────┬───────────────────────────────────┘
                                   │ JDBC (Port 3306)
                                   ▼
┌──────────────────────────────────────────────────────────────────────┐
│                  BASE DE DONNÉES : MYSQL (XAMPP)                     │
│  • Tables : users, drivers, rides, tariffs, payments, ratings        │
└──────────────────────────────────────────────────────────────────────┘
```

---

## 📁 Structure du Projet

```
projet-d-integration/
├── backend-spring/       # Backend Spring Boot 3 (Java 17, Port 8080)
│   ├── src/main/java/    # REST Controllers, WebSocket, Services, Repositories, JPA Entities
│   ├── pom.xml           # Dépendances Maven
│   └── run.bat           # Lancement direct du backend
│
├── frontend/             # Frontend Angular 17 Responsive (Port 4200)
│   ├── src/app/          # Features : Client, Chauffeur, Admin, Auth
│   ├── tailwind.config.js# Design system Tailwind (#F5C518 / #1A1A1A / #F4F5F7)
│   └── package.json      # Scripts & dépendances Angular
│
├── android-app/          # Application Android Native (Kotlin, Jetpack Compose, Material 3)
│   └── app/src/main/java/com/mototaxi/app/
│       ├── data/         # Retrofit REST API, DataStore, Android Keystore AES-256-GCM, Models
│       └── ui/           # Compose Theme, Navigation Compose, Map (osmdroid), Auth/Client/Driver/Admin
│
├── scripts/              # Scripts d'automatisation PowerShell
│   ├── start.ps1         # Démarrage ordonné (MySQL -> Spring Boot -> Angular)
│   └── stop.ps1          # Arrêt propre des processus
│
├── start_all.bat         # 🚀 Double-clic pour démarrer Backend + Angular
└── stop_all.bat          # 🛑 Double-clic pour tout arrêter
```

---

## ✨ Fonctionnalités Principales

- **Espace Client (`CUSTOMER`)** :
  - Carte interactive du Grand Tunis (`Leaflet` sur Web / `osmdroid` OpenStreetMap sur Android) avec sélection de destination et calcul d'itinéraire.
  - Choix du véhicule (`MOTO`, `TAXI`, `EXPRESS`) et estimation dynamique du prix et de la durée.
  - Suivi de course en direct, bouton d'urgence SOS, chat intégré avec le chauffeur, paiement Cash et notation (1–5 ★).
  - Historique des courses filtrable et gestion du profil.
- **Espace Chauffeur (`DRIVER`)** :
  - Bascule de disponibilité (*En service* / *Hors service*).
  - Tableau de bord avec gains du jour, note moyenne et gestion de la course active (*Démarrer* / *Terminer*).
  - Liste des demandes en attente avec acceptation directe, suivi des gains cumulés et historique.
- **Espace Admin (`ADMIN`)** :
  - Supervision centrale (courses actives, chauffeurs en ligne, revenus du jour).
  - Validation ou refus des candidatures chauffeurs, gestion des tarifs par véhicule, suivi des courses et gestion des comptes utilisateurs.

---

## 🚀 Installation & Démarrage

### 1. Base de données & Backend (Spring Boot) + Frontend Web (Angular)

1. Démarrez **MySQL** dans **XAMPP Control Panel** (port `3306`).
2. Double-cliquez sur `start_all.bat` (ou lancez manuellement `backend-spring/run.bat` puis `npm start` dans `frontend/`).
3. Accédez aux services :
   - **Frontend Angular** : `http://localhost:4200`
   - **API Spring Boot** : `http://localhost:8080/api/tariffs`
   - **WebSocket Temps Réel** : `ws://localhost:8080/ws/realtime`

### 2. Application Mobile Android (Android Studio)

1. Assurez-vous que le backend Spring Boot est démarré sur le port `8080`.
2. Ouvrez le dossier `android-app/` dans **Android Studio** et laissez Gradle synchroniser le projet.
3. Lancez l'application sur un **Émulateur Android** ou un **téléphone réel** :
   - **Émulateur Android** : l'URL par défaut `http://10.0.2.2:8080/api/` pointe automatiquement vers le `localhost:8080` de votre PC.
   - **Téléphone réel (USB)** : exécutez `adb reverse tcp:8080 tcp:8080`, puis cliquez sur l'icône **⚙️ (Serveur Backend)** dans l'application pour sélectionner `http://localhost:8080/api/` (ou saisissez l'IP locale de votre PC en Wi-Fi).

---

## 🔑 Comptes de Démonstration

| Rôle | Email | Mot de passe | Accès |
| :--- | :--- | :--- | :--- |
| **Client** | `client@mototaxi.tn` | `Client@123` | Commande de course, carte & suivi |
| **Chauffeur** | `driver@mototaxi.tn` | `Driver@123` | Dashboard, demandes & gains |
| **Admin** | `admin@mototaxi.tn` | `Admin@123` | Supervision, chauffeurs & tarifs |
