# Politique de Confidentialité — AquaRoute

**Date d'entrée en vigueur :** 28 décembre 2026  
**Développeur :** Northfield Software LTD  
**Adresse :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**E-mail de contact :** support@northfieldsoftware.co.uk  
**Téléphone :** +447821354276  

## 1. Architecture 100 % Hors-Ligne
AquaRoute est conçu pour fonctionner 100 % hors-ligne. Les arrêts de piscine, codes de portail, relevés chimiques, historiques de dosage et listes de contrôle sont stockés localement sur votre appareil via Android Room et DataStore. Vous n'êtes jamais obligé de créer un compte ou de vous connecter pour utiliser le calculateur LSI, les tournées ou les outils SMS.

## 2. Permissions Minimales et Sélecteur de Photos
AquaRoute ne demande aucune permission d'appareil photo, de localisation, de contacts ou de stockage étendu. Lorsque vous joignez des photos avant/après à un rapport ou analysez une bandelette avec le Diagnostic IA, AquaRoute utilise le Sélecteur de Photos du Système Android (sans permission), garantissant que l'application ne lit que l'image spécifiquement sélectionnée.

## 3. Synchro Cloud & Diagnostic IA Optionnels (Pro)
- **Connexion Google optionnelle et synchronisation Firestore :** Si vous choisissez de vous connecter via Google Credential Manager dans les Paramètres, vos arrêts, relevés, modèles et préférences sont synchronisés dans une base de données Cloud Firestore isolée (`aqua-route`) strictement limitée à votre ID utilisateur authentique (`/users/{uid}/...`). Vous pouvez vous déconnecter à tout moment.
- **Diagnostic IA bandelettes et équipements :** Lors d'un diagnostic IA en ligne, l'image sélectionnée et le texte des symptômes sont transmis via Firebase AI Logic (`gemini-2.5-flash`) exclusivement pour générer les relevés d'eau et les étapes de remédiation. Aucun identifiant publicitaire ni SDK de suivi comportemental n'est inclus.

## 4. Google Play Billing
Les abonnements et déblocages à vie intégrés (`aquaroute_pro_monthly`, `aquaroute_pro_yearly`, `aquaroute_pro_lifetime`) sont traités de manière sécurisée par Google Play Billing. Northfield Software LTD ne collecte ni ne stocke aucun détail de carte de paiement.

## 5. Exportation de Données, Suppression et Contact
Vous pouvez exporter l'intégralité de votre tournée et vos historiques chimiques au format CSV ou JSON à tout moment, ou supprimer des arrêts individuels directement dans l'application. Pour toute demande de suppression de données ou question sur la confidentialité, envoyez un e-mail à **support@northfieldsoftware.co.uk**.
