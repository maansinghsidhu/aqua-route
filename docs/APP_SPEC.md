# AquaRoute (`aqua-route`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #65 of 150 (Wave 3 · Position #5/30)
- **Package ID:** `com.northfield.aquaroute`
- **Google Play Title (`<= 30` chars):** `AquaRoute: Pool LSI & Route`
- **Cluster & Pillar:** `A3` — Mobile Field Services, Property Inspection, Cleaning & Specialty Technicians (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **94/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `aqua-route-kk5rp`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `aqua-route`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#aqua-route`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Offline LSI water-balance dosing and branded pool service door-hanger reports.
- **Competitor Gap Verified:** Pool service route apps suffer 1-star reviews for losing backyard chemical readings in rural dead zones, locking techs out of closing stops when rigid compliance fields glitch, and charging steep per-tech monthly subscriptions just to send branded service door-hanger reports.
- **Primary ASO Keyword:** `pool service tech app`
- **Secondary ASO Keywords:** `pool LSI calculator`, `pool route log app`, `pool chemical dosing calculator`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Horizontal Route Stop Carousel & Live LSI Gauge Console**
- **Design Archetype:** Organic Calm
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F2FBF9` · Dark Surface: `#081C1E`
  - Primary Accent: `#00897B` · Secondary Accent: `#00B0FF`
- **Typography Pairing:** Outfit (Display/Route stop headers) + DM Mono (pH, FC, TA, CH, CYA & LSI tnum) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Custom Compose Canvas semicircular Langelier Saturation Index (LSI) balance arc (-0.50 to +0.50) that shifts smoothly from corrosive crimson to balanced emerald to scale amber as sliders move.
- **Native Android Superpower:** Jetpack Glance Route Widget showing today's remaining pool stops, next gate code, and quick-log action, plus Notification Action to mark stop complete without unlocking full UI.
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Langelier Saturation Index (LSI) & chemical dosing engine computing temperature-adjusted carbonate alkalinity, pH, calcium hardness, TDS, and CYA factors to return exact oz/lbs adjustments (muriatic acid, sodium bicarb, calcium chloride, liquid chlorine, CYA) tailored to pool volume (rectangular, oval, kidney, freeform) and plaster/vinyl/fiberglass surface targets.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline Langelier Saturation Index (LSI) calculator with real-time corrosive/scale gauge
- Exact chemical dosing calculator (liquid chlorine, cal-hypo, muriatic acid, bicarb, CYA) by pool gallons
- Daily route stop checklist with filter pressure, basket/brush ticks, and zero login wall
- Instant text/SMS service recap with chemical dosages for homeowner confirmation

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`aquaroute_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`aquaroute_pro_yearly`): `$34.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`aquaroute_pro_lifetime`): `$59.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) green-pool algae recovery & equipment pad photo troubleshooter
- Firebase Auth & Named Cloud Firestore sync for multi-tech route coverage and chemical spend logs
- Branded customer door-hanger PDF report with LSI dial visual, chemistry table, and before/after pool photo
- Per-pool 12-month LSI trend charts, monthly chemical cost-per-stop profitability, and custom route templates
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Test-strip / equipment-pad diagnostic assistant via Firebase AI Logic (gemini-2.5-flash): reads multi-pad test strip or salt-cell error photos from Photo Picker into structured water readings plus algae/scaling remediation step checklists.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`pool_stops`, `water_logs`, `chemical_inventories`, `route_schedules`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `backend-resilience`
- `android-qa-testing`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-lsi-calculator-and-dose-output.yaml`
- `.maestro/02-route-stop-checklist-offline-save.yaml`
- `.maestro/03-door-hanger-preview-and-share.yaml`
