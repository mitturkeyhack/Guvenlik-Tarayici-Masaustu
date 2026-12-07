package com.erkamyazilim.guvenliktarayicidesktop.data

import com.erkamyazilim.guvenliktarayicidesktop.analyzer.ScanFindings
import kotlinx.serialization.Serializable

@Serializable
data class ScanRecord(
    val id: Long,
    val scannedAtEpochMillis: Long,
    val findings: ScanFindings
)
