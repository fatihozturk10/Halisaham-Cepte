# Veritabanı Normalizasyon Raporu

Bu belge, Halısaha Rezervasyon Sistemi veritabanının normalizasyon süreçlerini açıklar.

## Başlangıç: Normalleştirilmemiş Form (UNF)
Diyelim ki tüm verileri tek bir "evrensel" tabloda veya formda tutuyoruz.
`RezervasyonFormu(KullanıcıAdı, KullanıcıEmail, SahaAdı, SahaAdresi, SahaÜcreti, Tarih, Saat, Fiyat)`

Bu yapıda veri tekrarı çok fazladır. Her rezervasyonda saha adresi ve kullanıcı emaili tekrar eder. Güncelleme anomalileri oluşur (Saha ücreti değişirse tüm geçmiş rezervasyon satırlarını güncellemek gerekir mi?).

## Birinci Normal Form (1NF)
**Kural**: Tekrarlayan gruplar olmamalı, her hücrede tek bir değer olmalı (Atomiklik), her satır eşsiz olmalı (PK).

Tabloyu mantıksal sütunlara böleriz ve her satıra bir ID veririz.
`Rezervasyon(id, kullanici_adi, kullanici_email, saha_adi, saha_adresi, saha_ucreti, tarih, saat)`

Hala veri tekrarı var (kullanıcı ve saha bilgileri tekrar ediyor).

## İkinci Normal Form (2NF)
**Kural**: 1NF şartları sağlanmalı + Kısmi bağımlılıklar (Partial Dependency) kaldırılmalı. Tablonun bir kısmı anahtarın sadece bir parçasına bağımlı olmamalı (Composite Key varsa). Bizim yapımızda `user_id` ve `facility_id` gibi referanslara gitmeliyiz.

Verileri konularına göre ayırıyoruz:
1. **Kullanıcılar**: `Users(id, username, email)` -> Artık kullanıcı emaili sadece kullanıcı ID'sine bağlı.
2. **Sahalar**: `Facilities(id, name, address, price)` -> Saha adresi sadece saha ID'sine bağlı.
3. **Rezervasyonlar**: `Reservations(id, user_id, facility_id, date, time)`

Burada rezervasyon tablosunda `saha_adresi` veya `kullanıcı_emaili` tutmuyoruz, sadece ID'lerini (Foreign Key) tutuyoruz.

## Üçüncü Normal Form (3NF)
**Kural**: 2NF şartları sağlanmalı + Geçişli bağımlılıklar (Transitive Dependency) kaldırılmalı. Anahtar olmayan bir sütun, anahtar olmayan başka bir sütuna bağımlı olmamalı.

Mevcut tasarımımız 2NF adımında zaten büyük ölçüde 3NF'e uygun hale geldi.
Ancak örneğin; `Rezervasyon` tablosunda `toplam_fiyat` tutuyorsak ve bu `saha_ucreti * saat` şeklinde hesaplanabiliyorsa, bunu veritabanında saklamak 3NF'e teknik olarak aykırı olabilir (türevi alınabilir veri). Ancak performans ve geçmişe dönük fiyat değişikliklerinden etkilenmemek (tarihçeli veri) için `total_price` kolonunu `reservations` tablosuna ekledik. Bu bilinçli bir denormalizasyon veya snapshot alma işlemidir.

Eğer `Facilities` tablosunda `Sehir` ve `PostaKodu` olsaydı ve `PostaKodu` -> `Sehir` bağımlılığı olsaydı, bunu ayırıp `Sehirler` tablosu yapmamız gerekirdi. Mevcut basit yapımızda:

**Sonuç 3NF Şeması:**

1. **Users**
   - `id` (PK)
   - `username`
   - `password`
   - `email`
   - `role`

2. **Facilities**
   - `id` (PK)
   - `name`
   - `address` (Tam adres olduğu için atomik kabul ettik)
   - `price_per_hour`

3. **Reservations**
   - `id` (PK)
   - `user_id` (FK -> Users.id)
   - `facility_id` (FK -> Facilities.id)
   - `reservation_date`
   - `start_time`
   - `end_time`
   - `total_price` (İşlem anındaki fiyat)
   
Bu yapı veri bütünlüğünü sağlar, tekrarı önler ve 3NF standartlarına uygundur.
