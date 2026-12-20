package com.example.kitaptakipsistemi.activity

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.ProgressBar
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.kitaptakipsistemi.R
import com.example.kitaptakipsistemi.data.BookRepository
import com.example.kitaptakipsistemi.model.Book
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/**
 * Kitap detay ve sayfa takip ekranı.
 * Kullanıcının kitabın bilgilerini görmesini, okuduğu sayfayı güncellemesini,
 * okuma durumunu değiştirmesini ve kitabı silmesini sağlar.
 */
class BookDetailActivity : AppCompatActivity() {

    companion object {
        // Intent ile gönderilen kitap ID anahtarı
        const val EXTRA_BOOK_ID = "extra_book_id"
    }

    private lateinit var bookRepository: BookRepository
    private var currentBook: Book? = null
    private var isUpdatingStatusUi = false

    private lateinit var tvDetailStatusBadge: TextView
    private lateinit var tvDetailTitle: TextView
    private lateinit var tvDetailAuthor: TextView
    private lateinit var tvDetailProgressPercent: TextView
    private lateinit var pbDetailProgress: ProgressBar
    private lateinit var tvDetailReadPages: TextView
    private lateinit var tvDetailTotalPages: TextView
    private lateinit var tilUpdateReadPages: TextInputLayout
    private lateinit var etUpdateReadPages: TextInputEditText
    private lateinit var btnUpdatePages: MaterialButton
    private lateinit var rgDetailStatus: RadioGroup
    private lateinit var btnDeleteBook: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_detail)

        bookRepository = BookRepository(this)

        // Üst çubuktaki geri butonunu ayarla
        val toolbar: MaterialToolbar = findViewById(R.id.toolbarBookDetail)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        // Görsel bileşenleri bağla
        tvDetailStatusBadge = findViewById(R.id.tvDetailStatusBadge)
        tvDetailTitle = findViewById(R.id.tvDetailTitle)
        tvDetailAuthor = findViewById(R.id.tvDetailAuthor)
        tvDetailProgressPercent = findViewById(R.id.tvDetailProgressPercent)
        pbDetailProgress = findViewById(R.id.pbDetailProgress)
        tvDetailReadPages = findViewById(R.id.tvDetailReadPages)
        tvDetailTotalPages = findViewById(R.id.tvDetailTotalPages)
        tilUpdateReadPages = findViewById(R.id.tilUpdateReadPages)
        etUpdateReadPages = findViewById(R.id.etUpdateReadPages)
        btnUpdatePages = findViewById(R.id.btnUpdatePages)
        rgDetailStatus = findViewById(R.id.rgDetailStatus)
        btnDeleteBook = findViewById(R.id.btnDeleteBook)

        // Intent ile gelen kitap ID değerini al
        val bookId = intent.getIntExtra(EXTRA_BOOK_ID, -1)
        if (bookId == -1) {
            Toast.makeText(this, R.string.msg_book_not_found, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Kitabı veritabanından yükle
        loadBookDetails(bookId)

        // Sayfayı Güncelle butonuna tıklandığında okunan sayfa sayısını kaydet
        btnUpdatePages.setOnClickListener {
            updateReadPages()
        }

        // Okuma durumu RadioGroup değiştiğinde veritabanını güncelle
        rgDetailStatus.setOnCheckedChangeListener { _, checkedId ->
            if (isUpdatingStatusUi) return@setOnCheckedChangeListener

            val newStatus = when (checkedId) {
                R.id.rbDetailReading -> Book.STATUS_READING
                R.id.rbDetailCompleted -> Book.STATUS_COMPLETED
                else -> Book.STATUS_TO_READ
            }
            updateReadingStatus(newStatus)
        }

        // Kitabı Sil butonuna tıklandığında onay penceresi göster
        btnDeleteBook.setOnClickListener {
            currentBook?.let { book ->
                showDeleteConfirmationDialog(book)
            }
        }
    }

    /**
     * ID değerine göre kitabı veritabanından getirip ekrana yansıtır.
     */
    private fun loadBookDetails(bookId: Int) {
        bookRepository.getBookById(bookId) { book ->
            if (book == null) {
                Toast.makeText(this, R.string.msg_book_not_found, Toast.LENGTH_SHORT).show()
                finish()
                return@getBookById
            }
            currentBook = book
            displayBook(book)
        }
    }

    /**
     * Kitap bilgilerini ve otomatik hesaplanan ilerleme yüzdesini ekranda gösterir.
     */
    private fun displayBook(book: Book) {
        val progressPercent = book.getProgressPercent()

        tvDetailTitle.text = book.title
        tvDetailAuthor.text = book.author
        tvDetailStatusBadge.text = book.status
        tvDetailReadPages.text = book.readPages.toString()
        tvDetailTotalPages.text = book.totalPages.toString()
        tvDetailProgressPercent.text = getString(R.string.progress_percent_format, progressPercent)
        pbDetailProgress.progress = progressPercent
        etUpdateReadPages.setText(book.readPages.toString())

        // Okuma durumuna göre etiket rengini güncelle
        val (bgColorRes, textColorRes) = when (book.status) {
            Book.STATUS_COMPLETED -> Pair(R.color.status_completed_bg, R.color.status_completed_text)
            Book.STATUS_READING -> Pair(R.color.status_reading_bg, R.color.status_reading_text)
            else -> Pair(R.color.status_to_read_bg, R.color.status_to_read_text)
        }

        val badgeBackground = tvDetailStatusBadge.background.mutate()
        if (badgeBackground is GradientDrawable) {
            badgeBackground.setColor(ContextCompat.getColor(this, bgColorRes))
        }
        tvDetailStatusBadge.setTextColor(ContextCompat.getColor(this, textColorRes))

        // RadioButton seçimini dinleyiciyi tetiklemeden güncelle
        isUpdatingStatusUi = true
        when (book.status) {
            Book.STATUS_READING -> rgDetailStatus.check(R.id.rbDetailReading)
            Book.STATUS_COMPLETED -> rgDetailStatus.check(R.id.rbDetailCompleted)
            else -> rgDetailStatus.check(R.id.rbDetailToRead)
        }
        isUpdatingStatusUi = false
    }

    /**
     * Kullanıcının girdiği yeni okunan sayfa sayısını doğrular ve veritabanında günceller.
     */
    private fun updateReadPages() {
        val book = currentBook ?: return
        tilUpdateReadPages.error = null

        val readPagesText = etUpdateReadPages.text?.toString()?.trim().orEmpty()
        if (readPagesText.isEmpty()) {
            tilUpdateReadPages.error = getString(R.string.error_empty_read_pages)
            return
        }

        val newReadPages = readPagesText.toIntOrNull()
        if (newReadPages == null || newReadPages < 0) {
            tilUpdateReadPages.error = getString(R.string.error_negative_pages)
            return
        }

        if (newReadPages > book.totalPages) {
            tilUpdateReadPages.error = getString(R.string.error_read_exceeds_total)
            return
        }

        // Sayfa sayısına göre okuma durumunu otomatik uyumlu hale getir
        val updatedStatus = when {
            newReadPages == book.totalPages -> Book.STATUS_COMPLETED
            newReadPages > 0 -> Book.STATUS_READING
            else -> Book.STATUS_TO_READ
        }

        val updatedBook = book.copy(
            readPages = newReadPages,
            status = updatedStatus
        )

        bookRepository.updateBook(updatedBook) {
            currentBook = updatedBook
            displayBook(updatedBook)
            Toast.makeText(this, R.string.msg_pages_updated, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Kullanıcının seçtiği yeni okuma durumunu veritabanına kaydeder.
     * Durum "Okundu" olarak işaretlendiğinde okunan sayfa sayısı toplam sayfa sayısına eşitlenir.
     */
    private fun updateReadingStatus(newStatus: String) {
        val book = currentBook ?: return
        if (book.status == newStatus) return

        val updatedReadPages = if (newStatus == Book.STATUS_COMPLETED) {
            book.totalPages
        } else {
            book.readPages
        }

        val updatedBook = book.copy(
            readPages = updatedReadPages,
            status = newStatus
        )

        bookRepository.updateBook(updatedBook) {
            currentBook = updatedBook
            displayBook(updatedBook)
            Toast.makeText(this, R.string.msg_status_updated, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Silme işleminden önce emin misiniz şeklinde onay penceresi gösterir.
     */
    private fun showDeleteConfirmationDialog(book: Book) {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_delete_title)
            .setMessage(getString(R.string.dialog_delete_message, book.title))
            .setPositiveButton(R.string.dialog_confirm_delete) { _, _ ->
                bookRepository.deleteBook(book) {
                    Toast.makeText(this, R.string.msg_book_deleted, Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .setNegativeButton(R.string.dialog_cancel, null)
            .show()
    }
}
