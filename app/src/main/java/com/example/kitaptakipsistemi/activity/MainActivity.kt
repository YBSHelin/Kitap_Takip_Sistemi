package com.example.kitaptakipsistemi.activity

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.kitaptakipsistemi.R
import com.example.kitaptakipsistemi.data.BookRepository
import com.google.android.material.button.MaterialButton

/**
 * Uygulamanın açılış ekranı (Ana Sayfa).
 * Toplam kitap sayısı, okunan kitap sayısı ve okunmakta olan kitap sayısını gösterir.
 * Kullanıcı buradan kitap listesine veya kitap ekleme ekranına geçebilir.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var bookRepository: BookRepository
    private lateinit var tvTotalBookCount: TextView
    private lateinit var tvCompletedBookCount: TextView
    private lateinit var tvReadingBookCount: TextView
    private lateinit var btnViewBooks: MaterialButton
    private lateinit var btnAddBook: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bookRepository = BookRepository(this)

        // XML arayüzündeki bileşenleri koda bağla
        tvTotalBookCount = findViewById(R.id.tvTotalBookCount)
        tvCompletedBookCount = findViewById(R.id.tvCompletedBookCount)
        tvReadingBookCount = findViewById(R.id.tvReadingBookCount)
        btnViewBooks = findViewById(R.id.btnViewBooks)
        btnAddBook = findViewById(R.id.btnAddBook)

        // Kitaplarımı Gör butonuna basıldığında Kitap Listesi ekranına geçiş yap
        btnViewBooks.setOnClickListener {
            val intent = Intent(this, BookListActivity::class.java)
            startActivity(intent)
        }

        // Kitap Ekle butonuna basıldığında Kitap Ekleme ekranına geçiş yap
        btnAddBook.setOnClickListener {
            val intent = Intent(this, AddBookActivity::class.java)
            startActivity(intent)
        }
    }

    /**
     * Başka bir ekrandan ana sayfaya geri dönüldüğünde istatistikleri güncel tutar.
     */
    override fun onResume() {
        super.onResume()
        loadStatistics()
    }

    /**
     * Veritabanından kitap sayılarını okuyup ekrandaki kartlara yazar.
     */
    private fun loadStatistics() {
        bookRepository.getHomeStats { stats ->
            tvTotalBookCount.text = stats.totalCount.toString()
            tvCompletedBookCount.text = stats.completedCount.toString()
            tvReadingBookCount.text = stats.readingCount.toString()
        }
    }
}
