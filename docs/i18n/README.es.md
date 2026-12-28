# AquaRoute — Calculadora LSI de Piscinas y Consola de Rutas

**AquaRoute** (`com.northfield.aquaroute`) es una consola de campo Android 100% offline diseñada para técnicos de piscinas y operadores de ruta independientes. Calcula con exactitud el balance del Índice de Saturación de Langelier (LSI), determina dosis químicas adaptadas al tipo de superficie y forma de la piscina, gestiona paradas en zonas rurales sin cobertura y comparte resúmenes o avisos impresos en PDF sin necesidad de inicios de sesión obligatorios ni dependencia en la nube.

## Características Principales
- **Consola de Indicador LSI Semicircular en Vivo:** Arco de saturación de `-0.50` a `+0.50` que cambia suavemente entre Corrosivo, Equilibrado e Incrustante al ajustar pH, temperatura, dureza cálcica, alcalinidad total, CYA y TDS/Sal.
- **Motor de Dosificación Química Exacta:** Calcula ajustes precisos en unidades imperiales o métricas para cloro líquido (12.5%), ácido muriático (31.45%), bicarbonato de sodio, cloruro de calcio y estabilizador CYA para piscinas de estuco, vinilo o fibra de vidrio.
- **Carrusel Horizontal de Paradas de Ruta:** Desliza las paradas de piscinas de hoy con códigos de puerta, registros de PSI del filtro, listas de verificación de cestos, cepillado y aspirado, y comparte resúmenes por SMS al instante.
- **Widget de Pantalla de Inicio Jetpack Glance y Acciones Rápidas:** Visualiza paradas pendientes y códigos de acceso desde tu pantalla de inicio o completa paradas directamente desde la barra de notificaciones.
- **AquaRoute Pro (`Google Play Billing v8`):** Desbloquea avisos impresos en PDF personalizados con selector de fotos antes/después, diagnóstico de tiras y cloradores mediante IA Gemini 2.5 Flash, gráficos de tendencias LSI a 12 meses, análisis de costes y copia de seguridad opcional en Cloud Firestore.

## Construcción y Verificación
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## Privacidad y Soporte
- **Desarrollador:** Northfield Software LTD (Birmingham, Reino Unido)
- **Soporte:** `support@northfieldsoftware.co.uk`
- **Política de Privacidad:** [PRIVACY_POLICY.es.md](PRIVACY_POLICY.es.md)
