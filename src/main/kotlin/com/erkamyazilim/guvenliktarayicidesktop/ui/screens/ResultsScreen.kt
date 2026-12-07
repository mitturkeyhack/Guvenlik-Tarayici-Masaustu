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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erkamyazilim.guvenliktarayicidesktop.analyzer.Verdict
import com.erkamyazilim.guvenliktarayicidesktop.data.ScanRecord
import com.erkamyazilim.guvenliktarayicidesktop.ui.components.Sidebar
import com.erkamyazilim.guvenliktarayicidesktop.ui.components.SidebarDivider
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.AccentTeal
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.AccentTealSoft
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.BackgroundDark
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.BorderDark
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.DangerRed
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.DangerRedSoft
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.SurfaceDark
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.TextPrimary
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.TextSecondary
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.TextTertiary
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.WarningAmber
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.WarningAmberSoft

@Composable
fun ResultsScreen(
    record: ScanRecord?,
    onBack: () -> Unit,
    onOpenReport: () -> Unit
) {
    Row(Modifier.fillMaxSize().background(BackgroundDark)) {
        Sidebar()
        SidebarDivider()
        if (record == null) {
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                Text("Tarama bulunamadı.", color = TextSecondary)
            }
        } else {
            val findings = record.findings
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 56.dp, vertical = 48.dp)
            ) {
                Column(Modifier.widthIn(max = 960.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Geri", tint = TextPrimary)
                        }
                        Spacer(Modifier.width(6.dp))
                        Column {
                            Text("Tarama Sonucu", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(findings.fileName, color = TextSecondary, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(32.dp))

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Column(Modifier.weight(1f)) {
                            VerdictCard(findings.verdict)
                            Spacer(Modifier.height(20.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                                StatTile("Zararlı Kod", "0", Modifier.weight(1f))
                                StatTile(
                                    "Reklam SDK",
                                    findings.adSdkCount.toString(),
                                    Modifier.weight(1f),
                                    highlight = findings.adSdkCount > 0
                                )
                                StatTile(
                                    "Riskli İzin",
                                    findings.dangerousPermissionCount.toString(),
                                    Modifier.weight(1f),
                                    highlight = findings.dangerousPermissionCount > 0
                                )
                            }
                            Spacer(Modifier.height(20.dp))
                            Button(
                                onClick = onOpenReport,
                                colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = BackgroundDark),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Text("Detaylı Raporu Gör", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                        Column(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, BorderDark, RoundedCornerShape(16.dp))
                                .background(SurfaceDark)
                        ) {
                            SummaryRow(
                                title = "Reklam / Analitik SDK",
                                subtitle = if (findings.detectedSdks.isEmpty()) "SDK bulunamadı" else findings.detectedSdks.joinToString(", ") { it.displayName },
                                onClick = onOpenReport
                            )
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF161F24)))
                            SummaryRow(
                                title = "Hassas İzinler",
                                subtitle = if (findings.dangerousPermissionCount == 0) "Hassas izin bulunamadı" else "${findings.dangerousPermissionCount} hassas izin",
                                onClick = onOpenReport
                            )
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF161F24)))
                            SummaryRow(
                                title = "İmza ve Bütünlük",
                                subtitle = if (findings.hasValidSignature) "İmza geçerli" else "İmza doğrulanamadı",
                                onClick = onOpenReport
                            )
                        }
                    }

                    if (findings.manifestInfoLimited) {
                        Spacer(Modifier.height(20.dp))
                        Text(
                            "AAB dosyaları için manifest bilgisi sınırlıdır; yalnızca imza ve reklam SDK kontrolü yapılabilir.",
                            color = TextTertiary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

private data class VerdictStyle(val bg: Color, val border: Color, val fg: Color, val label: String, val desc: String)

@Composable
private fun VerdictCard(verdict: Verdict) {
    val style = when (verdict) {
        Verdict.GUVENLI -> VerdictStyle(AccentTealSoft, AccentTeal, AccentTeal, "GÜVENLİ", "Bu uygulamada önemli bir risk bulunamadı.")
        Verdict.DIKKAT -> VerdictStyle(WarningAmberSoft, WarningAmber, WarningAmber, "DİKKAT", "Bu uygulamada reklam SDK'ları ve bazı hassas izinler bulundu.")
        Verdict.TEHLIKELI -> VerdictStyle(DangerRedSoft, DangerRed, DangerRed, "TEHLİKELİ", "Bu uygulamada ciddi güvenlik riskleri tespit edildi.")
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, style.border.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            .background(style.bg)
            .padding(28.dp)
    ) {
        Box(
            Modifier.size(56.dp).clip(CircleShape).background(style.fg.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = style.fg, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(style.label, color = style.fg, fontSize = 22.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(6.dp))
        Text(style.desc, color = style.fg.copy(alpha = 0.85f), fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier, highlight: Boolean = false) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, BorderDark, RoundedCornerShape(14.dp))
            .background(SurfaceDark)
            .padding(16.dp)
    ) {
        Text(value, color = if (highlight) WarningAmber else TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(2.dp))
        Text(label, color = TextSecondary, fontSize = 12.sp)
    }
}

@Composable
private fun SummaryRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(16.dp))
    }
}
