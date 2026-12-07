package com.erkamyazilim.guvenliktarayicidesktop.analyzer

data class PermissionInfo(
    val name: String,
    val displayName: String,
    val reason: String,
    val isDangerous: Boolean
)

object PermissionCatalog {
    private val known: Map<String, Pair<String, String>> = mapOf(
        "android.permission.CAMERA" to ("Kamera" to "Fotoğraf veya video çekebilir."),
        "android.permission.RECORD_AUDIO" to ("Mikrofon" to "Ses kaydı yapabilir."),
        "android.permission.ACCESS_FINE_LOCATION" to ("Hassas Konum" to "Tam konumunuzu öğrenebilir."),
        "android.permission.ACCESS_COARSE_LOCATION" to ("Yaklaşık Konum" to "Yaklaşık konumunuzu öğrenebilir."),
        "android.permission.READ_CONTACTS" to ("Rehberi Okuma" to "Kişi listenize erişebilir."),
        "android.permission.WRITE_CONTACTS" to ("Rehbere Yazma" to "Kişi listenizi değiştirebilir."),
        "android.permission.READ_SMS" to ("SMS Okuma" to "Mesajlarınızı okuyabilir."),
        "android.permission.SEND_SMS" to ("SMS Gönderme" to "Sizin adınıza mesaj gönderebilir."),
        "android.permission.RECEIVE_SMS" to ("SMS Alma" to "Gelen mesajlarınızı görebilir."),
        "android.permission.READ_CALL_LOG" to ("Arama Geçmişi Okuma" to "Arama geçmişinize erişebilir."),
        "android.permission.WRITE_CALL_LOG" to ("Arama Geçmişi Yazma" to "Arama geçmişinizi değiştirebilir."),
        "android.permission.CALL_PHONE" to ("Arama Yapma" to "Sizin adınıza arama başlatabilir."),
        "android.permission.READ_EXTERNAL_STORAGE" to ("Depolamayı Okuma" to "Cihazınızdaki dosyalara erişebilir."),
        "android.permission.WRITE_EXTERNAL_STORAGE" to ("Depolamaya Yazma" to "Cihazınızdaki dosyaları değiştirebilir."),
        "android.permission.SYSTEM_ALERT_WINDOW" to ("Üzerine Çizme" to "Diğer uygulamaların üzerinde pencere gösterebilir."),
        "android.permission.BIND_ACCESSIBILITY_SERVICE" to ("Erişilebilirlik Servisi" to "Ekrandaki her şeyi okuyup işlem yapabilir, yüksek yetki gerektirir."),
        "android.permission.READ_PHONE_STATE" to ("Telefon Durumu" to "Cihaz kimliği ve telefon durumunu okuyabilir."),
        "android.permission.GET_ACCOUNTS" to ("Hesapları Görme" to "Cihazdaki hesap listesine erişebilir."),
        "android.permission.BLUETOOTH_CONNECT" to ("Bluetooth Bağlantısı" to "Eşleştirilmiş Bluetooth cihazlarıyla bağlantı kurabilir.")
    )

    private val dangerousKeywords = listOf(
        "CAMERA", "RECORD_AUDIO", "LOCATION", "CONTACTS", "SMS", "CALL_LOG",
        "CALL_PHONE", "STORAGE", "SYSTEM_ALERT_WINDOW", "ACCESSIBILITY_SERVICE",
        "PHONE_STATE", "ACCOUNTS"
    )

    fun describe(permissionName: String): PermissionInfo {
        val known = known[permissionName]
        if (known != null) {
            return PermissionInfo(
                name = permissionName,
                displayName = known.first,
                reason = known.second,
                isDangerous = true
            )
        }

        val shortName = permissionName.substringAfterLast('.')
        val readable = shortName
            .replace('_', ' ')
            .lowercase()
            .replaceFirstChar { it.uppercase() }

        val isDangerous = dangerousKeywords.any { shortName.contains(it) }

        return PermissionInfo(
            name = permissionName,
            displayName = readable,
            reason = "Bu izin kataloğumuzda tanımlı değil.",
            isDangerous = isDangerous
        )
    }
}
