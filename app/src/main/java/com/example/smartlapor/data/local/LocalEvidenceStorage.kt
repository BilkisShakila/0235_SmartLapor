package com.example.smartlapor.data.local

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

data class ReceiptResponseItem(
    val senderName: String,
    val message: String,
    val date: String? = null
)

class LocalEvidenceStorage(private val context: Context) {

    private val evidenceDir: File by lazy {
        File(context.filesDir, "bukti_laporan").apply {
            if (!exists()) mkdirs()
        }
    }

    private data class StatusStyle(
        val label: String,
        val bg: String,
        val text: String,
        val dot: String
    )

    // Menyimpan salinan foto bukti dari URI kamera/galeri ke penyimpanan lokal aplikasi
    fun saveImageFromUri(uri: Uri, fileName: String = "bukti_${System.currentTimeMillis()}.jpg"): File? {
        return try {
            val destinationFile = File(evidenceDir, fileName)
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            inputStream.use { input ->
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

    // Menyimpan .txt di memori internal (untuk tab Profil)
    // sekaligus mengekspor bukti .html (sesuai tema & field SRS) dan salinan foto ke Downloads/SmartLapor
    fun saveReportReceipt(
        reportId: Int,
        content: String,
        photoPath: String? = null,
        title: String? = null,
        category: String? = null,
        location: String? = null,
        status: String? = null,
        description: String? = null,
        savedAt: String? = null,
        responses: List<ReceiptResponseItem> = emptyList()
    ): File {
        val txtFile = File(evidenceDir, "bukti_lapor_$reportId.txt")
        txtFile.writeText(content)

        val htmlBytes = buildHtmlReceipt(
            reportId = reportId,
            content = content,
            photoPath = photoPath,
            title = title,
            category = category,
            location = location,
            status = status,
            description = description,
            savedAt = savedAt,
            responses = responses
        ).toByteArray(Charsets.UTF_8)

        saveToDownloads(
            fileName = "bukti_lapor_$reportId.html",
            mimeType = "text/html",
            bytes = htmlBytes
        )

        if (!photoPath.isNullOrBlank()) {
            val photoFile = File(photoPath)
            if (photoFile.exists()) {
                val ext = if (photoFile.extension.equals("png", true)) "png" else "jpg"
                val mime = if (ext == "png") "image/png" else "image/jpeg"
                saveToDownloads(
                    fileName = "foto_bukti_$reportId.$ext",
                    mimeType = mime,
                    bytes = photoFile.readBytes()
                )
            }
        }

        return txtFile
    }

    private fun buildHtmlReceipt(
        reportId: Int,
        content: String,
        photoPath: String?,
        title: String?,
        category: String?,
        location: String?,
        status: String?,
        description: String?,
        savedAt: String?,
        responses: List<ReceiptResponseItem>
    ): String {
        val fields = LinkedHashMap<String, String>()
        content.lines().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isBlank() || line.startsWith("===") || line.startsWith("---")) return@forEach
            val sepIndex = line.indexOf(':')
            if (sepIndex > 0) {
                val key = line.substring(0, sepIndex).trim()
                val value = line.substring(sepIndex + 1).trim()
                fields[key] = value
            }
        }

        val displayId = "#$reportId"
        val safeTitle = escapeHtml(
            title?.takeIf { it.isNotBlank() } ?: fields["Judul"] ?: "Laporan Lingkungan #$reportId"
        )
        val safeCategory = escapeHtml(
            category?.takeIf { it.isNotBlank() } ?: fields["Kategori"] ?: "-"
        )
        val safeLocation = escapeHtml(
            location?.takeIf { it.isNotBlank() } ?: fields["Lokasi"] ?: "-"
        )
        val safeSavedAt = escapeHtml(
            savedAt?.takeIf { it.isNotBlank() } ?: fields["Disimpan"] ?: "-"
        )
        val safeDescription = escapeHtml(
            description?.takeIf { it.isNotBlank() } ?: fields["Deskripsi"] ?: "-"
        )
        val statusStyle = resolveStatusStyle(
            status?.takeIf { it.isNotBlank() } ?: fields["Status"] ?: "pending"
        )

        val imageDataUri = encodeImageToDataUri(photoPath)
        val imageSection = if (imageDataUri != null) {
            """
            <div class="photo-frame">
                <img src="$imageDataUri" alt="Foto Bukti Laporan $displayId" />
            </div>
            <p class="photo-caption">Foto Bukti Laporan</p>
            """.trimIndent()
        } else {
            """
            <div class="photo-empty">
                Tidak ada foto bukti terlampir.
            </div>
            """.trimIndent()
        }

        val responsesHtml = if (responses.isEmpty()) {
            """<p class="response-empty">Belum ada tanggapan petugas.</p>"""
        } else {
            responses.joinToString("\n") { item ->
                val safeSender = escapeHtml(item.senderName.ifBlank { "Petugas" })
                val safeMessage = escapeHtml(item.message)
                val dateHtml = item.date?.takeIf { it.isNotBlank() }?.let {
                    """<span class="response-date">${escapeHtml(it)}</span>"""
                } ?: ""
                """
                <div class="response-item">
                    <div class="response-meta">
                        <span class="response-sender">$safeSender</span>
                        $dateHtml
                    </div>
                    <p class="response-text">$safeMessage</p>
                </div>
                """.trimIndent()
            }
        }

        return """
            <!DOCTYPE html>
            <html lang="id">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Bukti Laporan $displayId</title>
                <style>
                    * {
                        box-sizing: border-box;
                    }
                    body {
                        font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
                        background: #F7F5EE;
                        margin: 0;
                        padding: 16px 16px 28px;
                        color: #162920;
                    }
                    .card {
                        max-width: 520px;
                        margin: 0 auto;
                        background: #FFFFFF;
                        border-radius: 20px;
                        overflow: hidden;
                        box-shadow: 0 6px 20px rgba(27, 67, 50, 0.08);
                    }
                    .header {
                        background: linear-gradient(135deg, #1B4332 0%, #2D6A4F 100%);
                        color: #FFFFFF;
                        padding: 18px 20px;
                        display: flex;
                        align-items: center;
                        justify-content: space-between;
                    }
                    .brand {
                        display: flex;
                        align-items: center;
                    }
                    .brand-icon {
                        margin-right: 12px;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        flex-shrink: 0;
                    }
                    .brand-title {
                        font-size: 20px;
                        font-weight: 700;
                        line-height: 1.2;
                        margin: 0;
                    }
                    .brand-subtitle {
                        font-size: 12px;
                        color: #C8E6D5;
                        margin: 2px 0 0;
                    }
                    .id-pill {
                        background: rgba(255, 255, 255, 0.18);
                        color: #FFFFFF;
                        font-size: 13px;
                        font-weight: 600;
                        padding: 6px 12px;
                        border-radius: 999px;
                        white-space: nowrap;
                    }
                    .body-content {
                        padding: 18px 20px 20px;
                    }
                    .chip-row {
                        display: flex;
                        align-items: center;
                        justify-content: space-between;
                        margin-bottom: 14px;
                    }
                    .chip-category {
                        display: inline-block;
                        background: #E6F2EB;
                        color: #1B4332;
                        font-size: 12px;
                        font-weight: 700;
                        padding: 6px 12px;
                        border-radius: 999px;
                    }
                    .chip-status {
                        display: inline-flex;
                        align-items: center;
                        background: ${statusStyle.bg};
                        color: ${statusStyle.text};
                        font-size: 12px;
                        font-weight: 700;
                        padding: 6px 12px;
                        border-radius: 999px;
                    }
                    .status-dot {
                        width: 7px;
                        height: 7px;
                        border-radius: 50%;
                        background: ${statusStyle.dot};
                        margin-right: 6px;
                        display: inline-block;
                    }
                    .report-title {
                        font-size: 22px;
                        font-weight: 700;
                        color: #1B4332;
                        line-height: 1.3;
                        margin: 0 0 14px;
                        word-break: break-word;
                    }
                    .photo-frame {
                        border-radius: 14px;
                        overflow: hidden;
                        background: #F4F8F5;
                        border: 1px solid #E3ECE6;
                    }
                    .photo-frame img {
                        width: 100%;
                        height: 220px;
                        object-fit: cover;
                        object-position: center;
                        display: block;
                    }
                    .photo-caption {
                        font-size: 12px;
                        color: #5C6F65;
                        margin: 8px 0 16px;
                    }
                    .photo-empty {
                        border: 1.5px dashed #CBD8D0;
                        background: #F4F8F5;
                        color: #5C6F65;
                        font-size: 13px;
                        text-align: center;
                        padding: 22px 14px;
                        border-radius: 14px;
                        margin-bottom: 16px;
                    }
                    .details-box {
                        background: #F4F8F5;
                        border-radius: 14px;
                        padding: 14px 16px;
                        margin-bottom: 14px;
                    }
                    .section-label {
                        font-size: 11px;
                        font-weight: 700;
                        letter-spacing: 0.7px;
                        text-transform: uppercase;
                        color: #5C6F65;
                        margin: 0 0 10px;
                    }
                    .detail-row {
                        display: flex;
                        align-items: flex-start;
                        justify-content: space-between;
                        padding: 9px 0;
                        border-bottom: 1px solid #E2EBE5;
                    }
                    .row-label-wrap {
                        display: inline-flex;
                        align-items: center;
                        font-size: 13px;
                        color: #495B52;
                        padding-right: 12px;
                        flex-shrink: 0;
                    }
                    .row-icon {
                        margin-right: 8px;
                        flex-shrink: 0;
                    }
                    .row-value {
                        font-size: 14px;
                        font-weight: 700;
                        color: #162920;
                        text-align: right;
                        word-break: break-word;
                    }
                    .desc-block {
                        padding-top: 10px;
                    }
                    .desc-text {
                        margin: 6px 0 0 23px;
                        font-size: 14px;
                        line-height: 1.5;
                        color: #2A3B32;
                        white-space: pre-wrap;
                        word-break: break-word;
                    }
                    .response-box {
                        background: #FFFFFF;
                        border: 1px solid #D9E4DD;
                        border-radius: 14px;
                        padding: 14px 16px;
                    }
                    .response-header {
                        display: flex;
                        align-items: center;
                        font-size: 14px;
                        font-weight: 700;
                        color: #1B4332;
                        margin-bottom: 8px;
                    }
                    .response-empty {
                        margin: 0;
                        font-size: 13px;
                        color: #5C6F65;
                    }
                    .response-item {
                        padding: 10px 0;
                        border-top: 1px solid #EDF2EE;
                    }
                    .response-item:first-of-type {
                        padding-top: 4px;
                        border-top: none;
                    }
                    .response-meta {
                        display: flex;
                        align-items: center;
                        justify-content: space-between;
                        margin-bottom: 4px;
                    }
                    .response-sender {
                        font-size: 13px;
                        font-weight: 700;
                        color: #1B4332;
                    }
                    .response-date {
                        font-size: 11px;
                        color: #6B7D73;
                    }
                    .response-text {
                        margin: 0;
                        font-size: 13px;
                        line-height: 1.5;
                        color: #2A3B32;
                        white-space: pre-wrap;
                        word-break: break-word;
                    }
                    .footer {
                        background: #EAF2EC;
                        padding: 14px 20px;
                        text-align: center;
                    }
                    .footer-main {
                        font-size: 12px;
                        font-weight: 700;
                        color: #1B4332;
                        margin: 0 0 3px;
                    }
                    .footer-sub {
                        font-size: 11px;
                        color: #5C6F65;
                        margin: 0;
                    }
                    @media print {
                        body {
                            background: #FFFFFF;
                            padding: 0;
                        }
                        .card {
                            box-shadow: none;
                            border: 1px solid #D4DFD8;
                        }
                    }
                </style>
            </head>
            <body>
                <div class="card">
                    <div class="header">
                        <div class="brand">
                            <div class="brand-icon">
                                <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="#E6F4EC" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                                    <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path>
                                    <path d="M9.2 14.8c0-3.4 2.8-5.6 5.8-5.6 0 3.4-2.4 5.6-5.8 5.6z" fill="rgba(167,243,208,0.3)"></path>
                                    <path d="M9.2 14.8l3-3"></path>
                                </svg>
                            </div>
                            <div>
                                <h1 class="brand-title">Smart Lapor</h1>
                                <p class="brand-subtitle">Bukti Laporan Digital</p>
                            </div>
                        </div>
                        <span class="id-pill">ID $displayId</span>
                    </div>

                    <div class="body-content">
                        <div class="chip-row">
                            <span class="chip-category">$safeCategory</span>
                            <span class="chip-status">
                                <span class="status-dot"></span>${statusStyle.label}
                            </span>
                        </div>

                        <h2 class="report-title">$safeTitle</h2>

                        $imageSection

                        <div class="details-box">
                            <p class="section-label">Rincian Laporan</p>
                            <div class="detail-row">
                                <span class="row-label-wrap">
                                    <svg class="row-icon" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#2D6A4F" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                        <path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"></path>
                                        <line x1="7" y1="7" x2="7.01" y2="7"></line>
                                    </svg>
                                    ID Laporan
                                </span>
                                <span class="row-value">$displayId</span>
                            </div>
                            <div class="detail-row">
                                <span class="row-label-wrap">
                                    <svg class="row-icon" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#2D6A4F" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                        <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path>
                                        <circle cx="12" cy="10" r="3"></circle>
                                    </svg>
                                    Lokasi
                                </span>
                                <span class="row-value">$safeLocation</span>
                            </div>
                            <div class="detail-row">
                                <span class="row-label-wrap">
                                    <svg class="row-icon" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#2D6A4F" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                        <rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect>
                                        <line x1="16" y1="2" x2="16" y2="6"></line>
                                        <line x1="8" y1="2" x2="8" y2="6"></line>
                                        <line x1="3" y1="10" x2="21" y2="10"></line>
                                    </svg>
                                    Waktu Disimpan
                                </span>
                                <span class="row-value">$safeSavedAt</span>
                            </div>
                            <div class="desc-block">
                                <span class="row-label-wrap">
                                    <svg class="row-icon" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#2D6A4F" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                        <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                                        <polyline points="14 2 14 8 20 8"></polyline>
                                        <line x1="16" y1="13" x2="8" y2="13"></line>
                                        <line x1="16" y1="17" x2="8" y2="17"></line>
                                    </svg>
                                    Deskripsi Masalah
                                </span>
                                <p class="desc-text">$safeDescription</p>
                            </div>
                        </div>

                        <div class="response-box">
                            <div class="response-header">
                                <svg class="row-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#2D6A4F" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                    <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                                    <circle cx="12" cy="7" r="4"></circle>
                                </svg>
                                Tanggapan Petugas
                            </div>
                            $responsesHtml
                        </div>
                    </div>

                    <div class="footer">
                        <p class="footer-main">Arsip Bukti Lokal &bull; Downloads/SmartLapor</p>
                        <p class="footer-sub">Smart Lapor &bull; Sistem Pelaporan Lingkungan</p>
                    </div>
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    private fun resolveStatusStyle(rawStatus: String): StatusStyle {
        return when (rawStatus.lowercase()) {
            "process", "in_progress", "diproses" -> StatusStyle(
                label = "Diproses",
                bg = "#DBEAFE",
                text = "#1E40AF",
                dot = "#2563EB"
            )
            "done", "resolved", "selesai" -> StatusStyle(
                label = "Selesai",
                bg = "#DCFCE7",
                text = "#166534",
                dot = "#16A34A"
            )
            "rejected", "ditolak" -> StatusStyle(
                label = "Ditolak",
                bg = "#FEE2E2",
                text = "#991B1B",
                dot = "#DC2626"
            )
            else -> StatusStyle(
                label = "Menunggu",
                bg = "#FEF3C7",
                text = "#92400E",
                dot = "#D97706"
            )
        }
    }

    private fun encodeImageToDataUri(photoPath: String?): String? {
        if (photoPath.isNullOrBlank()) return null
        val photoFile = File(photoPath)
        if (!photoFile.exists()) return null

        return try {
            val original = BitmapFactory.decodeFile(photoFile.absolutePath) ?: return null
            val maxSide = 1000
            val bitmap = if (original.width > maxSide || original.height > maxSide) {
                val ratio = minOf(maxSide.toFloat() / original.width, maxSide.toFloat() / original.height)
                Bitmap.createScaledBitmap(
                    original,
                    (original.width * ratio).toInt().coerceAtLeast(1),
                    (original.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                original
            }

            val output = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, output)
            if (bitmap !== original) original.recycle()
            bitmap.recycle()

            val base64 = Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
            "data:image/jpeg;base64,$base64"
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun escapeHtml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
    }

    private fun saveToDownloads(fileName: String, mimeType: String, bytes: ByteArray) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val relativePath = "${Environment.DIRECTORY_DOWNLOADS}/SmartLapor"
                val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI

                // Hapus file lama dengan nama sama (milik aplikasi ini) agar tidak menumpuk (1), (2), dst.
                val selection = "${MediaStore.Downloads.DISPLAY_NAME} = ? AND " +
                        "(${MediaStore.Downloads.RELATIVE_PATH} = ? OR ${MediaStore.Downloads.RELATIVE_PATH} = ?)"
                val selectionArgs = arrayOf(fileName, relativePath, "$relativePath/")

                resolver.query(
                    collection,
                    arrayOf(MediaStore.Downloads._ID),
                    selection,
                    selectionArgs,
                    null
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID)
                    while (cursor.moveToNext()) {
                        val existingId = cursor.getLong(idCol)
                        val existingUri = ContentUris.withAppendedId(collection, existingId)
                        runCatching { resolver.delete(existingUri, null, null) }
                    }
                }

                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, relativePath)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }

                val uri = resolver.insert(collection, values)
                if (uri != null) {
                    val outputStream = resolver.openOutputStream(uri)
                    if (outputStream != null) {
                        outputStream.use { output -> output.write(bytes) }
                        values.clear()
                        values.put(MediaStore.Downloads.IS_PENDING, 0)
                        resolver.update(uri, values, null, null)
                    } else {
                        resolver.delete(uri, null, null)
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                val downloadsDir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    "SmartLapor"
                )
                if (!downloadsDir.exists()) downloadsDir.mkdirs()
                File(downloadsDir, fileName).writeBytes(bytes)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Membaca ulang daftar seluruh berkas bukti yang tersimpan di lokal
    fun getSavedEvidences(): List<File> {
        return evidenceDir.listFiles()?.toList()?.sortedByDescending { it.lastModified() } ?: emptyList()
    }
}