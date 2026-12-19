# Liste Maligne 🛒

Une liste de courses **Android uniquement**, pensée pour être maligne :
articles triés par rayon de supermarché, budget estimé en temps réel et
zéro oubli dans les rayons.

> ⚠️ **Android seulement — pas d'iOS.** Un fichier APK est le format
> d'installation Android ; il ne s'installe pas sur iPhone/iPad. Il n'y a
> donc volontairement aucun build iOS dans ce projet.

[![Build Android APK](https://github.com/wI-studio/liste-maligne/actions/workflows/build-apk.yml/badge.svg)](https://github.com/wI-studio/liste-maligne/actions/workflows/build-apk.yml)

## Fonctionnalités

- **Tri par rayon** : Fruits & Légumes, Boulangerie, Épicerie, Boissons,
  Frais, Boucherie, Surgelés, Hygiène, Maison… la liste suit ton parcours
  dans le magasin (tri par nom, urgents d'abord ou « à cocher d'abord »
  aussi disponibles).
- **Quantités et unités** : pc, kg, g, L, cl, paquet, boîte… avec
  +/- directement sur l'article.
- **Budget estimé** : prix optionnel par article, total et « reste à
  acheter » affichés en permanence.
- **Priorités malines** : 🔥 *Urgent* (promo, rupture…) et ❄️ *À acheter
  en dernier* (produits frais/surgelés, pour garder la chaîne du froid).
- **Recherche tolérante** : insensible à la casse et aux accents
  (« cafe » trouve « Café »), filtre par rayon, masquage des cochés.
- **Progression motivante**, annulation après suppression, vidage
  sécurisé, exemples fournis au premier lancement.
- **Partage** de la liste en texte (WhatsApp, SMS, presse-papiers…)
  via le menu de partage Android.
- **100 % local** : aucune inscription, aucun serveur, aucune pub.
  La liste est stockée sur le téléphone (SharedPreferences).
- **Interface joyeuse mais respirable** : fond crème ensoleillé, barre de
  progression compacte, tris et filtres rangés dans le menu, une couleur
  par rayon en touche discrète, panier mascotte souriant en guise de logo
  (icône générée par `tools/generate_icon.py`), mode sombre automatique.

## Télécharger l'APK (sans compiler)

Chaque push compile l'APK automatiquement via
[GitHub Actions](https://github.com/wI-studio/liste-maligne/actions/workflows/build-apk.yml) :

1. Ouvre l'onglet **Actions** du dépôt et clique sur la dernière exécution
   réussie de *Build Android APK*.
2. Dans la section **Artifacts**, télécharge **`liste-maligne-apk`**.
3. Décompresse si besoin, puis ouvre le fichier
   `liste-maligne-1.0.0-release.apk` (ou `-debug.apk`) sur ton téléphone
   Android.
4. Android te demandera d'autoriser l'installation « depuis cette source »
   : accepte, puis installe. Prérequis : **Android 8.0 ou supérieur**.

Alternative officielle : les tags `v*` publient une **Release GitHub**
avec les APK en pièces jointes (plus les sommes SHA-256 dans
`SHA256SUMS.txt` pour vérifier l'intégrité).

```bash
git tag v1.0.0
git push origin v1.0.0   # déclenche la compilation + la Release
```

## Compiler en local

Prérequis : **JDK 17** et le **SDK Android 34**
(`ANDROID_HOME` défini, ou ouvre le projet dans Android Studio).

```bash
./gradlew testDebugUnitTest          # tests unitaires
./gradlew assembleDebug              # APK de debug
./gradlew assembleRelease            # APK release
```

APK générés :

- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release.apk`

## Signer la version release (optionnel mais recommandé)

Sans configuration, l'APK « release » produit par la CI est signé avec la
clé de debug d'Android : il est installable, parfait pour tester, mais
ce n'est pas la signature à utiliser pour publier durablement (une clé
différente plus tard empêcherait les mises à jour par-dessus).

Pour signer avec ta propre clé :

1. Crée un keystore : `keytool -genkeypair -keystore ma-cle.jks -alias liste-maligne -keyalg RSA -keysize 2048 -validity 10000`
2. **En local** : copie `keystore.properties.example` en
   `keystore.properties` (jamais commité — il est dans `.gitignore`) et
   remplis les valeurs.
3. **En CI** : ajoute les secrets GitHub `KEYSTORE_BASE64` (contenu du
   keystore encodé en base64), `KEYSTORE_PASSWORD`, `KEY_ALIAS` et
   `KEY_PASSWORD`. Le workflow `Build Android APK` génère alors
   `keystore.properties` et signe l'APK release avec ta clé.

## GitHub Actions

Le workflow [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml)
se déclenche à chaque push, chaque pull request, chaque tag `v*` et
manuellement (`workflow_dispatch`). Il :

1. installe Java 17 (Temurin) et le SDK Android 34,
2. lance les tests unitaires (`testDebugUnitTest`),
3. compile les APK `debug` et `release` (`assembleDebug assembleRelease`),
4. renomme les APK (`liste-maligne-<version>-debug.apk`, `-release.apk`),
   génère `SHA256SUMS.txt` et publie le tout en artefact téléchargeable,
5. sur les tags `v*`, publie en plus une Release GitHub avec les APK.

## Structure du projet

```
app/src/main/java/com/wistudio/listemaligne/
├── MainActivity.kt   # Interface Jetpack Compose (Material 3)
└── Model.kt          # Articles, rayons, tris, recherche, partage, stockage local
app/src/test/.../     # Tests unitaires (JUnit)
tools/generate_icon.py # Régénère l'icône de l'application (Pillow)
.github/workflows/    # Compilation automatique de l'APK
```

Stack : Kotlin 2.0.20, Jetpack Compose (BOM 2024.08.00), Android Gradle
Plugin 8.5.2, Gradle 8.9, compileSdk/targetSdk 34, minSdk 26 (Android 8+).
Identifiant de l'application : `com.wistudio.listemaligne`.
