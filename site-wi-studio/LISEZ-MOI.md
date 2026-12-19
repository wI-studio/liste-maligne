# Mettre Liste Maligne sur le site wi-studio.github.io

Tout est prêt. Tu n’as que des fichiers à télécharger puis à déposer
dans le dépôt du site. Aucune ligne de code à écrire.

## Étape 1 — Télécharge ces 4 fichiers

- [index.html](https://raw.githubusercontent.com/wI-studio/liste-maligne/arena/fca55bb4-liste-maligne/site-wi-studio/index.html)
- [apps.json](https://raw.githubusercontent.com/wI-studio/liste-maligne/arena/fca55bb4-liste-maligne/site-wi-studio/apps.json)
- [liste-maligne.png](https://raw.githubusercontent.com/wI-studio/liste-maligne/arena/fca55bb4-liste-maligne/site-wi-studio/liste-maligne.png)
- [l’APK Liste Maligne](https://github.com/wI-studio/liste-maligne/releases/download/v1.0.0/liste-maligne-1.0.0-release.apk)

⚠️ Renomme le fichier APK téléchargé en **ListeMaligne.apk**
(exactement comme ça, sans les tirets ni la version).

## Étape 2 — Dépose-les dans le dépôt du site

1. Ouvre <https://github.com/wI-studio/wI-studio.github.io>
2. Clique sur **Add file → Upload files**
3. Glisse les 4 fichiers téléchargés
4. Pour `index.html` et `apps.json`, GitHub te proposera de les
   remplacer : confirme.
5. Clique sur le bouton vert **Commit changes**

## Étape 3 — Vérifie

Attends environ une minute, puis ouvre
<https://wi-studio.github.io/> : le site doit afficher
**deux applications**, Calculo et Liste Maligne, chacune avec
son bouton de téléchargement.

## Plus tard, pour les prochaines versions (optionnel)

Le fichier `liste-maligne-apk.yml` de ce dossier permet de
récupérer automatiquement le nouvel APK depuis la Release
Liste Maligne. Pour l’installer sur le site :

1. Dans le dépôt du site, **Add file → Create new file**
2. Nomme-le `.github/workflows/liste-maligne-apk.yml`
3. Colle dedans le contenu du fichier `liste-maligne-apk.yml`,
   puis **Commit changes**
4. Onglet **Actions** du site → « Mettre à jour l'APK Liste Maligne »
   → **Run workflow**

Ensuite, à chaque nouvelle version de l’application, il suffira
de relancer ce workflow (après avoir ajusté le numéro de version
dans le fichier si nécessaire).

## Pour une session Arena ouverte sur le dépôt du site

Le fichier `integration.patch` contient exactement ces changements
(les deux applications dans `apps.json` et le `FALLBACK`, l’icône
et le workflow de récupération de l’APK). Il s’applique tel quel
sur le dépôt `wI-studio/wI-studio.github.io`.
