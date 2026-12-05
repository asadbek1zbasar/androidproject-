package com.example.andproject

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE")
    fun observeProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE")
    suspend fun getAll(): List<Product>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(product: Product): Long

    @Update
    suspend fun update(product: Product): Int

    @Delete
    suspend fun delete(product: Product): Int

    @Query("UPDATE products SET quantity = quantity - 1 WHERE id = :id AND quantity > 0")
    suspend fun sell(id: String): Int

    @Query("UPDATE products SET quantity = quantity + 1 WHERE id = :id AND quantity < 2147483647")
    suspend fun restock(id: String): Int
}

@Database(entities = [Product::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "qoyma_inventory.db"
            ).build().also { instance = it }
        }
    }
}