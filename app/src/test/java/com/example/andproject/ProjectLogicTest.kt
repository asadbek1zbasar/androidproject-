package com.example.andproject

import org.junit.Assert.*
import org.junit.Test

class ProjectLogicTest {
    @Test fun stockBoundariesAreCorrect() {
        assertEquals("Out of stock", Product("a", "Pen", 0).stockLabel)
        assertTrue(Product("b", "Book", 3).isLowStock)
        assertFalse(Product("c", "Bag", 4).isLowStock)
    }

    @Test(expected = IllegalArgumentException::class)
    fun negativeStockIsRejected() { Product("a", "Pen", -1) }

    @Test(expected = IllegalArgumentException::class)
    fun blankNamesAreRejected() { Product("a", "   ", 1) }

    @Test fun summaryCountsLowStock() {
        val result = listOf(Product("a", "Pen", 0), Product("b", "Book", 8)).summary()
        assertEquals(InventorySummary(2, 1), result)
    }

    @Test fun csvEscapesCommasQuotesAndLineBreaks() {
        val csv = CsvExporter.encode(listOf(Product("a", "Pen, \"blue\"\nlarge", 2)))
        assertTrue(csv.contains("\"Pen, \"\"blue\"\"\nlarge\",2"))
    }

    @Test fun csvKeepsKazakhTextAndPreventsFormulas() {
        val csv = CsvExporter.encode(listOf(Product("a", "Қалам", 2), Product("b", "=1+1", 1)))
        assertTrue(csv.startsWith("\uFEFFid,name,quantity,category,image_url\r\n"))
        assertTrue(csv.contains("Қалам"))
        assertTrue(csv.contains("\"'=1+1\""))
    }

    @Test fun emptyCsvStillHasHeader() {
        assertEquals("\uFEFFid,name,quantity,category,image_url\r\n", CsvExporter.encode(emptyList()))
    }
}