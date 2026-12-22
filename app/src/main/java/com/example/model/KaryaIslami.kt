package com.example.model

enum class KaryaJenis(val label: String) {
    PUISI("Puisi Islami"),
    PANTUN("Pantun Islami")
}

data class KaryaIslami(
    val id: String,
    val nomor: Int,
    val jenis: KaryaJenis,
    val judul: String,
    val kategori: String,
    val jenjang: String,
    val acara: String,
    val isi: String,
    val hikmah: String,
    val tipsPentas: String
) {
    val barisPreview: String
        get() = isi.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString(" • ")

    val baitList: List<String>
        get() = isi.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
}

enum class MainTab(val route: String, val label: String) {
    BERANDA("beranda", "Beranda"),
    PUISI("puisi", "Puisi"),
    PANTUN("pantun", "Pantun"),
    FAVORIT("favorit", "Favorit")
}

enum class ReaderTextSize(val label: String, val fontSizeSp: Float, val lineHeightSp: Float) {
    KECIL("Kecil", 16f, 26f),
    SEDANG("Sedang", 19f, 30f),
    BESAR("Besar", 22f, 35f),
    PANGGUNG("Panggung", 26f, 40f)
}

enum class ScrollSpeed(val label: String, val delayMs: Long) {
    LAMBAT("Lambat", 48L),
    SEDANG("Sedang", 30L),
    CEPAT("Cepat", 18L)
}
