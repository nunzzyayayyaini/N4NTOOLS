package com.thatsn4n.toolsboxz.model
object Catalog {
    private fun group(category: String, names: String): List<Tool> = names.split("|").mapIndexed { i, s ->
        val parts = s.split("~"); Tool("$category-$i", parts[0], parts.getOrElse(1) { parts[0] }, category)
    }
    val all = listOf(
        group("Image", "Kompres Gambar~Image Compressor|Ubah Ukuran~Image Resizer|Crop Gambar~Image Cropper|JPG to PNG|PNG to JPG|WebP Converter|Image to PDF|Watermark|Metadata Viewer"),
        group("PDF", "Merge PDF|Split PDF|PDF to Image|Rotate PDF|Extract PDF Pages"),
        group("QR", "QR Scanner|Scan QR Galeri~Scan QR Gallery|QR Generator|Simpan QR~Save QR|Bagikan QR~Share QR|Riwayat QR~QR History"),
        group("Daily", "Kalkulator~Calculator|Scientific Calculator|Kalkulator Diskon~Discount Calculator|Bill Splitter|Kalkulator Usia~Age Calculator|Date Difference|Unit Converter|BMI Calculator|Stopwatch|Timer|Random Number|Random Name Picker"),
        group("Text", "Word Counter|Character Counter|Uppercase|Lowercase|Remove Extra Spaces|Text Reverser|Text Cleaner|Copy Text"),
        group("Productivity", "Notes|To-Do List|Checklist|Daily Planner|Local Reminder"),
        group("Device", "Battery Information|Device Information|Storage Information|RAM Information|Flashlight|Screen Brightness|Compass|Sensor Information"),
        group("File", "File Organizer|File Size Checker|Duplicate File Finder|ZIP Creator|ZIP Extractor|File Renamer")
    ).flatten()
}
