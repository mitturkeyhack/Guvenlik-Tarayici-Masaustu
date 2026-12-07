package com.erkamyazilim.guvenliktarayicidesktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.erkamyazilim.guvenliktarayicidesktop.analyzer.ApkAnalyzer
import com.erkamyazilim.guvenliktarayicidesktop.analyzer.ScanStep
import com.erkamyazilim.guvenliktarayicidesktop.data.HistoryStore
import com.erkamyazilim.guvenliktarayicidesktop.data.ScanRecord
import com.erkamyazilim.guvenliktarayicidesktop.ui.screens.HomeScreen
import com.erkamyazilim.guvenliktarayicidesktop.ui.screens.ReportScreen
import com.erkamyazilim.guvenliktarayicidesktop.ui.screens.ResultsScreen
import com.erkamyazilim.guvenliktarayicidesktop.ui.screens.ScanningScreen
import com.erkamyazilim.guvenliktarayicidesktop.ui.theme.GuvenlikTarayiciTheme
import kotlinx.coroutines.launch
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

private sealed class Screen {
    object Home : Screen()
    data class Scanning(val fileName: String) : Screen()
    data class Results(val recordId: Long) : Screen()
    data class Report(val recordId: Long) : Screen()
}

fun main() = application {
    val windowState = rememberWindowState(size = DpSize(1280.dp, 800.dp))
    Window(
        onCloseRequest = ::exitApplication,
        title = "Güvenlik Tarayıcı",
        state = windowState
    ) {
        GuvenlikTarayiciTheme {
            AppRoot()
        }
    }
}

@Composable
private fun AppRoot() {
    val historyStore = remember { HistoryStore() }
    val analyzer = remember { ApkAnalyzer() }
    val scope = rememberCoroutineScope()

    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var history by remember { mutableStateOf(historyStore.loadAll()) }
    var currentStep by remember { mutableStateOf(ScanStep.MALWARE_SCAN) }
    var lastRecord by remember { mutableStateOf<ScanRecord?>(null) }

    fun recordFor(id: Long): ScanRecord? =
        lastRecord?.takeIf { it.id == id } ?: historyStore.findById(id)

    fun pickFileAndScan() {
        val chooser = JFileChooser().apply {
            dialogTitle = "APK veya AAB dosyası seç"
            fileFilter = FileNameExtensionFilter("APK / AAB dosyaları", "apk", "aab")
            isAcceptAllFileFilterUsed = false
        }
        val result = chooser.showOpenDialog(null)
        if (result == JFileChooser.APPROVE_OPTION) {
            val file = chooser.selectedFile
            screen = Screen.Scanning(file.name)
            currentStep = ScanStep.MALWARE_SCAN
            scope.launch {
                val findings = analyzer.analyze(file) { step -> currentStep = step }
                val record = ScanRecord(
                    id = System.currentTimeMillis(),
                    scannedAtEpochMillis = System.currentTimeMillis(),
                    findings = findings
                )
                historyStore.append(record)
                lastRecord = record
                history = historyStore.loadAll()
                screen = Screen.Results(record.id)
            }
        }
    }

    when (val current = screen) {
        is Screen.Home -> HomeScreen(
            history = history,
            onPickFile = { pickFileAndScan() },
            onOpenRecord = { id -> screen = Screen.Results(id) }
        )
        is Screen.Scanning -> ScanningScreen(fileName = current.fileName, currentStep = currentStep)
        is Screen.Results -> ResultsScreen(
            record = recordFor(current.recordId),
            onBack = { screen = Screen.Home },
            onOpenReport = { screen = Screen.Report(current.recordId) }
        )
        is Screen.Report -> ReportScreen(
            record = recordFor(current.recordId),
            onBack = { screen = Screen.Results(current.recordId) }
        )
    }
}
