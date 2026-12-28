# AquaRoute (`com.northfield.aquaroute`) — Design Identity Specification

## 1. Brand Archetype & Mood
- **Archetype:** Organic Calm
- **Product Personality:** Sunlit mineral water clarity paired with field-grade chemical instrument precision. Designed for solo pool service technicians working outdoors in bright sunlight, wet hands, and rural cell dead zones.
- **UX Navigation Paradigm:** **Horizontal Route Stop Carousel & Live LSI Gauge Console** — today's stops glide horizontally at the top of a single cohesive workbench while the semicircular Langelier Saturation Index (LSI) gauge and live chemical dosing prescription update instantaneously underneath.

## 2. Verified Color System (WCAG >= 4.5:1 Light & Dark)
Material You Dynamic Color is available as an optional toggle in Settings (default `false`) so AquaRoute's signature mineral-teal identity remains unmistakable on launch and screenshots.

### Light Palette (Default)
| Token | Hex | Contrast / Role |
|---|---|---|
| `background` / `surface` | `#F2FBF9` | Sunlit mineral mist surface |
| `surfaceContainerLowest` | `#FFFFFF` | High-legibility card & gauge deck |
| `surfaceContainerLow` | `#E4F4F1` | Secondary panels & slider tracks |
| `surfaceContainer` | `#D7ECE8` | Carousel unselected cards |
| `onSurface` / `onBackground` | `#0B2524` | Deep abyssal slate (`14.9:1` on `#F2FBF9`) |
| `onSurfaceVariant` | `#355351` | Muted kelp gray-teal (`7.8:1` on `#F2FBF9`) |
| `primary` | `#00695C` | Deep mineral teal for buttons/labels (`6.7:1` with `#FFFFFF`) |
| `onPrimary` | `#FFFFFF` | Crisp white label on primary |
| `primaryContainer` | `#B2EFE5` | Active stop highlight (`#003730` text, `11.3:1`) |
| `secondary` | `#006494` | Deep pool-cobalt secondary actions (`6.3:1` with `#FFFFFF`) |
| `BrandAccentTeal` | `#00897B` | Gauge brand accent & iconography |
| `BrandAccentCyan` | `#00B0FF` | Water-specular indicator & secondary highlights |

### Dark Palette
| Token | Hex | Contrast / Role |
|---|---|---|
| `background` / `surface` | `#081C1E` | Deep twilight pool floor |
| `surfaceContainerLowest` | `#051315` | Recessed gauge backdrop |
| `surfaceContainerLow` | `#0E282B` | Card surface |
| `surfaceContainer` | `#143236` | Elevated interactive panels |
| `onSurface` / `onBackground` | `#E1F4F1` | Seafoam white (`14.6:1` on `#081C1E`) |
| `onSurfaceVariant` | `#9EC2BE` | Mist teal (`8.7:1` on `#081C1E`) |
| `primary` | `#4FD8C6` | Luminous aqua primary (`10.2:1` with `#003731`) |
| `onPrimary` | `#003731` | Deep teal-ink on primary |
| `secondary` | `#5CC8FF` | Bright cyan secondary (`9.4:1` with `#003549`) |
| `error` | `#FFB4AB` | High-contrast alert (`10.3:1` on `#081C1E`) |

### Semantic LSI Arc Tokens
- **Corrosive (`LSI < -0.30`):** Light `#B3261E` / Dark `#FF6B6B`
- **Balanced (`-0.30 <= LSI <= +0.30`):** Light `#007A5A` / Dark `#34D399`
- **Scale Forming (`LSI > +0.30`):** Light `#9A5B00` / Dark `#FFB74D`

## 3. Typography & `tnum` Discipline
- **Display & Route Stop Headers:** `Outfit` (`res/font/outfit_variable.ttf`) — geometric clarity, open counters.
- **Numeric Telemetry & Doses:** `DM Mono` (`res/font/dm_mono_regular.ttf`, `dm_mono_medium.ttf`) with `fontFeatureSettings = "tnum"` on every pH, FC, TA, CH, CYA, Temp, TDS, LSI, gallonage, PSI, gate code, cost, and dose badge.
- **Font Scaling:** Tested up to `150%` (`1.5x` system fontScale) using `heightIn(min = 48.dp)` instead of fixed `height` on cards/chips/buttons and scrollable vertical containers.

## 4. Signature Interactive Canvas & Haptics
- **Semicircular LSI Balance Arc (`LsiBalanceArcCanvas`):** Custom Compose `Canvas` sweeping `-0.50` to `+0.50` (with visual clamp `-1.00..+1.00` range markers), segmented gradient zones (Corrosive Crimson -> Balanced Emerald -> Scale Amber), smooth spring-animated needle & indicator dot, and `HapticFeedbackType.TextHandleMove` when crossing balance thresholds.
- **12-Month LSI Trend & Cost Band (`LsiTrendChartCanvas`):** Custom Compose `Canvas` plotting historical pool LSI readings against the `-0.30..+0.30` target corridor.

## 5. Native Android Superpowers
1. **Jetpack Glance Route Widget (`AquaRouteWidget`):** Displays remaining daily stops, next stop name, gate code badge, last LSI pill, and 1-tap `Mark Next Done` action directly on the home screen.
2. **Rich Notification Quick-Action (`StopNotificationManager` + `MarkStopCompleteReceiver`):** Allows field technicians to mark the active pool stop complete directly from the notification shade without unlocking the app.
3. **Static App Shortcuts (`shortcuts.xml`):** Instant launch shortcuts for Quick LSI Calc and Today's Route.

## 6. Accessibility & Layout Guardrails
- Minimum `48.dp` touch targets on all interactive buttons, carousel chips, and steppers.
- Color is always paired with explicit text labels (`Corrosive`, `Balanced`, `Scale Forming`) and semantic icons.
- Edge-to-edge enabled with `statusBarsPadding()` on custom top bars, `navigationBarsPadding()` / `imePadding()` in sheets, and `Modifier.semantics { testTagsAsResourceId = true }` on root & every modal window.
