package com.erkamyazilim.guvenliktarayicidesktop.analyzer

import kotlinx.serialization.Serializable

@Serializable
enum class Verdict {
    GUVENLI,
    DIKKAT,
    TEHLIKELI
}

@Serializable
data class DetectedSdk(
    val packagePath: String,
    val displayName: String,
    val category: SdkCategory,
    val dataCollected: String,
    val serverHost: String
)

@Serializable
data class ScanFindings(
    val fileName: String,
    val isAab: Boolean,
    val appLabel: String?,
    val packageName: String?,
    val versionName: String?,
    val detectedSdks: List<DetectedSdk>,
    val permissions: List<String>,
    val isDebuggable: Boolean,
    val allowsBackup: Boolean,
    val hasValidSignature: Boolean,
    val signatureDigestSha256: String?,
    val fileSha256: String,
    val fileSizeBytes: Long,
    val manifestInfoLimited: Boolean
) {
    val dangerousPermissionCount: Int
        get() = permissions.count { PermissionCatalog.describe(it).isDangerous }

    val adSdkCount: Int
        get() = detectedSdks.count { it.category == SdkCategory.REKLAM }

    val verdict: Verdict
        get() = VerdictCalculator.calculate(this)
}

object VerdictCalculator {
    fun calculate(findings: ScanFindings): Verdict {
        val hasOverlay = findings.permissions.any { it.endsWith("SYSTEM_ALERT_WINDOW") }
        val hasAccessibility = findings.permissions.any { it.endsWith("BIND_ACCESSIBILITY_SERVICE") }
        val hasSms = findings.permissions.any { it.contains("SMS") }
        val hasContacts = findings.permissions.any { it.endsWith("READ_CONTACTS") || it.endsWith("WRITE_CONTACTS") }

        if (!findings.hasValidSignature) return Verdict.TEHLIKELI
        if (hasOverlay && hasAccessibility) return Verdict.TEHLIKELI
        if (hasSms && hasContacts) return Verdict.TEHLIKELI

        if (findings.isDebuggable) return Verdict.DIKKAT
        if (findings.allowsBackup) return Verdict.DIKKAT
        if (findings.dangerousPermissionCount >= 3) return Verdict.DIKKAT
        if (findings.adSdkCount >= 2) return Verdict.DIKKAT

        return Verdict.GUVENLI
    }
}
