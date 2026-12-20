package com.example.kitaptakipsistemi.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kitaptakipsistemi.R
import com.example.kitaptakipsistemi.adapter.BookAdapter
import com.example.kitaptakipsistemi.data.BookRepository
import com.example.kitaptakipsistemi.model.Book
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton

/**
 * Eklenen tüm kitapların RecyclerView kullanılarak listelendiği ekran.
 * Kullanıcı bir kitaba tıklayarak detay ekranına geçebilir veya silme ikonuyla kitabı silebilir.
 */
class BookListActivity : AppCompatActivity() {

    private lateinit var bookRepository: BookRepository
    private lateinit var bookAdapter: BookAdapter
    private lateinit var rvBooks: RecyclerView
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var fabAddBook: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_list)

        bookRepository = BookRepository(this)

        // Üst çubuktaki geri butonunu ayarla
        val toolbar: MaterialToolbar = findViewById(R.id.toolbarBookList)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        rvBooks = findViewById(R.id.rvBooks)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)
        fabAddBook = findViewById(R.id.fabAddBook)

        // RecyclerView için Adapter ve yerleşim yöneticisini (LinearLayoutManager) ayarla
        bookAdapter = BookAdapter(
            onBookClick = { selectedBook ->
                // Seçilen kitabın ID bilgisini Intent ile detay ekranına gönder
                val intent = Intent(this, BookDetailActivity::class.java)
                intent.putExtra(BookDetailActivity.EXTRA_BOOK_ID, selectedBook.id)
                startActivity(intent)
            },
            onDeleteClick = { bookToDelete ->
                showDeleteConfirmationDialog(bookToDelete)
            }
        )

        rvBooks.layoutManager = LinearLayoutManager(this)
        rvBooks.adapter = bookAdapter

        // Sağ alttaki "+" butonuna basınca kitap ekleme ekranını aç
        fabAddBook.setOnClickListener {
            val intent = Intent(this, AddBookActivity::class.java)
            startActivity(intent)
        }
    }

    /**
     * Detay veya kitap ekleme ekranından geri dönüldüğünde listeyi veritabanından yeniler.
     */
    override fun onResume() {
        super.onResume()
        loadBooks()
    }

    /**
     * Tüm kitapları veritabanından çeker ve RecyclerView üzerinde gösterir.
     */
    private fun loadBooks() {
        bookRepository.getAllBooks { bookList ->
            bookAdapter.updateBooks(bookList)

            // Liste boşsa bilgilendirme mesajını göster
            if (bookList.isEmpty()) {
                rvBooks.visibility = View.GONE
                layoutEmptyState.visibility = View.VISIBLE
            } else {
                rvBooks.visibility = View.VISIBLE
                layoutEmptyState.visibility = View.GONE
            }
        }
    }

    /**
     * Kitap silme işleminden önce kullanıcıdan onay isteyen pencereyi gösterir.
     */
    private fun showDeleteConfirmationDialog(book: Book) {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_delete_title)
            .setMessage(getString(R.string.dialog_delete_message, book.title))
            .setPositiveButton(R.string.dialog_confirm_delete) { _, _ ->
                bookRepository.deleteBook(book) {
                    Toast.makeText(this, R.string.msg_book_deleted, Toast.LENGTH_SHORT).show()
                    loadBooks()
                }
            }
            .setNegativeButton(R.string.dialog_cancel, null)
            .show()
    }
}
