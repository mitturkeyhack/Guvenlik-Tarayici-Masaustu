package com.erkamyazilim.guvenliktarayicidesktop.analyzer

import kotlin.test.Test
import kotlin.test.assertEquals

class VerdictCalculatorTest {

    private fun baseFindings(
        permissions: List<String> = emptyList(),
        isDebuggable: Boolean = false,
        allowsBackup: Boolean = false,
        hasValidSignature: Boolean = true,
        detectedSdks: List<DetectedSdk> = emptyList()
    ): ScanFindings = ScanFindings(
        fileName = "test.apk",
        isAab = false,
        appLabel = "Test",
        packageName = "com.example.test",
        versionName = "1.0",
        detectedSdks = detectedSdks,
        permissions = permissions,
        isDebuggable = isDebuggable,
        allowsBackup = allowsBackup,
        hasValidSignature = hasValidSignature,
        signatureDigestSha256 = null,
        fileSha256 = "abc123",
        fileSizeBytes = 1024L,
        manifestInfoLimited = false
    )

    private fun adSdk(index: Int): DetectedSdk = DetectedSdk(
        packagePath = "com/example/ads$index",
        displayName = "Ad SDK $index",
        category = SdkCategory.REKLAM,
        dataCollected = "test",
        serverHost = "ads$index.example.com"
    )

    @Test
    fun `risksiz bulgular guvenli dondurur`() {
        val findings = baseFindings()
        assertEquals(Verdict.GUVENLI, VerdictCalculator.calculate(findings))
    }

    @Test
    fun `sadece debuggable dikkat dondurur`() {
        val findings = baseFindings(isDebuggable = true)
        assertEquals(Verdict.DIKKAT, VerdictCalculator.calculate(findings))
    }

    @Test
    fun `sadece allowBackup dikkat dondurur`() {
        val findings = baseFindings(allowsBackup = true)
        assertEquals(Verdict.DIKKAT, VerdictCalculator.calculate(findings))
    }

    @Test
    fun `iki veya daha fazla reklam sdk dikkat dondurur`() {
        val findings = baseFindings(detectedSdks = listOf(adSdk(1), adSdk(2)))
        assertEquals(Verdict.DIKKAT, VerdictCalculator.calculate(findings))
    }

    @Test
    fun `gecersiz imza tehlikeli dondurur`() {
        val findings = baseFindings(hasValidSignature = false)
        assertEquals(Verdict.TEHLIKELI, VerdictCalculator.calculate(findings))
    }

    @Test
    fun `overlay ve erisilebilirlik kombinasyonu tehlikeli dondurur`() {
        val findings = baseFindings(
            permissions = listOf(
                "android.permission.SYSTEM_ALERT_WINDOW",
                "android.permission.BIND_ACCESSIBILITY_SERVICE"
            )
        )
        assertEquals(Verdict.TEHLIKELI, VerdictCalculator.calculate(findings))
    }

    @Test
    fun `sms ve rehber kombinasyonu tehlikeli dondurur`() {
        val findings = baseFindings(
            permissions = listOf(
                "android.permission.READ_SMS",
                "android.permission.READ_CONTACTS"
            )
        )
        assertEquals(Verdict.TEHLIKELI, VerdictCalculator.calculate(findings))
    }

    @Test
    fun `uc veya daha fazla tehlikeli izin dikkat dondurur`() {
        val findings = baseFindings(
            permissions = listOf(
                "android.permission.CAMERA",
                "android.permission.RECORD_AUDIO",
                "android.permission.ACCESS_FINE_LOCATION"
            )
        )
        assertEquals(Verdict.DIKKAT, VerdictCalculator.calculate(findings))
    }
}
