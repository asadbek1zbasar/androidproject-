package com.example.andproject

class InventoryRepository(private val dao: ProductDao) {
    val products = dao.observeProducts()

    suspend fun add(product: Product): Boolean = dao.insert(product) != -1L
    suspend fun update(product: Product): Boolean = dao.update(product) == 1
    suspend fun delete(product: Product): Boolean = dao.delete(product) == 1
    suspend fun sell(id: String): Boolean = dao.sell(id) == 1
    suspend fun restock(id: String): Boolean = dao.restock(id) == 1
    suspend fun snapshot(): List<Product> = dao.getAll()
}