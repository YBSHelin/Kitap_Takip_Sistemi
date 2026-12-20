package com.example.kitaptakipsistemi.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.kitaptakipsistemi.model.Book

/**
 * Uygulamanın yerel Room (SQLite) veritabanı sınıfı.
 * Singleton yapısı kullanılarak uygulama boyunca tek bir veritabanı örneği oluşturulur.
 * Veriler cihaz hafızasında saklandığı için uygulama kapatılıp açıldığında silinmez.
 */
@Database(entities = [Book::class], version = 1, exportSchema = false)
abstract class BookDatabase : RoomDatabase() {

    // BookDao nesnesine erişim sağlayan soyut fonksiyon
    abstract fun bookDao(): BookDao

    companion object {
        @Volatile
        private var INSTANCE: BookDatabase? = null

        /**
         * Veritabanı örneğini döndürür; henüz oluşturulmadıysa yeni bir tane oluşturur.
         */
        fun getDatabase(context: Context): BookDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BookDatabase::class.java,
                    "kitap_takip_veritabani"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
