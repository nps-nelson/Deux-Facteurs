# 🔐 NPS Deux-Facteurs (Authentificateur)

[![Build APK](https://github.com/nps-nelson/Deux-Facteurs/actions/workflows/build.yml/badge.svg)](https://github.com/nps-nelson/Deux-Facteurs/actions/workflows/build.yml)
[![Site Web](https://img.shields.io/badge/Site%20Web-En%20Ligne-emerald.svg)](https://nps-nelson.github.io/Deux-Facteurs/)
[![Licence: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android-green.svg)](https://www.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9+-purple.svg)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/UI-Jetpack%25%20Compose-orange.svg)](https://developer.android.com/jetpack/compose)

Application Android **100 % native, moderne et hautement sécurisée** dédiée à la génération de codes d'authentification à deux facteurs (**TOTP / HOTP**). Conçue avec une approche *Privacy-First*, elle fonctionne entièrement hors ligne.

🌐 **Découvrez le site web officiel du projet :** [https://nps-nelson.github.io/Deux-Facteurs/](https://nps-nelson.github.io/Deux-Facteurs/)

---

## 📱 Fonctionnalités Principales

- **Algorithmes standards supportés :** 
  - **TOTP** (Time-based One-Time Password - RFC 6238)
  - **HOTP** (HMAC-based One-Time Password - RFC 4226)
  - Support de toutes les tailles de condensés : **SHA1, SHA256, SHA512**, longueurs de 6 à 8 chiffres, et périodes configurables.
- **Modes d'ajout flexibles :**
  - **Scan QR Code ultra-rapide** (CameraX + ML Kit embarqué, fonctionne sans connexion Internet).
  - Import depuis une **image enregistrée** dans la galerie.
  - Saisie manuelle de la clé secrète.
  - **Migration Google Authenticator :** Import direct par lot via les QR codes d'export (`otpauth-migration://`).
- **Organisation & Confort :**
  - Barre de recherche instantanée, système de groupes/catégories, renommage et copie du code en un seul tap.
  - **Corbeille intégrée :** Les comptes supprimés sont conservés en sécurité pendant **90 jours** avant suppression définitive.
- **Sécurité et Confidentialité :**
  - **Verrouillage biométrique / Code PIN de l'appareil**.
  - Protection contre les captures d'écran (`FLAG_SECURE`).
  - **Sauvegardes chiffrées (`.npsbak`) :** Export et import protégés par mot de maître robuste (**PBKDF2-SHA256 + AES-256-GCM**).
- **Design :** Interface moderne, épurée et élégante en **Jetpack Compose** (thème sombre optimisé).

---

## 🛡️ Architecture & Sécurité

### 1. Zéro Connexion Réseau
La permission `INTERNET` est explicitement et strictement supprimée du manifeste Android (`tools:node="remove"`), garantissant qu'aucune donnée d'authentification ne peut quitter l'appareil.

### 2. Chiffrement Matériel (Android Keystore)
- Les secrets des comptes sont stockés localement dans un fichier interne chiffré en **AES-256-GCM**.
- La clé de chiffrement est générée, stockée et manipulée au sein du composant sécurisé matériellement ou logiquement de l'appareil (**Android Keystore**), la rendant non exportable.
- `allowBackup="false"` empêche l'inclusion des secrets dans les sauvegardes automatiques Google Drive / cloud du système.

> ⚠️ **Avertissement important :** En raison de l'utilisation de l'Android Keystore, si vous désinstallez l'application ou si vous modifiez/supprimez le verrouillage de sécurité de votre appareil, la clé Keystore devient invalide et les comptes stockés localement seront irrécupérables. **Pensez à effectuer régulièrement des sauvegardes chiffrées (`.npsbak`) !**

---

## 📂 Structure du Projet

```text
app/src/main/java/com/nps/authenticator/
├── MainActivity.kt                # Point d'entrée, gestion du verrouillage & navigation
├── otp/
│   ├── Base32.kt                  # Encodage/décodage Base32
│   ├── Otp.kt                     # Implémentation TOTP & HOTP
│   ├── OtpAuthUri.kt              # Analyseur d'URI otpauth:// et migration Google
│   └── ...
├── data/
│   ├── Account.kt                 # Modèle de données des comptes 2FA
│   ├── AccountRepository.kt       # Gestion des données (écritures atomiques, corbeille)
│   ├── BackupCodec.kt             # Chiffrement et export/import .npsbak
│   └── KeystoreCipher.kt          # Intégration Android Keystore & AES-256-GCM
└── ui/
    ├── AddScreen.kt               # Écran d'ajout (Scan, Galerie, Manuel, Migration)
    ├── AppViewModel.kt            # ViewModel central (gestion d'état UI StateFlow)
    ├── BackupTab.kt               # Gestion des sauvegardes chiffrées
    ├── Components.kt              # Composants UI réutilisables Jetpack Compose
    ├── DetailScreen.kt            # Détails d'un compte & codes de secours
    ├── HomeScreen.kt              # Écran principal (liste des codes & minuteurs)
    ├── LockScreen.kt              # Écran de verrouillage biométrique
    ├── ScannerView.kt             # Vue caméra pour ML Kit / CameraX
    ├── SettingsScreen.kt          # Paramètres de l'application
    ├── Theme.kt                   # Thème Material 3 sombre
    └── TrashScreen.kt             # Gestion de la corbeille (rétention 90j)

app/src/test/                      # Tests unitaires (Vecteurs RFC 6238 / RFC 4226)
.github/workflows/build.yml        # Pipeline CI/CD GitHub Actions
```

---

## 🛠️ Guide de Compilation & Développement

### Télécharger l'APK de test
Vous pouvez récupérer l'APK de développement directement via le pipeline CI/CD :
- [Consulter les builds automatisés (GitHub Actions)](https://github.com/nps-nelson/Deux-Facteurs/actions)
- [Accéder au site web officiel](https://nps-nelson.github.io/Deux-Facteurs/)

### Option 1 : Compilation via GitHub Actions (CI/CD)
Le dépôt intègre un workflow automatisé :
1. Poussez vos modifications sur le dépôt.
2. Rendez-vous dans l'onglet [GitHub Actions](https://github.com/nps-nelson/Deux-Facteurs/actions) pour suivre la compilation et télécharger l'artefact.

### Option 2 : Compilation locale (Android Studio)
1. Prérequis : Installer **Android Studio** (avec JDK 17 ou supérieur).
2. Ouvrir le dossier racine du projet dans Android Studio.
3. Lancer la synchronisation Gradle.
4. Connecter un appareil Android ou lancer un émulateur, puis cliquer sur **Run**.

### En ligne de commande (Gradle)
```bash
# Compiler l'APK Debug
./gradlew assembleDebug
```

---

## 🧪 Tests

Le projet inclut des vecteurs de test officiels pour valider la conformité des algorithmes cryptographiques :
```bash
./gradlew test
```
Ces tests couvrent l'implémentation rigoureuse des RFCs TOTP et HOTP.

---

## 🚀 Écosystème & Autres Projets

Découvrez également mes autres réalisations et plateformes :
- ⚡ **[FableFast](https://fablefast.rf.gd/)** : Plateforme interactive rapide et intuitive.
- 🤖 **[NPS AI Platform](https://npsai.rf.gd/?i=1)** : Assistant intelligent et solutions d'intelligence artificielle.

---

## 📜 Licence

Distribué sous licence **MIT**. Voir le fichier [LICENSE](LICENSE) pour plus de détails.
