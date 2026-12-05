package com.example.andproject

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class CatalogRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var repository: CatalogRepository

    @Before fun setup() {
        server = MockWebServer()
        server.start()
        val api = Retrofit.Builder().baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(ProductApi::class.java)
        repository = CatalogRepository(api)
    }

    @After fun cleanup() { server.shutdown() }

    @Test fun downloadsAndParsesProductImages() = runBlocking {
        server.enqueue(MockResponse().setBody(
            """{"products":[{"id":1,"title":"Pen","category":"office","thumbnail":"https://example.com/p.png"}]}"""
        ))
        val result = repository.load("")
        assertEquals("Pen", result.single().title)
        assertEquals("https://example.com/p.png", result.single().thumbnail)
        assertEquals("/products?limit=30", server.takeRequest().path)
    }

    @Test fun searchUsesTheSearchEndpoint() = runBlocking {
        server.enqueue(MockResponse().setBody("""{"products":[]}"""))
        assertTrue(repository.load("  phone  ").isEmpty())
        assertEquals("/products/search?q=phone&limit=30", server.takeRequest().path)
    }

    @Test fun failedRequestCanBeRetried() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(500))
        try {
            repository.load("")
            fail("Expected an HTTP error")
        } catch (error: HttpException) {
            assertEquals(500, error.code())
        }
        server.enqueue(MockResponse().setBody("""{"products":[]}"""))
        assertTrue(repository.load("").isEmpty())
    }
}