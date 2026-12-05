package com.example.andproject

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class ApiProduct(
    val id: Int,
    val title: String,
    val category: String,
    val thumbnail: String
)

data class ProductsResponse(val products: List<ApiProduct>)

interface ProductApi {
    @GET("products")
    suspend fun products(@Query("limit") limit: Int = 30): ProductsResponse

    @GET("products/search")
    suspend fun search(
        @Query("q") query: String,
        @Query("limit") limit: Int = 30
    ): ProductsResponse
}

class CatalogRepository(private val api: ProductApi = createApi()) {
    suspend fun load(query: String): List<ApiProduct> {
        return if (query.isBlank()) api.products().products
        else api.search(query.trim()).products
    }

    companion object {
        private fun createApi(): ProductApi = Retrofit.Builder()
            .baseUrl("https://dummyjson.com/")
            .client(OkHttpClient.Builder().callTimeout(20, TimeUnit.SECONDS).build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ProductApi::class.java)
    }
}

sealed interface CatalogState {
    data object Loading : CatalogState
    data class Success(val products: List<ApiProduct>) : CatalogState
    data object Empty : CatalogState
    data class Error(val message: String) : CatalogState
}