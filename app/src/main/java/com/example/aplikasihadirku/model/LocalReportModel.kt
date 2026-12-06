package com.example.aplikasihadirku.model

data class LocalReportFile(
    val fileName: String,
    val fileUri: String,
    val format: String, // CSV | TXT
    val sizeBytes: Long,
    val lastModified: Long = 0L
)