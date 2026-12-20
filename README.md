# N4N ToolsBoxz — Tahap 1

Native Kotlin + Compose, Android 8+ (API 26), MVVM. Dashboard, katalog, pencarian, favorit, riwayat membuka detail, tema, bahasa, aksen, backup/restore pengaturan lokal. Room disiapkan untuk tahap berikutnya; belum ada fitur utilitas yang dapat dijalankan. Katalog adalah rencana, bukan alat yang sudah tersedia. Tidak ada izin internet atau akses penyimpanan luas. Backup memakai Storage Access Framework dan hanya mencakup pengaturan/favorit/riwayat tahap 1.

## Build AndroidIDE
Gunakan JDK 17, Android SDK Platform 35 dan Gradle 8.9. Buka folder ini sebagai project. Unduh SDK dan dependency melalui SDK Manager/Gradle saat pertama kali (memerlukan internet); aplikasi yang sudah terpasang tidak memerlukannya. Arsip ini berisi konfigurasi wrapper tetapi tidak menyertakan gradle-wrapper.jar atau skrip wrapper. Di lingkungan dengan Gradle 8.9 tersedia, jalankan `gradle wrapper --gradle-version 8.9 --distribution-type bin` dari root project untuk menghasilkan wrapper resmi. Salin hasilnya ke project di HP bila AndroidIDE tidak menyediakan Gradle lokal. Sinkronkan Gradle, lalu jalankan assembleDebug atau Build APK di AndroidIDE. APK debug: app/build/outputs/apk/debug/app-debug.apk. Jika perangkat tidak sanggup menjalankan build, gunakan komputer untuk menghasilkan APK.

Belum diuji build di lingkungan pembuat arsip; periksa hasil Gradle Sync dan build sebelum melanjutkan tahap 2. Tema splash memakai API splash AndroidX. Bahasa mengubah label utama; sebagian nama alat/kategori masih bahasa Inggris. Backup tidak mencakup database Room karena fitur catatan belum diaktifkan.

## Pembaruan parsial: Core Tools
Implementasi tambahan: kalkulator ekspresi dasar dan ilmiah (radian), konversi panjang, diskon, pembagian tagihan, selisih tanggal, usia berdasarkan dua tanggal, angka acak, pemilih nama, dan pengolahan teks. Alat lain masih berupa katalog, bukan fitur siap pakai. Kalkulator BMI belum diaktifkan. Belum dilakukan build atau pengujian pada AndroidIDE. Tidak ada APK dalam arsip ini.
# N4NTOOLS
