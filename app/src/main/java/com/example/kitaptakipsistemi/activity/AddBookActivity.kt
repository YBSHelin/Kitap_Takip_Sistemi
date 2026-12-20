package com.example.kitaptakipsistemi.activity

import android.os.Bundle
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.kitaptakipsistemi.R
import com.example.kitaptakipsistemi.data.BookRepository
import com.example.kitaptakipsistemi.model.Book
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/**
 * Yeni kitap ekleme ekranı.
 * Kullanıcıdan kitap adı, yazar adı, toplam sayfa, okunan sayfa ve okuma durumunu alır.
 * Girişleri doğruladıktan sonra kitabı Room veritabanına kaydeder.
 */
class AddBookActivity : AppCompatActivity() {

    private lateinit var bookRepository: BookRepository

    private lateinit var tilBookTitle: TextInputLayout
    private lateinit var tilAuthorName: TextInputLayout
    private lateinit var tilTotalPages: TextInputLayout
    private lateinit var tilReadPages: TextInputLayout

    private lateinit var etBookTitle: TextInputEditText
    private lateinit var etAuthorName: TextInputEditText
    private lateinit var etTotalPages: TextInputEditText
    private lateinit var etReadPages: TextInputEditText
    private lateinit var rgReadingStatus: RadioGroup
    private lateinit var btnSaveBook: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_book)

        bookRepository = BookRepository(this)

        // Üst çubuktaki geri butonunu aktif et
        val toolbar: MaterialToolbar = findViewById(R.id.toolbarAddBook)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        // Form bileşenlerini bağla
        tilBookTitle = findViewById(R.id.tilBookTitle)
        tilAuthorName = findViewById(R.id.tilAuthorName)
        tilTotalPages = findViewById(R.id.tilTotalPages)
        tilReadPages = findViewById(R.id.tilReadPages)

        etBookTitle = findViewById(R.id.etBookTitle)
        etAuthorName = findViewById(R.id.etAuthorName)
        etTotalPages = findViewById(R.id.etTotalPages)
        etReadPages = findViewById(R.id.etReadPages)
        rgReadingStatus = findViewById(R.id.rgReadingStatus)
        btnSaveBook = findViewById(R.id.btnSaveBook)

        // Kullanıcı "Okundu" seçeneğini işaretlerse okunan sayfayı toplam sayfaya eşitle
        rgReadingStatus.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbCompleted) {
                val totalPagesText = etTotalPages.text?.toString()?.trim().orEmpty()
                val totalPages = totalPagesText.toIntOrNull()
                if (totalPages != null && totalPages > 0) {
                    etReadPages.setText(totalPages.toString())
                    tilReadPages.error = null
                }
            }
        }

        // Kitabı Kaydet butonuna basıldığında doğrulama ve kayıt işlemini yap
        btnSaveBook.setOnClickListener {
            saveBook()
        }
    }

    /**
     * Form alanlarını kontrol eder, hata yoksa kitabı veritabanına kaydeder.
     */
    private fun saveBook() {
        // Önceki hata mesajlarını temizle
        tilBookTitle.error = null
        tilAuthorName.error = null
        tilTotalPages.error = null
        tilReadPages.error = null

        val title = etBookTitle.text?.toString()?.trim().orEmpty()
        val author = etAuthorName.text?.toString()?.trim().orEmpty()
        val totalPagesText = etTotalPages.text?.toString()?.trim().orEmpty()
        val readPagesText = etReadPages.text?.toString()?.trim().orEmpty()

        // 1. Boş alan kontrolü
        if (title.isEmpty()) {
            tilBookTitle.error = getString(R.string.error_empty_title)
            return
        }
        if (author.isEmpty()) {
            tilAuthorName.error = getString(R.string.error_empty_author)
            return
        }
        if (totalPagesText.isEmpty()) {
            tilTotalPages.error = getString(R.string.error_empty_total_pages)
            return
        }
        if (readPagesText.isEmpty()) {
            tilReadPages.error = getString(R.string.error_empty_read_pages)
            return
        }

        // 2. Sayısal değer ve negatif kontrolü
        val totalPages = totalPagesText.toIntOrNull()
        val rawReadPages = readPagesText.toIntOrNull()

        if (totalPages == null || totalPages <= 0) {
            tilTotalPages.error = getString(R.string.error_invalid_total_pages)
            return
        }
        if (rawReadPages == null || rawReadPages < 0) {
            tilReadPages.error = getString(R.string.error_negative_pages)
            return
        }

        // 3. Okunan sayfa sayısı toplam sayfa sayısını geçmemeli
        if (rawReadPages > totalPages) {
            tilReadPages.error = getString(R.string.error_read_exceeds_total)
            return
        }

        // Seçili okuma durumunu belirle
        val selectedStatus = when (rgReadingStatus.checkedRadioButtonId) {
            R.id.rbReading -> Book.STATUS_READING
            R.id.rbCompleted -> Book.STATUS_COMPLETED
            else -> Book.STATUS_TO_READ
        }

        // Kitap "Okundu" olarak işaretlendiyse okunan sayfa sayısı toplam sayfa sayısına eşitlenir
        val finalReadPages = if (selectedStatus == Book.STATUS_COMPLETED) {
            totalPages
        } else {
            rawReadPages
        }

        val newBook = Book(
            title = title,
            author = author,
            totalPages = totalPages,
            readPages = finalReadPages,
            status = selectedStatus
        )

        // Kitabı Room veritabanına kaydet
        btnSaveBook.isEnabled = false
        bookRepository.insertBook(newBook) {
            Toast.makeText(this, R.string.msg_book_saved, Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
