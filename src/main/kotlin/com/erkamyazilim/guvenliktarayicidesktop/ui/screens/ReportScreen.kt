package com.erkamyazilim.guvenliktarayicidesktop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erkamyazilim.guvenliktarayicidesktop.analyzer.DetectedSdk
import com.erkamyazilim.guvenliktarayicidesktop.analyzer.PermissionCatalog
import com.erkamyazilim.guvenliktarayicidesktop.analyzer.PermissionInfo
import com.erkamyazilim.guvenliktarayicidesktop.analyzer.ScanFindings
import com.erkamyazilim.guvenliktarayicidesktop.analyzer.SdkCategory
import com.erkamyazilim.guvenliktarayicidesktop.data.ScanRecord
import com.erkamyazilim.guvenliktarayicidesktop.ui.components.Sidebar
import com.erkamyazilim.guvenliktarayicidesktop.ui.components.SidebarDivider
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.AccentTeal
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.AccentTealSoft
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.BackgroundDark
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.BorderDark
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.SurfaceDark
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.SurfaceDarkAlt
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.TextPrimary
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.TextSecondary
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.TextTertiary

private enum class ReportTab { REKLAM_SDK, IZINLER, ONERILER }

@Composable
fun ReportScreen(record: ScanRecord?, onBack: () -> Unit) {
    Row(Modifier.fillMaxSize().background(BackgroundDark)) {
        Sidebar()
        SidebarDivider()
        if (record == null) {
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                Text("Tarama bulunamadı.", color = TextSecondary)
            }
        } else {
            val findings = record.findings
            var tab by remember { mutableStateOf(ReportTab.REKLAM_SDK) }

            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 56.dp, vertical = 48.dp)
            ) {
                Column(Modifier.widthIn(max = 980.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Geri", tint = TextPrimary)
                        }
                        Spacer(Modifier.width(6.dp))
                        Column {
                            Text("Detaylı Rapor", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(findings.fileName, color = TextSecondary, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(32.dp))

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                        Column(Modifier.width(200.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            ReportTabItem("Reklam SDK", tab == ReportTab.REKLAM_SDK) { tab = ReportTab.REKLAM_SDK }
                            ReportTabItem("İzinler", tab == ReportTab.IZINLER) { tab = ReportTab.IZINLER }
                            ReportTabItem("Öneriler", tab == ReportTab.ONERILER) { tab = ReportTab.ONERILER }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            when (tab) {
                                ReportTab.REKLAM_SDK -> {
                                    if (findings.detectedSdks.isEmpty()) {
                                        EmptyNote("Herhangi bir reklam veya analitik SDK bulunamadı.")
                                    } else {
                                        findings.detectedSdks.forEach { sdk -> SdkCard(sdk) }
                                    }
                                }
                                ReportTab.IZINLER -> {
                                    val dangerous = findings.permissions
                                        .map { PermissionCatalog.describe(it) }
                                        .filter { it.isDangerous }
                                    if (dangerous.isEmpty()) {
                                        EmptyNote("Hassas izin bulunamadı.")
                                    } else {
                                        dangerous.forEach { perm -> PermissionCard(perm) }
                                    }
                                }
                                ReportTab.ONERILER -> {
                                    // Öneriler kartı aşağıda her zaman gösteriliyor.
                                }
                            }

                            if (tab != ReportTab.ONERILER) {
                                Spacer(Modifier.height(4.dp))
                            }
                            RecommendationCard(findings)

                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = onBack,
                                colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = BackgroundDark),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Text("Sonuçlara Dön", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportTabItem(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) AccentTealSoft else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 11.dp)
    ) {
        Text(label, color = if (active) AccentTeal else TextSecondary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
private fun SdkCard(sdk: DetectedSdk) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, BorderDark, RoundedCornerShape(14.dp))
            .background(SurfaceDark)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(AccentTealSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(sdk.displayName.first().toString(), color = AccentTeal, fontWeight = FontWeight.Black, fontSize = 15.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(sdk.displayName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(sdk.packagePath.replace('/', '.'), color = TextSecondary, fontSize = 12.sp)
            }
            Box(
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .border(1.dp, BorderDark, RoundedCornerShape(999.dp))
                    .background(SurfaceDarkAlt)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    if (sdk.category == SdkCategory.REKLAM) "REKLAM" else "ANALİTİK",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderDark))
        Spacer(Modifier.height(14.dp))
        Text("${sdk.dataCollected}. Veriler ${sdk.serverHost} sunucusuna gönderilir.", color = TextSecondary, fontSize = 13.sp)
    }
}

@Composable
private fun PermissionCard(permission: PermissionInfo) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, BorderDark, RoundedCornerShape(14.dp))
            .background(SurfaceDark)
            .padding(18.dp)
    ) {
        Text(permission.displayName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(Modifier.height(4.dp))
        Text(permission.reason, color = TextSecondary, fontSize = 13.sp)
    }
}

@Composable
private fun EmptyNote(text: String) {
    Text(text, color = TextTertiary, fontSize = 13.sp)
}

@Composable
private fun RecommendationCard(findings: ScanFindings) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, AccentTeal.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .background(AccentTeal.copy(alpha = 0.06f))
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Shield, contentDescription = null, tint = AccentTeal, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text("Önerilen sağlamlaştırma", color = AccentTeal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(Modifier.height(8.dp))
        val tips = buildList {
            if (findings.adSdkCount > 0) {
                add("Reklam kontrolünü sunucu tarafına taşımak, istemci tarafı değişiklikleri etkisiz kılar.")
            }
            if (findings.isDebuggable) {
                add("Yayın (release) sürümde android:debuggable özelliğini kapatın.")
            }
            if (findings.allowsBackup) {
                add("android:allowBackup değerini false yaparak uygulama verisinin adb backup ile dışarı alınmasını engelleyin.")
            }
            add("Kod gizleme (R8/ProGuard) ve Play Integrity API eklemek, kodun sökülüp değiştirilmesini zorlaştırır.")
        }
        tips.forEach { tip ->
            Text("•  $tip", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
