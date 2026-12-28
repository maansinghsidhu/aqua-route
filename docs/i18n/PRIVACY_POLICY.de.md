# Datenschutzbestimmungen — AquaRoute

**Gültig ab:** 28. Dezember 2026  
**Entwickler:** Northfield Software LTD  
**Adresse:** 89 Queens Head Road, Birmingham, UK  
**E-Mail:** support@northfieldsoftware.co.uk  

## 1. Offline-First-Architektur
AquaRoute arbeitet zu 100 % offline. Poolstopps, Torcodes, Wasserwerte und Checklisten werden lokal auf Ihrem Gerät via Android Room und DataStore gespeichert. Für die Kernfunktionen ist kein Konto erforderlich.

## 2. Keine sensiblen Berechtigungen &amp; Fotoauswahl
AquaRoute benötigt keine Kamera-, Standort- oder Kontakte-Berechtigungen. Zum Anhängen von Vorher/Nachher-Fotos oder Analysieren von Teststreifen wird der sichere System-Foto-Picker verwendet, sodass nur das explizit ausgewählte Bild gelesen wird.

## 3. Optionaler Cloud-Sync &amp; KI-Diagnose (Pro)
- **Optionale Google-Anmeldung &amp; Firestore-Sync:** Wenn Sie sich über Google Credential Manager anmelden, werden Ihre Routen in einer mandantengetrennten Firestore-Datenbank (`aqua-route`) gesichert. Sie können sich jederzeit abmelden.
- **KI-Teststreifen-Diagnose:** Ausgewählte Fotos werden über Firebase AI Logic (`gemini-2.5-flash`) zur Ermittlung von Messwerten und Empfehlungen verarbeitet.

## 4. Google Play Billing
Abonnements und Lifetime-Freischaltungen werden sicher über Google Play Billing abwickelt. Northfield Software LTD speichert keine Zahlungsdaten.

## 5. Datenexport &amp; Kontakt
Sie können Ihre Protokolle jederzeit als CSV oder JSON exportieren oder löschen. Bei Fragen wenden Sie sich an **support@northfieldsoftware.co.uk**.
