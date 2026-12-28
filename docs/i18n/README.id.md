# AquaRoute — Kalkulator LSI & Konsol Rute Kolam

**AquaRoute** (`com.northfield.aquaroute`) adalah konsol lapangan Android offline-first yang dibuat untuk teknisi servis kolam renang dan operator rute solo. Hitung keseimbangan Langelier Saturation Index (LSI) secara akurat, hitung dosis kimia sesuai permukaan, centang perhentian di zona mati sinyal, dan bagikan ringkasan servis atau laporan gantungan pintu PDF bermerek tanpa login wajib atau ketergantungan cloud.

## Fitur Utama
- **Konsol Pengukur LSI Semicircular Langsung:** Busur keseimbangan Langelier Saturation Index instan dari `-0.50` hingga `+0.50` yang bergeser mulus dari Korosif ke Seimbang dan Membentuk Kerak saat Anda menyesuaikan pH, Suhu, Kesadahan Kalsium, Alkalinitas Total, CYA, dan TDS/Garam.
- **Mesin Dosis Kimia Persis:** Menghitung penyesuaian `fl oz`, `oz`, dan `lbs` (atau Metrik `mL`/`g`) untuk Klorin Cair (12,5%), Asam Muriat (31,45%), Natrium Bikarbonat, Kalsium Klorida, dan Stabilisator CYA yang disesuaikan dengan volume kolam Persegi Panjang, Oval, Ginjal, atau Bebas serta permukaan Plester, Vinil, atau Fiberglass.
- **Karosel Perhentian Rute Horizontal:** Geser perhentian kolam hari ini dengan kode gerbang, catatan PSI filter, daftar periksa keranjang/sikat/vakum, dan berbagi ringkasan SMS instan ke pemilik rumah.
- **Superpower Android Asli:** Widget layar beranda Jetpack Glance yang menampilkan sisa perhentian dan kode gerbang berikutnya, plus aksi cepat selesai langsung dari bayangan notifikasi.
- **AquaRoute Pro (`Google Play Billing v8`):** Membuka laporan gantungan pintu PDF bermerek dengan gambar Pemilih Foto sebelum/sesudah, diagnostik strip uji & sel garam Gemini 2.5 Flash, grafik tren LSI 12 bulan, analitik pengeluaran kimia, dan cadangan Cloud Firestore terisolasi opsional.

## Membangun & Verifikasi
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## Privasi & Dukungan
- **Pengembang:** Northfield Software LTD (Birmingham, UK)
- **Dukungan:** `support@northfieldsoftware.co.uk`
- **Kebijakan Privasi:** [PRIVACY_POLICY.id.md](PRIVACY_POLICY.id.md)
