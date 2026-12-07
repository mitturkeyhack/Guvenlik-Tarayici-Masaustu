package com.erkamyazilim.guvenliktarayicidesktop.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erkamyazilim.guvenliktarayicidesktop.analyzer.ScanStep
import com.erkamyazilim.guvenliktarayicidesktop.ui.components.Sidebar
import com.erkamyazilim.guvenliktarayicidesktop.ui.components.SidebarDivider
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.AccentTeal
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.AccentTealSoft
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.BackgroundDark
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.BorderDark
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.TextPrimary
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.TextSecondary
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.TextTertiary

private enum class StepState { DONE, ACTIVE, PENDING }

@Composable
fun ScanningScreen(fileName: String, currentStep: ScanStep) {
    Row(Modifier.fillMaxSize().background(BackgroundDark)) {
        Sidebar()
        SidebarDivider()
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 420.dp).padding(horizontal = 24.dp)
            ) {
                Text(fileName, color = TextTertiary, fontSize = 13.sp)
                Spacer(Modifier.height(28.dp))

                val infiniteTransition = rememberInfiniteTransition()
                val angle by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1100, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    )
                )
                ScanningRing(angle = angle)

                Spacer(Modifier.height(28.dp))
                Text("Dosya taranıyor", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Bu birkaç saniye sürebilir", color = TextSecondary, fontSize = 14.sp)
                Spacer(Modifier.height(32.dp))

                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    StepRow("Zararlı yazılım taraması", stepState(ScanStep.MALWARE_SCAN, currentStep))
                    StepRow("İzin listesi kontrolü", stepState(ScanStep.PERMISSION_CHECK, currentStep))
                    StepRow("Reklam SDK analizi", stepState(ScanStep.AD_SDK_SCAN, currentStep))
                    StepRow("İmza ve bütünlük kontrolü", stepState(ScanStep.SIGNATURE_CHECK, currentStep))
                }

                Spacer(Modifier.height(32.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(BorderDark)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(progressFor(currentStep))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .background(AccentTeal)
                    )
                }
            }
        }
    }
}

@Composable
private fun ScanningRing(angle: Float) {
    Canvas(modifier = Modifier.size(76.dp)) {
        val strokeWidth = 5.dp.toPx()
        drawArc(
            color = BorderDark,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            size = Size(size.width, size.height)
        )
        drawArc(
            color = AccentTeal,
            startAngle = angle,
            sweepAngle = 90f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            size = Size(size.width, size.height)
        )
    }
}

private fun stepState(step: ScanStep, current: ScanStep): StepState = when {
    step.ordinal < current.ordinal -> StepState.DONE
    step.ordinal == current.ordinal -> StepState.ACTIVE
    else -> StepState.PENDING
}

private fun progressFor(step: ScanStep): Float = (step.ordinal + 1) / 4f

@Composable
private fun StepRow(label: String, state: StepState) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        when (state) {
            StepState.DONE -> Box(
                Modifier.size(26.dp).clip(CircleShape).background(AccentTealSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = AccentTeal, modifier = Modifier.size(14.dp))
            }
            StepState.ACTIVE -> CircularProgressIndicator(
                color = AccentTeal,
                strokeWidth = 2.dp,
                modifier = Modifier.size(22.dp)
            )
            StepState.PENDING -> Box(Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(
            label,
            color = if (state == StepState.PENDING) TextTertiary else TextPrimary,
            fontWeight = if (state == StepState.ACTIVE) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = 15.sp
        )
    }
}
