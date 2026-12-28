# Kebijakan Privasi — AquaRoute

**Tanggal Efektif:** 28 Desember 2026  
**Pengembang:** Northfield Software LTD  
**Alamat:** 89 Queens Head Road, Birmingham, UK  
**Email Kontak:** support@northfieldsoftware.co.uk  
**Telepon:** +447821354276  

## 1. Arsitektur Offline-First
AquaRoute dirancang untuk bekerja 100% secara offline. Perhentian kolam, kode gerbang, pembacaan kimia air, log dosis kimia, dan daftar periksa servis disimpan secara lokal di perangkat Anda menggunakan Android Room and DataStore. Anda tidak pernah diwajibkan untuk membuat akun atau masuk untuk menggunakan kalkulator LSI inti, daftar periksa rute, atau alat ringkasan SMS.

## 2. Tanpa Izin Sensitif & Pemilih Foto
AquaRoute tidak meminta izin kamera, lokasi, kontak, atau penyimpanan luas. Saat Anda melampirkan foto kolam sebelum/sesudah ke PDF gantungan pintu atau menganalisis strip uji atau foto bantalan peralatan dengan Diagnostik AI, AquaRoute menggunakan Pemilih Foto Sistem Android tanpa izin sehingga aplikasi hanya membaca gambar spesifik yang Anda pilih.

## 3. Sinkronisasi Cloud Opsional & Diagnostik AI (Pro)
- **Masuk Google Opsional & Sinkronisasi Firestore:** Jika Anda memilih untuk masuk melalui Google Credential Manager di dalam Pengaturan, perhentian rute, log air, templat, dan preferensi Anda disinkronkan ke database Cloud Firestore yang diisolasi penyewa (`aqua-route`) yang dicakup secara ketat untuk ID pengguna yang diautentikasi (`/users/{uid}/...`). Anda dapat keluar kapan saja.
- **Diagnostik Strip Uji & Bantalan Peralatan AI:** Saat Anda memicu diagnostik AI secara online, gambar yang dipilih dan teks gejala dikirim melalui Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk menghasilkan pembacaan air dan langkah-langkah remediasi. Tidak ada pengidentifikasi iklan atau SDK pelacakan perilaku yang disertakan.

## 4. Penagihan Google Play
Langganan dalam aplikasi dan pembukaan kunci seumur hidup (`aquaroute_pro_monthly`, `aquaroute_pro_yearly`, `aquaroute_pro_lifetime`) diproses secara aman oleh Google Play Billing. Northfield Software LTD tidak mengumpulkan atau menyimpan detail kartu pembayaran.

## 5. Ekspor Data, Penghapusan & Kontak
Anda dapat mengekspor rute lengkap dan log kimia sebagai CSV atau JSON kapan saja, atau menghapus perhentian kolam individual secara langsung di dalam aplikasi. Untuk permintaan penghapusan data atau pertanyaan privasi, email **support@northfieldsoftware.co.uk**.
