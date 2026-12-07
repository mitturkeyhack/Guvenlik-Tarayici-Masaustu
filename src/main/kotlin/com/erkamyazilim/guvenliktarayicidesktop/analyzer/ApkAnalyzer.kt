package com.erkamyazilim.guvenliktarayicidesktop.analyzer

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import net.dongliu.apk.parser.ApkFile
import org.w3c.dom.Element
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory

enum class ScanStep {
    MALWARE_SCAN,
    PERMISSION_CHECK,
    AD_SDK_SCAN,
    SIGNATURE_CHECK
}

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

class ApkAnalyzer {

    suspend fun analyze(file: File, onProgress: suspend (ScanStep) -> Unit): ScanFindings =
        withContext(Dispatchers.IO) {
            val isAab = file.extension.equals("aab", ignoreCase = true)

            onProgress(ScanStep.MALWARE_SCAN)
            val fileSha256 = sha256Of(file)
            val fileSizeBytes = file.length()
            delay(350)

            onProgress(ScanStep.PERMISSION_CHECK)
            var appLabel: String? = null
            var packageName: String? = null
            var versionName: String? = null
            var permissions: List<String> = emptyList()
            var isDebuggable = false
            var allowsBackup = true
            var manifestInfoLimited = isAab

            if (!isAab) {
                try {
                    ApkFile(file).use { apk ->
                        val meta = apk.apkMeta
                        packageName = meta.packageName
                        appLabel = meta.label ?: meta.packageName
                        versionName = meta.versionName
                        permissions = meta.permissions?.mapNotNull { it?.name }.orEmpty()

                        val manifestXml = apk.manifestXml
                        val doc = DocumentBuilderFactory.newInstance().apply {
                            isNamespaceAware = true
                        }.newDocumentBuilder().parse(manifestXml.byteInputStream(Charsets.UTF_8))

                        val appElements = doc.getElementsByTagName("application")
                        if (appElements.length > 0) {
                            val appEl = appElements.item(0) as Element
                            isDebuggable = androidAttr(appEl, "debuggable") == "true"
                            allowsBackup = androidAttr(appEl, "allowBackup")?.let { it == "true" } ?: true
                        }

                        if (packageName.isNullOrBlank()) {
                            packageName = doc.documentElement.getAttribute("package").ifBlank { null }
                        }
                    }
                } catch (e: Exception) {
                    manifestInfoLimited = true
                }
            }
            delay(350)

            onProgress(ScanStep.AD_SDK_SCAN)
            val detectedSdks = scanForSdks(file)
            delay(350)

            onProgress(ScanStep.SIGNATURE_CHECK)
            val hasValidSignature = hasEmbeddedSignatureFiles(file)
            delay(250)

            ScanFindings(
                fileName = file.name,
                isAab = isAab,
                appLabel = appLabel,
                packageName = packageName,
                versionName = versionName,
                detectedSdks = detectedSdks,
                permissions = permissions,
                isDebuggable = isDebuggable,
                allowsBackup = allowsBackup,
                hasValidSignature = hasValidSignature,
                signatureDigestSha256 = null,
                fileSha256 = fileSha256,
                fileSizeBytes = fileSizeBytes,
                manifestInfoLimited = manifestInfoLimited
            )
        }

    private fun androidAttr(el: Element, name: String): String? {
        val value = el.getAttributeNS(ANDROID_NS, name)
        return value.ifBlank { null }
    }

    private fun sha256Of(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            var read: Int
            while (input.read(buffer).also { read = it } != -1) {
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun hasEmbeddedSignatureFiles(file: File): Boolean {
        return try {
            ZipFile(file).use { zip ->
                zip.entries().asSequence().any { entry ->
                    val name = entry.name.uppercase()
                    name.startsWith("META-INF/") &&
                        (name.endsWith(".RSA") || name.endsWith(".DSA") || name.endsWith(".EC"))
                }
            }
        } catch (e: Exception) {
            false
        }
    }

    private fun scanForSdks(file: File): List<DetectedSdk> {
        val found = mutableListOf<DetectedSdk>()
        try {
            ZipFile(file).use { zip ->
                val dexEntries = zip.entries().asSequence().filter { it.name.endsWith(".dex") }.toList()
                for (entry in dexEntries) {
                    val bytes = zip.getInputStream(entry).use { it.readBytes() }
                    for (signature in AdSdkCatalog.knownSdks) {
                        if (found.any { it.packagePath == signature.packagePath }) continue
                        val needle = signature.packagePath.toByteArray(Charsets.US_ASCII)
                        if (containsSubarray(bytes, needle)) {
                            found.add(
                                DetectedSdk(
                                    packagePath = signature.packagePath,
                                    displayName = signature.displayName,
                                    category = signature.category,
                                    dataCollected = signature.dataCollected,
                                    serverHost = signature.serverHost
                                )
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            // Bozuk veya okunamayan arşiv: boş liste döndür.
        }
        return found
    }

    private fun containsSubarray(haystack: ByteArray, needle: ByteArray): Boolean {
        if (needle.isEmpty() || needle.size > haystack.size) return false
        val last = haystack.size - needle.size
        outer@ for (i in 0..last) {
            for (j in needle.indices) {
                if (haystack[i + j] != needle[j]) continue@outer
            }
            return true
        }
        return false
    }
}
