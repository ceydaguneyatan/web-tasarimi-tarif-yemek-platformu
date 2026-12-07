# Tarif Paylaşım ve Haftalık Yemek Planlama Platformu

**Öğrenci No:** 2221221008  
**Ders:** Web Tasarımı ve Programlama (BLM22441)

## Proje Özeti
Kullanıcıların tarif paylaşıp düzenleyebildiği, yorum ve puan verebildiği, tarifleri favorileyebildiği, haftalık yemek planı oluşturup buna bağlı otomatik alışveriş listesi üretebildiği hibrit web uygulamasıdır. Tarif malzemelerinin kalori ve makro besin değerleri **Spoonacular API** üzerinden otomatik hesaplanır.

## Mimari ve Teknoloji Yığını
* **Arka Uç:** Java 21, Spring Boot 3.5.16 (Web, Data JPA, Security, Validation, Thymeleaf)
* **Ön Uç (Hibrit):**
    * **Thymeleaf (SSR):** `/login`, `/register`, `/panel`, `/admin` (Yönetici Kategori & Tarif Yönetimi)
    * **React.js (SPA):** Vite, React Router, Axios, Bootstrap 5
* **Veritabanı:** MySQL 8.4 (10 ilişkisel tablo)
* **Harici API:** Spoonacular Food & Nutrition API (`RestClient` ile entegre)
* **Bulut Yayınlama:** AWS EC2 (Ubuntu + Nginx + MySQL + Systemd)

## Veritabanı Tabloları (10 Tablo)
1. `users` – Kullanıcı hesapları ve rolleri (`USER`, `ADMIN`)
2. `categories` – Tarif kategorileri
3. `recipes` – Tarifler ve hesaplanan toplam besin değerleri
4. `ingredients` – Malzemeler ve Spoonacular 100g makro önbelleği
5. `recipe_ingredients` – Tarif–Malzeme (M:N) miktar/birim ilişkisi
6. `reviews` – Yorum ve 1–5 puanlamalar
7. `favorites` – Kullanıcı favori tarifleri (M:N)
8. `meal_plans` – Haftalık yemek planı başlıkları
9. `meal_plan_items` – Plan içi gün ve öğün (`KAHVALTI`, `OGLE`, `AKSAM`, `ARA_OGUN`) kayıtları
10. `shopping_list_items` – Plandan otomatik üretilen ve manuel eklenen alışveriş kalemleri

## Lokal Kurulum
1. MySQL'de `tarif_platformu` veritabanını oluşturun (`utf8mb4_unicode_ci`).
2. `backend/src/main/resources/application-local.properties` dosyasına `spring.datasource.*` ve `spoonacular.api.key` bilgilerini ekleyin.
3. Backend'i çalıştırın: `cd backend && ./mvnw spring-boot:run`
4. Frontend'i çalıştırın: `cd frontend && npm install && npm run dev`

## Canlı Yayın (AWS)
* **Uygulama URL:** `http://EC2_IP_ADRESI` *(Yayın sonrası güncellenecek)*