# Gizlilik Politikası — AquaRoute

**Yürürlük Tarihi:** 28 Aralık 2026  
**Geliştirici:** Northfield Software LTD  
**Adres:** 89 Queens Head Road, Birmingham, UK  
**E-posta:** support@northfieldsoftware.co.uk  

## 1. Çevrimdışı Öncelikli Mimari
AquaRoute %100 çevrimdışı çalışacak şekilde tasarlanmıştır. Havuz durakları, kapı kodları, su kimyası kayıtları ve servis kontrol listeleri cihazınızda yerel olarak Android Room ve DataStore kullanılarak saklanır.

## 2. Hassas İzin Yok &amp; Fotoğraf Seçici
AquaRoute kamera, konum veya rehber izinleri talep etmez. Kapı askısı PDF'lerine önce/sonra fotoğrafları eklerken veya test çubuğu analizi yaparken güvenli Android Sistem Fotoğraf Seçicisi kullanılır.

## 3. İsteğe Bağlı Bulut Senkronizasyonu &amp; Yapay Zeka (Pro)
- **Google ile Giriş &amp; Firestore Senkronizasyonu:** Google Credential Manager ile giriş yapmayı seçerseniz, verileriniz kiracı izole bir Firestore veritabanında (`aqua-route`) saklanır. İstediğiniz zaman çıkış yapabilirsiniz.
- **Yapay Zeka Test Teşhisi:** Seçilen fotoğraflar ve semptomlar, yalnızca su değerleri ve iyileştirme adımları üretmek üzere Firebase AI Logic (`gemini-2.5-flash`) aracılığıyla gönderilir.

## 4. Google Play Billing
Uygulama içi abonelikler ve ömür boyu kilit açma işlemleri Google Play Billing tarafından güvenli bir şekilde işlenir. Northfield Software LTD ödeme kartı bilgilerini toplamaz veya saklamaz.

## 5. Veri Dışa Aktarma &amp; İletişim
Rotanızı ve kimya kayıtlarınızı istediğiniz zaman CSV veya JSON olarak dışa aktarabilir ya da silebilirsiniz. Gizlilik sorularınız için **support@northfieldsoftware.co.uk** adresine e-posta gönderin.
