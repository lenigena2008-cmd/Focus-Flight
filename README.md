# FocusFlight (Android / Jetpack Compose)

Application Android de concentration en mode vol inspirée d'un vrai trajet aérien.

## Fonctionnalités incluses
- Choix de l'aéroport de **départ** et d'**arrivée** (20 aéroports européens avec distance Haversine et durée estimée).
- Sélection d'un **siège** et simulation de **passagers à bord** (noms, sièges, activités).
- **Blocage d'applications** avant le décollage (service en arrière-plan basé sur `UsageStatsManager`).
- Écran de vol sombre fidèle au style hublot :
  - **Hublot animé** avec nuages en mouvement et **cycle jour → coucher de soleil → crépuscule → nuit étoilée**.
  - **Volet (shutter)** coulissant au clic ou via le bouton.
  - **Carte en direct** avec trajectoire en pointillés et avion qui avance selon la progression réelle.
  - **Chrono `TIME TO LANDING`**, barre de progression et distance parcourue / restante.
  - **Son de cabine** synthétisé localement (`AudioTrack`, 100 % hors ligne).
  - **Mode Ne pas déranger (DND)** intégré + raccourci vers les réglages du **mode avion**.

## Compiler l'APK sur GitHub Actions
1. Crée un dépôt GitHub et importe tous les fichiers de ce zip (garde bien le dossier caché `.github/workflows/build-apk.yml`).
2. Va dans l'onglet **Actions** de ton dépôt GitHub.
3. Le workflow **Build Android APK** se lance automatiquement (ou clique sur *Run workflow*).
4. Une fois terminé, télécharge l'artifact **`FocusFlight-debug-apk`** contenant `app-debug.apk`.

## Note importante sur le Mode Avion
Pour des raisons de sécurité, Android interdit aux applications tierces (sans root) d'activer le mode avion automatiquement. L'app ouvre donc directement le réglage système en 1 clic avant le décollage.
