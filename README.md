# NPS Authentificateur

Application Android **native (Kotlin + Jetpack Compose)** de codes 2FA (TOTP / HOTP), **100 % hors ligne**.

## Fonctions
- Codes TOTP (RFC 6238) et HOTP (RFC 4226) : SHA1 / SHA256 / SHA512, 6 à 8 chiffres, période configurable
- Ajout par **scan QR** (CameraX + ML Kit embarqué, fonctionne sans réseau), depuis une **image** de la galerie, ou **saisie manuelle**
- Import direct des QR d'export de **Google Authenticator** (`otpauth-migration://`)
- Recherche, groupes, renommage, copie en un tap
- Corbeille : comptes supprimés conservés 90 jours
- Sauvegarde : export/import **chiffré par mot de passe** (PBKDF2-SHA256 + AES-256-GCM), fichier `.npsbak`
- Verrouillage biométrique / code de l'appareil, blocage des captures d'écran
- Thème sombre uniquement

## Sécurité
- Aucune permission `INTERNET` (retirée explicitement du manifeste, même transitive)
- Comptes stockés dans un fichier chiffré AES-256-GCM, clé non exportable dans l'Android Keystore
- `allowBackup="false"` : rien n'est copié dans les sauvegardes Android/cloud
- ⚠️ Si vous désinstallez l'app ou perdez la clé Keystore, les comptes sont irrécupérables : **faites des sauvegardes exportées**

## Compiler
### Avec GitHub Actions (recommandé)
1. Poussez ce dossier tel quel à la racine d'un dépôt GitHub.
2. Onglet **Actions** → workflow **Build APK** → téléchargez l'artefact `NPS-Authentificateur-apk`.
3. Un tag `v1.0.0` publie aussi l'APK dans les Releases.

### En local
Android Studio (JDK 17) : ouvrir le dossier, laisser Gradle synchroniser, puis *Run*.
En ligne de commande avec Gradle 8.9 installé : `gradle assembleDebug`
(le `gradle-wrapper.jar` n'est pas inclus ; générez-le une fois avec `gradle wrapper --gradle-version 8.9`).

## Signature
L'APK `release` est signé avec la clé **debug** pour rester installable sans keystore.
Pour une vraie publication, ajoutez votre propre `signingConfig` dans `app/build.gradle.kts`.

## Structure
```
app/src/main/java/com/nps/authenticator/
  MainActivity.kt          verrouillage + navigation
  otp/                     Base32, HOTP/TOTP, lecture otpauth:// et migration Google
  data/                    Account, stockage chiffré (Keystore), sauvegarde chiffrée
  ui/                      écrans Compose (liste, détail, ajout, sauvegarde, corbeille, réglages)
app/src/test/              vecteurs de test RFC 6238 / RFC 4226
.github/workflows/build.yml
```
