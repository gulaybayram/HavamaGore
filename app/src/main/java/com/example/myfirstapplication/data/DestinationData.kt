package com.example.myfirstapplication.data

import com.example.myfirstapplication.data.model.Destination

/**
 * Türkiye genelinde kaçamak noktaları. "Nereye kaçsam?" ekranı bunların içinden
 * kullanıcının konumuna yakın olanları seçer (bkz. EscapeAdvisor.candidates).
 */
object DestinationData {
    val all = listOf(
        // Marmara ve Trakya
        Destination("İstanbul", 41.01, 28.98, "Boğaz ve şehir hayatı"),
        Destination("Şile", 41.18, 29.61, "Karadeniz kıyısı, uzun plajlar"),
        Destination("Ağva", 41.14, 29.85, "İki dere arasında doğa"),
        Destination("Edirne", 41.68, 26.56, "Selimiye ve tava ciğer"),
        Destination("İğneada", 41.88, 27.99, "Longoz ormanları"),
        Destination("Şarköy", 40.61, 27.11, "Bağlar ve deniz"),
        Destination("Çanakkale", 40.15, 26.41, "Boğaz ve tarih"),
        Destination("Bandırma", 40.35, 27.97, "Marmara kıyısı"),
        Destination("Uludağ", 40.10, 29.12, "Kayak ve dağ havası", isSki = true),
        Destination("İznik", 40.43, 29.72, "Göl kıyısı, çini ve tarih"),
        Destination("Yalova", 40.65, 29.27, "Termal ve sahil"),
        Destination("Sapanca", 40.69, 30.27, "Göl ve doğa"),
        Destination("Kartepe", 40.62, 30.13, "Kayak ve orman", isSki = true),
        Destination("Abant Gölü", 40.61, 31.28, "Göl çevresinde yürüyüş"),
        Destination("Bolu", 40.74, 31.61, "Ormanlar ve göller"),
        Destination("Kartalkaya", 40.61, 31.75, "Kayak ve kar tatili", isSki = true),

        // Ege
        Destination("Ayvalık", 39.32, 26.69, "Ege kıyısı, zeytinyağı"),
        Destination("Assos", 39.49, 26.34, "Antik kent ve gün batımı"),
        Destination("İzmir", 38.42, 27.14, "Kordon ve deniz"),
        Destination("Çeşme", 38.32, 26.30, "Rüzgar sörfü ve koylar"),
        Destination("Şirince", 37.94, 27.43, "Taş evli tepe köyü"),
        Destination("Kuşadası", 37.86, 27.26, "Sahil ve Efes"),
        Destination("Bodrum", 37.04, 27.43, "Koylar ve marina"),
        Destination("Datça", 36.73, 27.69, "Badem ve sakin koylar"),
        Destination("Pamukkale", 37.92, 29.12, "Travertenler"),
        Destination("Kütahya", 39.42, 29.98, "Çini ve kaplıca"),
        Destination("Afyonkarahisar", 38.75, 30.54, "Termal ve lokum"),

        // Akdeniz
        Destination("Fethiye", 36.62, 29.12, "Ölüdeniz ve yamaç paraşütü"),
        Destination("Kaş", 36.20, 29.64, "Dalış ve antik tiyatro"),
        Destination("Antalya", 36.89, 30.71, "Kaleiçi ve sahil"),
        Destination("Side", 36.77, 31.39, "Antik liman"),
        Destination("Alanya", 36.54, 32.00, "Kale ve plajlar"),
        Destination("Eğirdir", 37.87, 30.85, "Göl ve elma bahçeleri"),
        Destination("Davraz", 37.77, 30.74, "Göl manzaralı kayak", isSki = true),
        Destination("Kızkalesi", 36.46, 34.15, "Kumsal ve deniz kalesi"),
        Destination("Adana", 37.00, 35.32, "Kebap ve Seyhan"),
        Destination("Antakya", 36.20, 36.16, "Mutfak ve tarih"),

        // İç Anadolu
        Destination("Eskişehir", 39.77, 30.52, "Porsuk ve sokak lezzetleri"),
        Destination("Ankara", 39.93, 32.86, "Anıtkabir ve müzeler"),
        Destination("Beypazarı", 40.17, 31.92, "Tarihi evler ve kurusu"),
        Destination("Tuz Gölü", 38.83, 33.33, "Uçsuz bucaksız beyazlık"),
        Destination("Konya", 37.87, 32.48, "Mevlana ve etli ekmek"),
        Destination("Kapadokya", 38.64, 34.83, "Peri bacaları ve balonlar"),
        Destination("Erciyes", 38.53, 35.47, "Volkanın yamacında kayak", isSki = true),
        Destination("Sivas", 39.75, 37.02, "Selçuklu yapıları"),

        // Karadeniz
        Destination("Safranbolu", 41.25, 32.69, "Osmanlı konakları"),
        Destination("Ilgaz", 41.06, 33.73, "Çam ormanında kayak", isSki = true),
        Destination("Amasra", 41.75, 32.39, "Karadeniz'in incisi"),
        Destination("Sinop", 42.03, 35.15, "Türkiye'nin en kuzeyi"),
        Destination("Amasya", 40.65, 35.83, "Yeşilırmak kıyısı evler"),
        Destination("Samsun", 41.29, 36.33, "Sahil ve Bandırma Vapuru"),
        Destination("Ordu", 40.98, 37.88, "Boztepe ve fındık bahçeleri"),
        Destination("Uzungöl", 40.62, 40.29, "Göl ve yayla"),
        Destination("Ayder", 40.95, 41.10, "Yayla ve kaplıca"),
        Destination("Artvin", 41.18, 41.82, "Vadiler ve şelaleler"),

        // Doğu ve Güneydoğu
        Destination("Erzurum", 39.90, 41.27, "Cağ kebabı ve tarihi yapılar"),
        Destination("Palandöken", 39.86, 41.28, "Uzun pistler ve toz kar", isSki = true),
        Destination("Sarıkamış", 40.31, 42.55, "Sarıçam ormanında kristal kar", isSki = true),
        Destination("Kars", 40.60, 43.10, "Ani harabeleri ve kaşar"),
        Destination("Van", 38.50, 43.38, "Göl ve serpme kahvaltı"),
        Destination("Malatya", 38.35, 38.31, "Kayısı ve Aslantepe"),
        Destination("Harput", 38.71, 39.25, "Kale ve vadi manzarası"),
        Destination("Nemrut Dağı", 37.98, 38.74, "Dev heykeller ve gün doğumu"),
        Destination("Gaziantep", 37.07, 37.38, "Baklava ve mozaikler"),
        Destination("Şanlıurfa", 37.16, 38.79, "Balıklıgöl ve Göbeklitepe"),
        Destination("Diyarbakır", 37.91, 40.24, "Surlar ve Hevsel Bahçeleri"),
        Destination("Mardin", 37.31, 40.73, "Taş evler ve ova manzarası")
    )
}
