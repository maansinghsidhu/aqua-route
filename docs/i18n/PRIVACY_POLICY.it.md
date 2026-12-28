# Informativa sulla Privacy — AquaRoute

**Data di Efficacia:** 28 dicembre 2026  
**Sviluppatore:** Northfield Software LTD  
**Indirizzo:** 89 Queens Head Road, Birmingham, Regno Unito  
**Email:** support@northfieldsoftware.co.uk  

## 1. Architettura Offline-First
AquaRoute è progettata per funzionare offline al 100%. Fermate, codici cancello, registri chimici e checklist sono memorizzati localmente sul dispositivo tramite Android Room e DataStore.

## 2. Zero Permessi Sensibili &amp; Foto Picker
AquaRoute non richiede permessi di fotocamera, posizione o contatti. Per aggiungere foto o analizzare strisce reattive, utilizza il selettore foto di sistema protetto.

## 3. Sincronizzazione Cloud &amp; Diagnostica IA (Pro)
- **Google Sign-In opzionale:** Se decidi di effettuare l'accesso tramite Google Credential Manager, i tuoi dati vengono sincronizzati in un database Firestore isolato (`aqua-route`).
- **Diagnostica IA:** Le immagini selezionate vengono inviate tramite Firebase AI Logic (`gemini-2.5-flash`) unicamente per generare valori e passaggi correttivi.

## 4. Google Play Billing
Gli abbonamenti e gli sblocchi sono gestiti in modo sicuro da Google Play Billing. Northfield Software LTD non memorizza dati di pagamento.

## 5. Esportazione Dati &amp; Contatti
Puoi esportare i tuoi registri in formato CSV o JSON in qualsiasi momento. Per richieste sulla privacy, contatta **support@northfieldsoftware.co.uk**.
