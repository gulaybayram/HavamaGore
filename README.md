# Havama Göre 🌤️

**Havayı göstermekle kalmayıp ona göre ne yapacağını öneren bir Android hava durumu uygulaması.**

Turkcell Kamp+ Mobil Uygulama Geliştirme Kampı'nda geliştirildi ve **4.lük** aldı. Kamptan sonra GPS, kar modu, çevrimdışı çalışma ve birim testleriyle geliştirilmeye devam edildi.

<!-- Ekran görüntülerini screenshots/ klasörüne koyunca burada görünür -->
| Ana sayfa | Şehir detayı | Nereye kaçsam? |
|---|---|---|
| ![Ana sayfa](screenshots/home.png) | ![Detay](screenshots/detail.png) | ![Kaçış](screenshots/escape.png) |

## Özellikler

- 📍 **Gerçek konum** — GPS ile bulunduğun ilin havası; izin verilmezse varsayılan şehir
- 🧭 **Nereye kaçsam?** — Türkiye genelinde 70+ noktadan, konumuna göre ulaşılabilir olanları hava durumuna göre puanlar; günübirlik (1-2 saat) ve hafta sonu (3-5 saat) seçenekleri, gerçek yönleriyle bir radar üzerinde
- ❄️ **Kar modu** — Kayak için puanlama: kar kalınlığı, taze kar, gökyüzü ve rüzgar. Kardan sonraki güneşli gün öne çıkar; yolda kar varsa uyarır
- 📅 **Gerçek hafta sonu tahmini** — Hafta sonu seçeneği cumartesi ve pazar tahminine bakar, iyi olan günü önerir
- 🕐 **Saatlik tahmin** — Önümüzdeki 24 saat; yağış ihtimali yüksek saatler vurgulu
- 📊 **7 günlük tahmin** — Gün adları, ikonlar ve haftanın ortak ölçeğinde sıcaklık çubukları
- 🎨 **Sıcaklığa göre renkler** — Kartlar dondurucu mordan sıcak kırmızıya renklenir
- 🎯 **Aktivite önerileri** — Havaya göre puanlanmış açık hava ve kapalı mekan önerileri
- 📡 **Çevrimdışı mod** — İnternet yokken son alınan veri, "Son güncelleme" bilgisiyle gösterilir
- ⭐ **Favori şehirler**, 🔄 aşağı çekip yenileme

## Kullanılan teknolojiler

| | |
|---|---|
| Dil | Kotlin |
| Arayüz | Jetpack Compose, Material 3, Canvas ile çizilmiş animasyonlu hava illüstrasyonları |
| Mimari | MVVM — ViewModel + StateFlow, Repository katmanı |
| Ağ | Retrofit + Gson, Kotlin Coroutines |
| Konum | Google Play Services Fused Location, Geocoder |
| Veri | [Open-Meteo](https://open-meteo.com) hava durumu ve şehir arama API'leri (anahtar gerektirmez) |
| Yerel kayıt | SharedPreferences (favoriler, çevrimdışı önbellek) |
| Test | JUnit 4 |

## Proje yapısı

```
app/src/main/java/com/gulay/havamagore/
├── data/
│   ├── local/        # Favoriler ve çevrimdışı önbellek
│   ├── location/     # GPS konumu ve il adı
│   ├── model/        # API veri sınıfları
│   ├── remote/       # Retrofit arayüzleri
│   └── repository/   # Veri kaynaklarını birleştiren katman
└── ui/
    ├── components/   # Kartlar, radar, saatlik şerit, illüstrasyonlar
    ├── screens/      # Ana sayfa, detay, arama, kaçış ekranları
    ├── util/         # Puanlama ve öneri mantığı (EscapeAdvisor, ActivityAdvisor…)
    └── viewmodel/
```

## "Nereye kaçsam?" nasıl çalışır?

1. Konumundan ulaşılabilecek yerler seçilir (yol mesafesi ≈ düz mesafe × 1,35, ortalama 80 km/s).
2. Her rota için **varış noktası** ve **yolun ortası** tek bir API isteğinde sorgulanır.
3. Seçilen moda göre 1-10 arası puan verilir:
   - **Güneş:** açık hava 10 puandan başlar; yağış ihtimali, sert rüzgar ve aşırı soğuk/sıcak puan düşürür
   - **Kar:** yerdeki kar kalınlığı başlangıç puanını belirler; taze kar ve açık hava artırır, yağmur, rüzgar ve eriyen kar azaltır
4. Bulunduğun yerin puanıyla karşılaştırılır: "Bursa bugün pek parlak değil, Sapanca 4 puan daha güzel ☀️"

## Çalıştırma

1. Depoyu klonla ve **Android Studio** ile aç
2. Gradle senkronizasyonunun bitmesini bekle
3. Bir emülatör ya da telefonda ▶ ile çalıştır (minSdk 24)

Emülatörde konumu denemek için: **Extended Controls → Location** üzerinden bir şehir seçip *Set Location*.

## Testler

Puanlama mantığı birim testleriyle doğrulanır (güneş/kar puanı, hafta sonu günlerinin bulunması, rota seçimi, hava kodları):

```
./gradlew test
```

ya da Android Studio'da `app/src/test` klasörüne sağ tıklayıp **Run Tests**.

## Veri kaynağı

Hava durumu verileri [Open-Meteo](https://open-meteo.com) tarafından [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) lisansıyla sağlanmaktadır.

---

Geliştiren: **Gülay** · [GitHub](https://github.com/gulaybayram)
