# AquaRoute — Calculateur LSI de Piscine & Console de Tournées

**AquaRoute** (`com.northfield.aquaroute`) est une console de terrain Android 100 % hors-ligne conçue pour les techniciens de piscine et les exploitants de tournées indépendants. Calculez avec précision l'équilibre de l'indice de saturation de Langelier (LSI), déterminez les dosages chimiques adaptés au revêtement et à la forme du bassin, gérez les arrêts en zone blanche et partagez des récapitulatifs ou avis de passage PDF sans connexion obligatoire ni dépendance cloud.

## Fonctionnalités Clés
- **Console de Jauge LSI Semicirculaire en Direct :** Arc de saturation de `-0,50` à `+0,50` passant fluidement du Corrosif à l'Équilibré et à l'Entartrant lors du réglage du pH, de la température, de la dureté calcique, du TAC, du CYA et du TDS/Sel.
- **Moteur de Dosage Chimique Précis :** Calcule les ajustements exacts en unités impériales ou métriques pour le chlore liquide (12,5 %), l'acide muriatique (31,45 %), le bicarbonate de sodium, le chlorure de calcium et le stabilisant CYA pour piscines en plâtre, vinyle ou fibre de verre.
- **Carrousel Horizontal de Tournée :** Faites défiler les arrêts de piscine du jour avec codes de portail, pression PSI du filtre, listes de contrôle (paniers, brosse, aspirateur) et partage de SMS instantané.
- **Widget d'Écran d'Accueil Jetpack Glance & Actions Rapides :** Affichez les arrêts restants et le code du portail depuis votre écran d'accueil ou terminez un arrêt directement depuis le volet de notifications.
- **AquaRoute Pro (`Google Play Billing v8`) :** Débloque les avis de passage PDF personnalisés avec sélecteur de photos avant/après, le dépannage par IA Gemini 2.5 Flash pour bandelettes et électrolyseurs, les graphiques de tendances LSI sur 12 mois, l'analyse des coûts et la sauvegarde cloud optionnelle.

## Construction et Vérification
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## Confidentialité & Support
- **Développeur :** Northfield Software LTD (Birmingham, Royaume-Uni)
- **Support :** `support@northfieldsoftware.co.uk`
- **Politique de Confidentialité :** [PRIVACY_POLICY.fr.md](PRIVACY_POLICY.fr.md)
