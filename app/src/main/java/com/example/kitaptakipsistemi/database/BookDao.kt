package com.example.kitaptakipsistemi.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.kitaptakipsistemi.model.Book

/**
 * Room veritabanı işlemlerini (ekleme, listeleme, güncelleme, silme) tanımlayan DAO arayüzü.
 */
@Dao
interface BookDao {

    // Yeni bir kitabı veritabanına ekler
    @Insert
    fun insertBook(book: Book): Long

    // Kayıtlı tüm kitapları en son eklenen en üstte olacak şekilde listeler
    @Query("SELECT * FROM books ORDER BY id DESC")
    fun getAllBooks(): List<Book>

    // Belirtilen kimliğe (id) sahip tek bir kitabı getirir
    @Query("SELECT * FROM books WHERE id = :bookId LIMIT 1")
    fun getBookById(bookId: Int): Book?

    // Var olan bir kitabın bilgilerini (okunan sayfa, durum vb.) günceller
    @Update
    fun updateBook(book: Book)

    // Seçilen kitabı veritabanından siler
    @Delete
    fun deleteBook(book: Book)

    // Veritabanındaki toplam kitap sayısını döndürür
    @Query("SELECT COUNT(*) FROM books")
    fun getTotalBookCount(): Int

    // Belirli bir okuma durumundaki (ör. "Okundu" veya "Okunuyor") kitap sayısını döndürür
    @Query("SELECT COUNT(*) FROM books WHERE status = :status")
    fun getBookCountByStatus(status: String): Int
}
