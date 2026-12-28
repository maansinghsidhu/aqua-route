# AquaRoute — Pool LSI Calculator & Service Route Console

**AquaRoute** (`com.northfield.aquaroute`) is an offline-first Android field console built for pool service technicians and solo route operators. Calculate exact Langelier Saturation Index (LSI) balance, compute surface-tailored chemical doses, check off stops in rural dead zones, and share homeowner service recaps or branded PDF door-hangers without forced logins or cloud lock-in.

## Key Features
- **Live Semicircular LSI Gauge Console:** Instant `-0.50` to `+0.50` Langelier Saturation Index balance arc shifting smoothly from Corrosive to Balanced to Scale Forming as you adjust pH, Temperature, Calcium Hardness, Total Alkalinity, CYA, and TDS/Salt.
- **Exact Chemical Dosing Engine:** Computes precise `fl oz`, `oz`, and `lbs` (or Metric `mL`/`g`) adjustments for Liquid Chlorine (12.5%), Muriatic Acid (31.45%), Sodium Bicarbonate, Calcium Chloride, and CYA Stabilizer tailored to Rectangular, Oval, Kidney, or Freeform pool volumes and Plaster, Vinyl, or Fiberglass surfaces.
- **Horizontal Route Stop Carousel:** Swipe today's pool stops with gate codes, filter PSI logs, basket/brush/vacuum checklists, and instant SMS homeowner recap sharing.
- **Jetpack Glance Home Screen Widget & Shade Quick-Action:** View remaining stops and next gate code from your home screen or mark a stop complete directly from the notification shade.
- **AquaRoute Pro (`Google Play Billing v8`):** Unlocks branded PDF door-hanger reports with before/after Photo Picker images, Gemini 2.5 Flash test-strip & salt-cell diagnostics, 12-month LSI trend charts, chemical spend analytics, and optional tenant-isolated Cloud Firestore backup.

## Build & Verify
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## Privacy & Support
- **Developer:** Northfield Software LTD (Birmingham, UK)
- **Support:** `support@northfieldsoftware.co.uk`
- **Privacy Policy:** [PRIVACY_POLICY.md](PRIVACY_POLICY.md)
