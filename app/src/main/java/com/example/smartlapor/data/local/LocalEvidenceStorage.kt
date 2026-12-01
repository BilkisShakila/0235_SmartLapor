package com.example.smartlapor.data.local

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

class LocalEvidenceStorage(private val context: Context) {

    private val evidenceDir: File by lazy {
        File(context.filesDir, "bukti_laporan").apply {
            if (!exists()) mkdirs()
        }
    }

    // Menyimpan salinan foto bukti dari URI kamera/galeri ke penyimpanan lokal aplikasi
    fun saveImageFromUri(uri: Uri, fileName: String = "bukti_${System.currentTimeMillis()}.jpg"): File? {
        return try {
            val destinationFile = File(evidenceDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destinationFile).use { output ->
                    input.copyTo(output)
                }
            }
            destinationFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Menyimpan ringkasan bukti laporan dalam format teks lokal
    fun saveReportReceipt(reportId: Int, content: String): File {
        val receiptFile = File(evidenceDir, "bukti_lapor_$reportId.txt")
        receiptFile.writeText(content)
        return receiptFile
    }

    // Membaca ulang daftar seluruh berkas bukti yang tersimpan di lokal
    fun getSavedEvidences(): List<File> {
        return evidenceDir.listFiles()?.toList()?.sortedByDescending { it.lastModified() } ?: emptyList()
    }
}