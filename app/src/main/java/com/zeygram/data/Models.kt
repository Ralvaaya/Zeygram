package com.zeygram.data

data class FanProject(
    val title: String,
    val description: String,
    val progress: Float,
    val label: String = "Contoh — data ilustratif"
)

val sampleProjects = listOf(
    FanProject("Birthday Support", "Konsep proyek dukungan ulang tahun member.", 0.68f),
    FanProject("Graduation Memories", "Papan ide untuk proyek kenangan kelulusan.", 0.42f)
)
