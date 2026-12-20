package com.example.kitaptakipsistemi.adapter

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.kitaptakipsistemi.R
import com.example.kitaptakipsistemi.model.Book

/**
 * Kitap listesini RecyclerView içinde kartlar halinde göstermek için kullanılan Adapter sınıfı.
 */
class BookAdapter(
    private val onBookClick: (Book) -> Unit,
    private val onDeleteClick: (Book) -> Unit
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    // Ekranda gösterilecek kitapların listesi
    private val books = mutableListOf<Book>()

    /**
     * Liste verisi güncellendiğinde yeni kitapları adaptöre aktarır ve ekranı yeniler.
     */
    fun updateBooks(newBookList: List<Book>) {
        books.clear()
        books.addAll(newBookList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book, parent, false)
        return BookViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        val currentBook = books[position]
        holder.bind(currentBook)
    }

    override fun getItemCount(): Int = books.size

    /**
     * Her bir kitap kartındaki görsel bileşenleri (TextView, ProgressBar vb.) tutan ViewHolder sınıfı.
     */
    inner class BookViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvBookTitle: TextView = itemView.findViewById(R.id.tvBookTitle)
        private val tvBookAuthor: TextView = itemView.findViewById(R.id.tvBookAuthor)
        private val tvBookStatus: TextView = itemView.findViewById(R.id.tvBookStatus)
        private val tvBookPages: TextView = itemView.findViewById(R.id.tvBookPages)
        private val tvBookProgressPercent: TextView = itemView.findViewById(R.id.tvBookProgressPercent)
        private val pbBookProgress: ProgressBar = itemView.findViewById(R.id.pbBookProgress)
        private val btnDeleteItem: ImageButton = itemView.findViewById(R.id.btnDeleteItem)

        fun bind(book: Book) {
            val context = itemView.context
            val progressPercent = book.getProgressPercent()

            tvBookTitle.text = book.title
            tvBookAuthor.text = book.author
            tvBookStatus.text = book.status
            tvBookPages.text = context.getString(R.string.pages_format, book.readPages, book.totalPages)
            tvBookProgressPercent.text = context.getString(R.string.progress_percent_format, progressPercent)
            pbBookProgress.progress = progressPercent

            // Okuma durumuna göre etiket (rozet) rengini ayarla
            val (bgColorRes, textColorRes) = when (book.status) {
                Book.STATUS_COMPLETED -> Pair(R.color.status_completed_bg, R.color.status_completed_text)
                Book.STATUS_READING -> Pair(R.color.status_reading_bg, R.color.status_reading_text)
                else -> Pair(R.color.status_to_read_bg, R.color.status_to_read_text)
            }

            val badgeBackground = tvBookStatus.background.mutate()
            if (badgeBackground is GradientDrawable) {
                badgeBackground.setColor(ContextCompat.getColor(context, bgColorRes))
            }
            tvBookStatus.setTextColor(ContextCompat.getColor(context, textColorRes))

            // Karta tıklandığında kitabın detay ekranını aç
            itemView.setOnClickListener {
                onBookClick(book)
            }

            // Silme butonuna tıklandığında onay penceresi açılması için bildir
            btnDeleteItem.setOnClickListener {
                onDeleteClick(book)
            }
        }
    }
}
