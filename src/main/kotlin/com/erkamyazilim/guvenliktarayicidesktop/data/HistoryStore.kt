package com.erkamyazilim.guvenliktarayicidesktop.data

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class HistoryStore {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    private val storeFile: File by lazy {
        val dir = File(System.getProperty("user.home"), ".guvenlik-tarayici")
        if (!dir.exists()) dir.mkdirs()
        File(dir, "history.json")
    }

    fun loadAll(): List<ScanRecord> {
        if (!storeFile.exists()) return emptyList()
        return try {
            json.decodeFromString<List<ScanRecord>>(storeFile.readText())
                .sortedByDescending { it.scannedAtEpochMillis }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun append(record: ScanRecord) {
        val current = loadAll().toMutableList()
        current.add(0, record)
        val trimmed = current.take(50)
        storeFile.writeText(json.encodeToString(trimmed))
    }

    fun findById(id: Long): ScanRecord? = loadAll().find { it.id == id }
}
