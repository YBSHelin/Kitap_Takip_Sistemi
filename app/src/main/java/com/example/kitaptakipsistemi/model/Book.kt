package com.example.kitaptakipsistemi.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Veritabanında saklanan her bir kitabı temsil eden Room Entity sınıfı.
 * SQLite içinde "books" adlı tabloya karşılık gelir.
 */
@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,          // Her kitap için otomatik artan benzersiz kimlik
    val title: String,        // Kitap adı
    val author: String,       // Yazar adı
    val totalPages: Int,      // Kitabın toplam sayfa sayısı
    val readPages: Int,       // Kullanıcının okuduğu sayfa sayısı
    val status: String        // Okuma durumu: Okunacak, Okunuyor, Okundu
) {
    /**
     * Okunan sayfa sayısına göre ilerleme yüzdesini (0 - 100 arası) hesaplar.
     */
    fun getProgressPercent(): Int {
        if (totalPages <= 0) return 0
        val percent = (readPages * 100) / totalPages
        return percent.coerceIn(0, 100)
    }

    companion object {
        // Uygulama genelinde kullanılan sabit okuma durumu değerleri
        const val STATUS_TO_READ = "Okunacak"
        const val STATUS_READING = "Okunuyor"
        const val STATUS_COMPLETED = "Okundu"
    }
}
