package com.example.kitaptakipsistemi

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kitaptakipsistemi.database.BookDatabase
import com.example.kitaptakipsistemi.model.Book
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Room veritabanının ekleme, listeleme, güncelleme, silme ve kalıcılık işlemlerini
 * Android emülatöründe doğrulayan test sınıfı.
 */
@RunWith(AndroidJUnit4::class)
class BookDatabaseTest {

    private lateinit var database: BookDatabase

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BookDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertListUpdateAndDeleteBook_worksCorrectly() {
        val dao = database.bookDao()

        // 1. Kitap ekleme
        val insertedId = dao.insertBook(
            Book(
                title = "Suç ve Ceza",
                author = "Fyodor Dostoyevski",
                totalPages = 680,
                readPages = 170,
                status = Book.STATUS_READING
            )
        ).toInt()

        // 2. Kitap listeleme
        val books = dao.getAllBooks()
        assertEquals(1, books.size)
        assertEquals("Suç ve Ceza", books[0].title)
        assertEquals(25, books[0].getProgressPercent())

        // 3. Kitabı Okundu olarak güncelleme
        val loaded = dao.getBookById(insertedId)
        assertNotNull(loaded)
        val completedBook = loaded!!.copy(
            readPages = loaded.totalPages,
            status = Book.STATUS_COMPLETED
        )
        dao.updateBook(completedBook)

        val updated = dao.getBookById(insertedId)!!
        assertEquals(680, updated.readPages)
        assertEquals(Book.STATUS_COMPLETED, updated.status)
        assertEquals(100, updated.getProgressPercent())
        assertEquals(1, dao.getBookCountByStatus(Book.STATUS_COMPLETED))

        // 4. Kitap silme
        dao.deleteBook(updated)
        assertEquals(0, dao.getTotalBookCount())
    }
}
