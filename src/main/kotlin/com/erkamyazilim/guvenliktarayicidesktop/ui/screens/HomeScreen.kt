package com.erkamyazilim.guvenliktarayicidesktop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erkamyazilim.guvenliktarayicidesktop.data.ScanRecord
import com.erkamyazilim.guvenliktarayicidesktop.ui.components.Sidebar
import com.erkamyazilim.guvenliktarayicidesktop.ui.components.SidebarDivider
import com.erkamyazilim.guvenliktarayicidesktop.ui.components.VerdictBadge
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.AccentTeal
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.AccentTealSoft
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.BackgroundDark
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.BorderDark
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.BorderDarkStrong
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.SurfaceDark
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.TextPrimary
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.TextSecondary
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.TextTertiary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    history: List<ScanRecord>,
    onPickFile: () -> Unit,
    onOpenRecord: (Long) -> Unit
) {
    Row(Modifier.fillMaxSize().background(BackgroundDark)) {
        Sidebar()
        SidebarDivider()
        Column(
            Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 56.dp, vertical = 48.dp)
        ) {
            Column(Modifier.widthIn(max = 960.dp)) {
                Text("APK Güvenlik Tarayıcı", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Kendi Android uygulamalarını tara, reklam SDK'larını gör, güçlendirme önerileri al.",
                    color = TextSecondary,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(36.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.5.dp, BorderDarkStrong, RoundedCornerShape(18.dp))
                        .background(Color(0xFF0E1419))
                        .clickable { onPickFile() }
                        .padding(vertical = 56.dp, horizontal = 24.dp)
                ) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(CircleShape).background(AccentTealSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Upload, contentDescription = null, tint = AccentTeal, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("APK veya AAB dosyasını buraya sürükle", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("veya bilgisayarından seçmek için tıkla", color = TextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onPickFile,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = BackgroundDark),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Dosya Seç", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(40.dp))

                Text("SON TARAMALAR", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))

                if (history.isEmpty()) {
                    Text("Henüz tarama yapılmadı.", color = TextTertiary, fontSize = 13.sp)
                } else {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, BorderDark, RoundedCornerShape(14.dp))
                            .background(SurfaceDark)
                    ) {
                        history.forEachIndexed { index, record ->
                            ScanRow(record = record, onClick = { onOpenRecord(record.id) })
                            if (index != history.lastIndex) {
                                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF161F24)))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScanRow(record: ScanRecord, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Icon(Icons.Filled.Description, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            record.findings.fileName,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            modifier = Modifier.weight(2.2f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(formatDate(record.scannedAtEpochMillis), color = TextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1.3f))
        Text("${record.findings.adSdkCount} SDK bulundu", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1.2f))
        VerdictBadge(record.findings.verdict, modifier = Modifier.weight(1f))
    }
}

private fun formatDate(epochMillis: Long): String {
    val formatter = SimpleDateFormat("d MMMM, HH:mm", Locale("tr"))
    return formatter.format(Date(epochMillis))
}
