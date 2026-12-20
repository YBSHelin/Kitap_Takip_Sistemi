package com.example.kitaptakipsistemi.data

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.kitaptakipsistemi.database.BookDatabase
import com.example.kitaptakipsistemi.model.Book
import java.util.concurrent.Executors

/**
 * Ana sayfada gösterilecek istatistik bilgilerini tutan basit veri sınıfı.
 */
data class HomeStats(
    val totalCount: Int,
    val completedCount: Int,
    val readingCount: Int
)

/**
 * Ekranlar (Activity) ile veritabanı (BookDao) arasında köprü görevi gören sınıf.
 * Veritabanı işlemleri arayüzü dondurmamak için arka plan iş parçacığında (background thread)
 * çalıştırılır, sonuçlar ise ana arayüz iş parçacığına (main thread) iletilir.
 */
class BookRepository(context: Context) {

    private val bookDao = BookDatabase.getDatabase(context).bookDao()

    companion object {
        // Tüm veritabanı işlemlerinin sırayla arka planda çalışmasını sağlayan tekil yürütücü
        private val databaseExecutor = Executors.newSingleThreadExecutor()
        // Sonuçları ana ekrana (UI thread) güvenli şekilde döndürmek için Handler
        private val mainHandler = Handler(Looper.getMainLooper())
    }

    /**
     * Ana sayfadaki toplam, okunan ve okunmakta olan kitap sayılarını getirir.
     */
    fun getHomeStats(onResult: (HomeStats) -> Unit) {
        databaseExecutor.execute {
            val totalCount = bookDao.getTotalBookCount()
            val completedCount = bookDao.getBookCountByStatus(Book.STATUS_COMPLETED)
            val readingCount = bookDao.getBookCountByStatus(Book.STATUS_READING)
            val stats = HomeStats(totalCount, completedCount, readingCount)

            mainHandler.post {
                onResult(stats)
            }
        }
    }

    /**
     * Veritabanındaki tüm kitapları getirir.
     */
    fun getAllBooks(onResult: (List<Book>) -> Unit) {
        databaseExecutor.execute {
            val bookList = bookDao.getAllBooks()
            mainHandler.post {
                onResult(bookList)
            }
        }
    }

    /**
     * ID bilgisine göre tek bir kitabı getirir.
     */
    fun getBookById(bookId: Int, onResult: (Book?) -> Unit) {
        databaseExecutor.execute {
            val book = bookDao.getBookById(bookId)
            mainHandler.post {
                onResult(book)
            }
        }
    }

    /**
     * Yeni kitap ekler ve işlem bitince haber verir.
     */
    fun insertBook(book: Book, onComplete: () -> Unit) {
        databaseExecutor.execute {
            bookDao.insertBook(book)
            mainHandler.post {
                onComplete()
            }
        }
    }

    /**
     * Var olan bir kitabı günceller ve işlem bitince haber verir.
     */
    fun updateBook(book: Book, onComplete: () -> Unit) {
        databaseExecutor.execute {
            bookDao.updateBook(book)
            mainHandler.post {
                onComplete()
            }
        }
    }

    /**
     * Kitabı siler ve işlem bitince haber verir.
     */
    fun deleteBook(book: Book, onComplete: () -> Unit) {
        databaseExecutor.execute {
            bookDao.deleteBook(book)
            mainHandler.post {
                onComplete()
            }
        }
    }
}
