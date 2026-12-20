package com.example.kitaptakipsistemi

import com.example.kitaptakipsistemi.model.Book
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Book model sınıfının ilerleme yüzdesi hesaplamasını doğrulayan birim testleri.
 */
class BookTest {

    @Test
    fun progressPercent_calculatesCorrectly() {
        val book = Book(
            title = "Kürk Mantolu Madonna",
            author = "Sabahattin Ali",
            totalPages = 160,
            readPages = 80,
            status = Book.STATUS_READING
        )
        assertEquals(50, book.getProgressPercent())
    }

    @Test
    fun progressPercent_handlesZeroAndFullPages() {
        val unread = Book(title = "A", author = "B", totalPages = 200, readPages = 0, status = Book.STATUS_TO_READ)
        val completed = Book(title = "A", author = "B", totalPages = 200, readPages = 200, status = Book.STATUS_COMPLETED)
        val zeroTotal = Book(title = "A", author = "B", totalPages = 0, readPages = 0, status = Book.STATUS_TO_READ)

        assertEquals(0, unread.getProgressPercent())
        assertEquals(100, completed.getProgressPercent())
        assertEquals(0, zeroTotal.getProgressPercent())
    }
}
