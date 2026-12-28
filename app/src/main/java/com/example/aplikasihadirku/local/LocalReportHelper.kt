package com.example.aplikasihadirku.local

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.aplikasihadirku.model.CourseDto
import com.example.aplikasihadirku.model.LocalReportFile
import com.example.aplikasihadirku.model.StudentRecapDto
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocalReportHelper(private val context: Context) {

    private val subDirName = "HadirKu_Reports"

    fun exportCourseRecap(
        course: CourseDto,
        totalPertemuan: Int,
        recapList: List<StudentRecapDto>,
        format: String // "CSV" | "TXT"
    ): Result<LocalReportFile> {
        return runCatching {
            val normalizedFormat = if (format.equals("TXT", ignoreCase = true)) "TXT" else "CSV"
            val ext = normalizedFormat.lowercase(Locale.ROOT)
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val safeKode = course.kodeMk.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val fileName = "Rekap_${safeKode}_$timestamp.$ext"
            val mimeType = if (normalizedFormat == "CSV") "text/csv" else "text/plain"

            val content = if (normalizedFormat == "CSV") {
                buildCsvContent(course, totalPertemuan, recapList)
            } else {
                buildTxtContent(course, totalPertemuan, recapList)
            }
            val bytes = content.toByteArray(Charsets.UTF_8)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$subDirName")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: error("Gagal membuat berkas laporan di penyimpanan perangkat")

                resolver.openOutputStream(uri)?.use { out ->
                    out.write(bytes)
                } ?: error("Gagal menulis isi berkas laporan")

                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)

                LocalReportFile(
                    fileName = fileName,
                    fileUri = uri.toString(),
                    format = normalizedFormat,
                    sizeBytes = bytes.size.toLong(),
                    lastModified = System.currentTimeMillis()
                )
            } else {
                val folder = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), subDirName)
                if (!folder.exists()) folder.mkdirs()
                val file = File(folder, fileName)
                file.writeBytes(bytes)

                LocalReportFile(
                    fileName = fileName,
                    fileUri = Uri.fromFile(file).toString(),
                    format = normalizedFormat,
                    sizeBytes = file.length(),
                    lastModified = file.lastModified()
                )
            }
        }
    }

    fun getSavedReports(): List<LocalReportFile> {
        val reports = mutableListOf<LocalReportFile>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val projection = arrayOf(
                MediaStore.Downloads._ID,
                MediaStore.Downloads.DISPLAY_NAME,
                MediaStore.Downloads.SIZE,
                MediaStore.Downloads.DATE_MODIFIED
            )
            val selection = "${MediaStore.Downloads.RELATIVE_PATH} LIKE ?"
            val selectionArgs = arrayOf("%$subDirName%")
            val sortOrder = "${MediaStore.Downloads.DATE_MODIFIED} DESC"

            runCatching {
                context.contentResolver.query(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    projection,
                    selection,
                    selectionArgs,
                    sortOrder
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID)
                    val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DISPLAY_NAME)
                    val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.SIZE)
                    val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DATE_MODIFIED)

                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(idCol)
                        val name = cursor.getString(nameCol) ?: continue
                        val size = cursor.getLong(sizeCol)
                        val modifiedSec = cursor.getLong(dateCol)
                        val uri = Uri.withAppendedPath(MediaStore.Downloads.EXTERNAL_CONTENT_URI, id.toString())
                        val fmt = if (name.endsWith(".txt", ignoreCase = true)) "TXT" else "CSV"

                        reports.add(
                            LocalReportFile(
                                fileName = name,
                                fileUri = uri.toString(),
                                format = fmt,
                                sizeBytes = size,
                                lastModified = modifiedSec * 1000L
                            )
                        )
                    }
                }
            }
        } else {
            val folder = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), subDirName)
            folder.listFiles()
                ?.sortedByDescending { it.lastModified() }
                ?.forEach { file ->
                    val fmt = if (file.name.endsWith(".txt", ignoreCase = true)) "TXT" else "CSV"
                    reports.add(
                        LocalReportFile(
                            fileName = file.name,
                            fileUri = Uri.fromFile(file).toString(),
                            format = fmt,
                            sizeBytes = file.length(),
                            lastModified = file.lastModified()
                        )
                    )
                }
        }
        return reports
    }

    fun readReportContent(report: LocalReportFile): Result<String> {
        return runCatching {
            val uri = Uri.parse(report.fileUri)
            if (uri.scheme == "content") {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                } ?: error("Gagal membuka berkas laporan.")
            } else {
                val path = uri.path ?: error("Lokasi berkas tidak valid.")
                val file = File(path)
                if (!file.exists()) error("Berkas laporan tidak ditemukan.")
                file.readText(Charsets.UTF_8)
            }
        }
    }

    fun renameReport(report: LocalReportFile, rawNewName: String): Result<LocalReportFile> {
        return runCatching {
            val ext = if (report.format.equals("TXT", ignoreCase = true)) "txt" else "csv"
            val trimmed = rawNewName.trim()
            if (trimmed.isEmpty()) error("Nama berkas tidak boleh kosong.")

            val withoutExt = if (trimmed.endsWith(".$ext", ignoreCase = true)) {
                trimmed.dropLast(ext.length + 1)
            } else {
                trimmed.substringBeforeLast('.', trimmed)
            }
            val sanitizedBase = withoutExt
                .replace(Regex("[\\\\/:*?\"<>|]"), "_")
                .trim()
                .ifBlank { error("Nama berkas tidak valid.") }
            val finalName = "$sanitizedBase.$ext"

            val uri = Uri.parse(report.fileUri)
            if (uri.scheme == "content") {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, finalName)
                }
                val updatedRows = context.contentResolver.update(uri, values, null, null)
                if (updatedRows <= 0) {
                    error("Gagal mengubah nama berkas. Pastikan nama belum digunakan.")
                }
                report.copy(
                    fileName = finalName,
                    lastModified = System.currentTimeMillis()
                )
            } else {
                val path = uri.path ?: error("Lokasi berkas tidak valid.")
                val sourceFile = File(path)
                if (!sourceFile.exists()) error("Berkas sumber tidak ditemukan.")
                val targetFile = File(sourceFile.parentFile, finalName)
                if (targetFile.exists() && targetFile.absolutePath != sourceFile.absolutePath) {
                    error("Berkas dengan nama \"$finalName\" sudah ada.")
                }
                if (!sourceFile.renameTo(targetFile)) {
                    error("Gagal mengubah nama berkas.")
                }
                report.copy(
                    fileName = finalName,
                    fileUri = Uri.fromFile(targetFile).toString(),
                    lastModified = targetFile.lastModified()
                )
            }
        }
    }

    fun deleteReport(report: LocalReportFile): Boolean {
        return runCatching {
            val uri = Uri.parse(report.fileUri)
            if (uri.scheme == "content") {
                context.contentResolver.delete(uri, null, null) > 0
            } else {
                val path = uri.path ?: return false
                File(path).delete()
            }
        }.getOrDefault(false)
    }

    fun openReportIntent(report: LocalReportFile): Intent {
        val rawUri = Uri.parse(report.fileUri)
        val shareUri = if (rawUri.scheme == "file" && rawUri.path != null) {
            runCatching {
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    File(rawUri.path!!)
                )
            }.getOrDefault(rawUri)
        } else {
            rawUri
        }
        val mime = if (report.format == "CSV") "text/csv" else "text/plain"
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(shareUri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun buildCsvContent(
        course: CourseDto,
        totalPertemuan: Int,
        recapList: List<StudentRecapDto>
    ): String = buildString {
        appendLine("Kode MK,Nama Mata Kuliah,Semester,Total Pertemuan")
        appendLine("\"${course.kodeMk}\",\"${course.namaMk}\",\"${course.semester}\",$totalPertemuan")
        appendLine()
        appendLine("NIM,Nama Mahasiswa,Hadir,Izin,Sakit,Alpa,Persentase Kehadiran (%)")
        recapList.forEach { item ->
            val nim = item.nimNidn.orEmpty().replace("\"", "\"\"")
            val nama = item.namaLengkap.replace("\"", "\"\"")
            appendLine("\"$nim\",\"$nama\",${item.hadir},${item.izin},${item.sakit},${item.alpa},${item.persentaseKehadiran}")
        }
    }

    private fun buildTxtContent(
        course: CourseDto,
        totalPertemuan: Int,
        recapList: List<StudentRecapDto>
    ): String = buildString {
        appendLine("====================================================")
        appendLine("LAPORAN REKAP KEHADIRAN MAHASISWA - HADIRKU")
        appendLine("====================================================")
        appendLine("Mata Kuliah     : ${course.kodeMk} - ${course.namaMk}")
        appendLine("Semester        : ${course.semester}")
        appendLine("Dosen Pengampu  : ${course.namaDosen ?: "-"}")
        appendLine("Total Pertemuan : $totalPertemuan")
        appendLine("----------------------------------------------------")
        if (recapList.isEmpty()) {
            appendLine("Belum ada data rekap kehadiran.")
        } else {
            recapList.forEachIndexed { index, item ->
                appendLine(
                    "${index + 1}. ${item.namaLengkap} (${item.nimNidn ?: "-"}) | " +
                            "H:${item.hadir} I:${item.izin} S:${item.sakit} A:${item.alpa} | " +
                            "Kehadiran: ${item.persentaseKehadiran}%"
                )
            }
        }
        appendLine("====================================================")
    }
}