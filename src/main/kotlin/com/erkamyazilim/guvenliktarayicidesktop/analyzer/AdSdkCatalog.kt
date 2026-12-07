package com.erkamyazilim.guvenliktarayicidesktop.analyzer

enum class SdkCategory {
    REKLAM,
    ANALITIK
}

data class SdkSignature(
    val packagePath: String,
    val displayName: String,
    val category: SdkCategory,
    val dataCollected: String,
    val serverHost: String
)

object AdSdkCatalog {
    val knownSdks: List<SdkSignature> = listOf(
        SdkSignature(
            packagePath = "com/google/android/gms/ads",
            displayName = "AdMob",
            category = SdkCategory.REKLAM,
            dataCollected = "Reklam kimliği ve etkileşim verisi",
            serverHost = "googleads.g.doubleclick.net"
        ),
        SdkSignature(
            packagePath = "com/facebook/ads",
            displayName = "Meta Audience Network",
            category = SdkCategory.REKLAM,
            dataCollected = "Cihaz ve reklam etkileşim verisi",
            serverHost = "graph.facebook.com"
        ),
        SdkSignature(
            packagePath = "com/unity3d/ads",
            displayName = "Unity Ads",
            category = SdkCategory.REKLAM,
            dataCollected = "Reklam gösterim ve tıklama verisi",
            serverHost = "unityads.unity3d.com"
        ),
        SdkSignature(
            packagePath = "com/applovin/sdk",
            displayName = "AppLovin",
            category = SdkCategory.REKLAM,
            dataCollected = "Reklam etkileşim ve cihaz verisi",
            serverHost = "a.applovin.com"
        ),
        SdkSignature(
            packagePath = "com/mopub/mobileads",
            displayName = "MoPub",
            category = SdkCategory.REKLAM,
            dataCollected = "Reklam gösterim verisi",
            serverHost = "ads.mopub.com"
        ),
        SdkSignature(
            packagePath = "com/ironsource/mediationsdk",
            displayName = "ironSource",
            category = SdkCategory.REKLAM,
            dataCollected = "Reklam etkileşim verisi",
            serverHost = "supersonicads.com"
        ),
        SdkSignature(
            packagePath = "com/chartboost/sdk",
            displayName = "Chartboost",
            category = SdkCategory.REKLAM,
            dataCollected = "Reklam gösterim verisi",
            serverHost = "live.chartboost.com"
        ),
        SdkSignature(
            packagePath = "com/vungle/warren",
            displayName = "Vungle",
            category = SdkCategory.REKLAM,
            dataCollected = "Video reklam etkileşim verisi",
            serverHost = "events.vungle.com"
        ),
        SdkSignature(
            packagePath = "com/adcolony/sdk",
            displayName = "AdColony",
            category = SdkCategory.REKLAM,
            dataCollected = "Reklam gösterim verisi",
            serverHost = "ads30.adcolony.com"
        ),
        SdkSignature(
            packagePath = "com/startapp/sdk",
            displayName = "StartApp",
            category = SdkCategory.REKLAM,
            dataCollected = "Konum ve cihaz verisi",
            serverHost = "www.startappexchange.com"
        ),
        SdkSignature(
            packagePath = "com/inmobi/ads",
            displayName = "InMobi",
            category = SdkCategory.REKLAM,
            dataCollected = "Reklam etkileşim verisi",
            serverHost = "api.w.inmobi.com"
        ),
        SdkSignature(
            packagePath = "com/google/firebase/analytics",
            displayName = "Firebase Analytics",
            category = SdkCategory.ANALITIK,
            dataCollected = "Kullanım ve olay verisi",
            serverHost = "firebase-settings.crashlytics.com"
        ),
        SdkSignature(
            packagePath = "com/google/firebase/crashlytics",
            displayName = "Firebase Crashlytics",
            category = SdkCategory.ANALITIK,
            dataCollected = "Çökme ve tanılama verisi",
            serverHost = "firebase-settings.crashlytics.com"
        )
    )
}
