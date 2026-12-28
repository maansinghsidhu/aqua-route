# Política de Privacidad — AquaRoute

**Fecha de vigencia:** 28 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD  
**Dirección:** 89 Queens Head Road, Birmingham, Reino Unido  
**Correo de contacto:** support@northfieldsoftware.co.uk  
**Teléfono:** +447821354276  

## 1. Arquitectura 100% Offline
AquaRoute está diseñado para funcionar sin conexión a Internet. Las paradas de piscina, códigos de puerta, lecturas químicas, registros de dosificación y listas de verificación se almacenan localmente en su dispositivo mediante Android Room y DataStore. Nunca se le exigirá crear una cuenta ni iniciar sesión para utilizar el calculador LSI, las listas de ruta o las herramientas de SMS.

## 2. Permisos Mínimos y Selector de Fotos
AquaRoute no solicita permisos de cámara, ubicación, contactos ni almacenamiento amplio. Al adjuntar fotos de antes y después a un informe o analizar una tira reactiva con el Diagnóstico IA, AquaRoute utiliza el Selector de Fotos del Sistema Android (sin permisos), garantizando que la aplicación solo lea la imagen seleccionada específicamente.

## 3. Sincronización Cloud y Diagnóstico IA Opcionales (Pro)
- **Inicio de sesión opcional con Google y sincronización en Firestore:** Si decide iniciar sesión mediante Google Credential Manager en los Ajustes, sus paradas, registros, plantillas y preferencias se sincronizarán en una base de datos Cloud Firestore aislada (`aqua-route`) vinculada estrictamente a su ID de usuario autenticado (`/users/{uid}/...`). Puede cerrar sesión en cualquier momento.
- **Diagnóstico IA de tiras y equipos:** Al ejecutar un diagnóstico IA en línea, la imagen seleccionada y el texto de síntomas se envían a través de Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para generar lecturas de agua y pasos de remediación. No se incluyen identificadores publicitarios ni SDKs de seguimiento.

## 4. Google Play Billing
Las suscripciones y desbloqueos vitalicios en la aplicación (`aquaroute_pro_monthly`, `aquaroute_pro_yearly`, `aquaroute_pro_lifetime`) se procesan de forma segura a través de Google Play Billing. Northfield Software LTD no recopila ni almacena datos de tarjetas de pago.

## 5. Exportación de Datos, Eliminación y Contacto
Puede exportar su ruta completa y registros químicos en formato CSV o JSON en cualquier momento, o eliminar paradas individuales directamente en la aplicación. Para solicitudes de eliminación de datos o consultas de privacidad, envíe un correo electrónico a **support@northfieldsoftware.co.uk**.
