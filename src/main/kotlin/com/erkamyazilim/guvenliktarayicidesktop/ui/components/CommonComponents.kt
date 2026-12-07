package com.erkamyazilim.guvenliktarayicidesktop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erkamyazilim.guvenliktarayicidesktop.analyzer.Verdict
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.AccentTeal
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.AccentTealSoft
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.DangerRed
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.DangerRedSoft
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.SurfaceDark
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.TextPrimary
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.TextQuaternary
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.TextSecondary
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.WarningAmber
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.WarningAmberSoft

@Composable
fun Sidebar(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .width(240.dp)
            .fillMaxHeight()
            .background(SurfaceDark)
            .padding(horizontal = 16.dp, vertical = 28.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp).padding(bottom = 28.dp)
        ) {
            Icon(Icons.Filled.Shield, contentDescription = null, tint = AccentTeal, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                "Güvenlik\nTarayıcı",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                lineHeight = 18.sp
            )
        }

        NavItem(icon = Icons.Filled.Search, label = "Tara", active = true)
        NavItem(icon = Icons.Filled.History, label = "Geçmiş", active = false)
        NavItem(icon = Icons.Filled.Settings, label = "Ayarlar", active = false)

        Spacer(Modifier.weight(1f))
        Text("Güvenlik Tarayıcı · v1.0.0", color = TextQuaternary, fontSize = 12.sp, modifier = Modifier.padding(8.dp))
    }
}

@Composable
private fun NavItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, active: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) AccentTealSoft else Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 11.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (active) AccentTeal else TextSecondary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, color = if (active) AccentTeal else TextSecondary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
fun SidebarDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(1.dp)
            .fillMaxHeight()
            .background(com.erkamyazilim.guvenliktarayicidesktop.ui.theme.BorderDark)
    )
}

@Composable
fun VerdictBadge(verdict: Verdict, modifier: Modifier = Modifier) {
    val bg: Color
    val fg: Color
    val label: String
    when (verdict) {
        Verdict.GUVENLI -> {
            bg = AccentTealSoft; fg = AccentTeal; label = "GÜVENLİ"
        }
        Verdict.DIKKAT -> {
            bg = WarningAmberSoft; fg = WarningAmber; label = "DİKKAT"
        }
        Verdict.TEHLIKELI -> {
            bg = DangerRedSoft; fg = DangerRed; label = "TEHLİKELİ"
        }
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(label, color = fg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}
