# Privacy Policy — AquaRoute

**Effective Date:** December 28, 2026  
**Developer:** Northfield Software LTD  
**Address:** 89 Queens Head Road, Birmingham, UK  
**Contact Email:** support@northfieldsoftware.co.uk  
**Phone:** +447821354276  

## 1. Offline-First Architecture
AquaRoute is engineered to work 100% offline. Pool stops, gate codes, water chemistry readings, chemical dosing logs, and service checklists are stored locally on your device using Android Room and DataStore. You are never required to create an account or sign in to use the core LSI calculator, route checklist, or SMS recap tools.

## 2. Zero Sensitive Permissions & Photo Picker
AquaRoute does not request camera, location, contacts, or broad storage permissions. When you attach before/after pool photos to a door-hanger PDF or analyze a test-strip or equipment-pad photo with AI Diagnostics, AquaRoute uses the zero-permission Android System Photo Picker so the app only reads the specific image you select.

## 3. Optional Cloud Sync & AI Diagnostics (Pro)
- **Optional Google Sign-In & Firestore Sync:** If you choose to sign in via Google Credential Manager inside Settings, your route stops, water logs, templates, and preferences are synced to a tenant-isolated Cloud Firestore database (`aqua-route`) scoped strictly to your authenticated user ID (`/users/{uid}/...`). You may sign out at any time.
- **AI Test-Strip & Equipment Pad Diagnostics:** When you trigger an AI diagnostic online, the selected image and symptom text are sent via Firebase AI Logic (`gemini-2.5-flash`) solely to generate water readings and remediation steps. No advertising identifiers or behavioral tracking SDKs are included.

## 4. Google Play Billing
In-app subscriptions and lifetime unlocks (`aquaroute_pro_monthly`, `aquaroute_pro_yearly`, `aquaroute_pro_lifetime`) are processed securely by Google Play Billing. Northfield Software LTD does not collect or store payment card details.

## 5. Data Export, Deletion & Contact
You can export your full route and chemistry logs as CSV or JSON anytime, or delete individual pool stops directly in the app. For data deletion requests or privacy questions, email **support@northfieldsoftware.co.uk**.
