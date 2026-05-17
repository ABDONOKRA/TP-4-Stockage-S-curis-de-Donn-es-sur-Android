# TP4 - Application de Prise de Notes Sécurisée 🛡️

Ce projet est une application Android de démonstration axée sur la **cybersécurité** et la **protection des données locales**. Elle permet à un utilisateur de créer un compte et de sauvegarder des notes privées dans un environnement hautement sécurisé.

## 📺 Démo Vidéo
> **Note :** Vous pouvez insérer ici le lien vers votre enregistrement d'écran.
> [Lien vers la vidéo de démonstration (Français)](#)

---

## 🌟 Fonctionnalités Clés
1.  **Authentification Forte** : Création de compte avec mot de passe haché (pas de stockage en clair).
2.  **Coffre-fort de Notes** : Ajout et consultation de notes stockées de manière chiffrée.
3.  **Base de Données Chiffrée** : Utilisation de SQLCipher pour verrouiller le fichier de base de données.
4.  **Journalisation Sécurisée** : Chaque action est enregistrée dans un fichier `.enc` chiffré via le matériel du téléphone.
5.  **Protection Matérielle** : Intégration avec Android Keystore et support de la StrongBox.

---

## 🏗️ Architecture Technique

### 🔑 Sécurité des Accès (Login)
L'application utilise l'algorithme **PBKDF2WithHmacSHA256** avec :
*   **15 000 itérations** pour ralentir les attaques par force brute.
*   **Un Sel (Salt) aléatoire** de 16 octets unique pour chaque utilisateur.

### 🗄️ Base de Données (SQLCipher)
La base de données Room est protégée par une couche **SQLCipher**. 
*   Une clé de chiffrement de 256 bits est générée au premier lancement.
*   Cette clé est elle-même chiffrée et stockée dans les `EncryptedSharedPreferences`.

### 🛡️ Gestion des Clés (VaultManager)
Le `VaultManager` interagit avec le **Android Keystore System** :
*   Les clés ne sont jamais exposées en RAM de manière persistante.
*   Utilisation prioritaire de la **StrongBox** (puce de sécurité isolée) si le matériel le permet.

### 📄 Stockage de Fichiers (SecureFileStore)
Utilisation de la bibliothèque **Jetpack Security** pour chiffrer les fichiers de logs :
*   Schéma : `AES256_GCM_HKDF_4KB`.
*   Assure l'intégrité et la confidentialité des journaux d'activité.

---

## 🚀 Comment tester l'APK ?

1.  **Enregistrement** :
    *   Lancez l'app.
    *   Saisissez un nom d'utilisateur et un mot de passe (**min. 6 caractères**).
    *   Cliquez sur **CREATE ACCOUNT**.
2.  **Prise de Notes** :
    *   Une fois connecté, cliquez sur "Go to Notes".
    *   Ajoutez un titre et un contenu, puis enregistrez.
3.  **Persistance** :
    *   Quittez et relancez l'app pour vérifier que vos données sont toujours là après reconnexion.
4.  **Vérification des Logs** :
    *   Consultez le `Logcat` dans Android Studio pour voir les confirmations de chiffrement matériel (`Root key initialized`, `StrongBox check`).

---

## 🛠️ Technologies Utilisées
*   **Langage** : Java
*   **Base de données** : Room + SQLCipher
*   **Sécurité** : Android Jetpack Security, Android Keystore, PBKDF2.
*   **Interface** : Material Components Android.

---
*Projet réalisé dans le cadre du TP4 - Sécurité Mobile.*
