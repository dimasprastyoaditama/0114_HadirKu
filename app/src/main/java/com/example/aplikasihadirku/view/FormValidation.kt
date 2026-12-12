package com.example.aplikasihadirku.view

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormValidation {

    private val academicEmailRegex = Regex(
        pattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.ac\\.id$",
        option = RegexOption.IGNORE_CASE
    )
    private val personNameRegex = Regex("^[a-zA-Z\\s.,'-]+$")
    private val nimNidnRegex = Regex("^\\d+$")
    private val dateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    private val timeRegex = Regex("^\\d{2}:\\d{2}:\\d{2}$")
    private val dateTimeRegex = Regex("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$")

    fun isValidAcademicEmail(email: String): Boolean {
        return academicEmailRegex.matches(email.trim())
    }

    fun validateRequired(value: String, fieldLabel: String): String? {
        return if (value.trim().isEmpty()) {
            "$fieldLabel wajib diisi."
        } else {
            null
        }
    }

    fun validatePersonName(name: String, fieldLabel: String = "Nama lengkap"): String? {
        val clean = name.trim()
        return when {
            clean.isEmpty() -> "$fieldLabel wajib diisi."
            !personNameRegex.matches(clean) ->
                "$fieldLabel hanya boleh berisi huruf, spasi, titik, koma, tanda hubung, atau tanda petik tunggal."
            else -> null
        }
    }

    fun validateNimNidn(value: String, fieldLabel: String = "NIM/NIDN"): String? {
        val clean = value.trim()
        return when {
            clean.isEmpty() -> "$fieldLabel wajib diisi."
            !nimNidnRegex.matches(clean) -> "$fieldLabel hanya boleh berupa angka."
            else -> null
        }
    }

    fun validateAcademicEmail(email: String): String? {
        val clean = email.trim()
        return when {
            clean.isEmpty() -> "Email akademik wajib diisi."
            !academicEmailRegex.matches(clean) ->
                "Email wajib menggunakan domain akademik (*.ac.id), contoh: nama@kampus.ac.id."
            else -> null
        }
    }

    fun validatePassword(
        password: String,
        required: Boolean,
        minLength: Int = 6
    ): String? {
        return when {
            required && password.isEmpty() -> "Kata sandi wajib diisi."
            password.isNotEmpty() && password.length < minLength ->
                "Kata sandi minimal $minLength karakter."
            else -> null
        }
    }

    fun validateSks(sksText: String): String? {
        val clean = sksText.trim()
        if (clean.isEmpty()) return "Jumlah SKS wajib diisi."
        val sks = clean.toIntOrNull()
        return if (sks == null || sks !in 1..6) {
            "Jumlah SKS harus berupa angka 1 sampai 6."
        } else {
            null
        }
    }

    fun validatePertemuan(pertemuanText: String): String? {
        val clean = pertemuanText.trim()
        if (clean.isEmpty()) return "Nomor pertemuan wajib diisi."
        val pertemuan = clean.toIntOrNull()
        return if (pertemuan == null || pertemuan < 1) {
            "Nomor pertemuan minimal 1."
        } else {
            null
        }
    }

    fun validateDateYyyyMmDd(dateText: String): String? {
        val clean = dateText.trim()
        if (clean.isEmpty()) return "Tanggal wajib diisi."
        if (!dateRegex.matches(clean)) {
            return "Format tanggal harus YYYY-MM-DD (contoh: 2026-12-09)."
        }
        return if (parseStrictDate(clean, "yyyy-MM-dd") == null) {
            "Tanggal tidak valid pada kalender."
        } else {
            null
        }
    }

    fun validateTimeHhMmSs(timeText: String, fieldLabel: String): String? {
        val clean = timeText.trim()
        if (clean.isEmpty()) return "$fieldLabel wajib diisi."
        if (!timeRegex.matches(clean)) {
            return "Format $fieldLabel harus HH:MM:SS (contoh: 08:00:00)."
        }
        return if (parseStrictDate(clean, "HH:mm:ss") == null) {
            "$fieldLabel tidak valid (00:00:00 - 23:59:59)."
        } else {
            null
        }
    }

    fun validateTimeRange(jamBuka: String, jamTutup: String): String? {
        val openTime = parseStrictDate(jamBuka.trim(), "HH:mm:ss") ?: return null
        val closeTime = parseStrictDate(jamTutup.trim(), "HH:mm:ss") ?: return null
        return if (closeTime.time <= openTime.time) {
            "Jam tutup harus lebih besar dari jam buka."
        } else {
            null
        }
    }

    fun validateDateTimeYyyyMmDdHhMmSs(dateTimeText: String, fieldLabel: String): String? {
        val clean = dateTimeText.trim()
        if (clean.isEmpty()) return "$fieldLabel wajib diisi."
        if (!dateTimeRegex.matches(clean)) {
            return "Format $fieldLabel harus YYYY-MM-DD HH:MM:SS."
        }
        return if (parseStrictDate(clean, "yyyy-MM-dd HH:mm:ss") == null) {
            "Tanggal atau waktu pada $fieldLabel tidak valid."
        } else {
            null
        }
    }

    fun validateDateTimeRange(waktuBuka: String, deadlineAt: String): String? {
        val openDate = parseStrictDate(waktuBuka.trim(), "yyyy-MM-dd HH:mm:ss") ?: return null
        val deadlineDate = parseStrictDate(deadlineAt.trim(), "yyyy-MM-dd HH:mm:ss") ?: return null
        return if (deadlineDate.time <= openDate.time) {
            "Tenggat waktu harus setelah waktu buka."
        } else {
            null
        }
    }

    fun validateSubmissionLink(linkText: String): String? {
        val clean = linkText.trim()
        if (clean.isEmpty()) return "Tautan pengumpulan tugas wajib diisi."
        val hasValidScheme = clean.startsWith("http://", ignoreCase = true) ||
            clean.startsWith("https://", ignoreCase = true)
        if (!hasValidScheme) {
            return "Tautan wajib diawali http:// atau https://."
        }
        val afterScheme = clean.substringAfter("://", "")
        if (afterScheme.isBlank() || clean.any { it.isWhitespace() }) {
            return "Masukkan tautan URL yang lengkap dan tanpa spasi."
        }
        return null
    }

    fun validateEnrollIdentifier(identifier: String): String? {
        val clean = identifier.trim()
        if (clean.isEmpty()) return "NIM atau email mahasiswa wajib diisi."
        if (clean.contains("@") && !isValidAcademicEmail(clean)) {
            return "Gunakan email akademik yang valid (*.ac.id) atau masukkan NIM."
        }
        return null
    }

    private fun parseStrictDate(value: String, pattern: String): Date? {
        return try {
            SimpleDateFormat(pattern, Locale.US).apply {
                isLenient = false
            }.parse(value)
        } catch (_: Exception) {
            null
        }
    }
}
