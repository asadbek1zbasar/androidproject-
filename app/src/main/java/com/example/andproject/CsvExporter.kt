package com.example.andproject

object CsvExporter {
    private fun cell(value: String): String {
        // Prevent product names from being interpreted as spreadsheet formulas.
        val safe = if (value.trimStart().firstOrNull() in listOf('=', '+', '-', '@')) {
            "'$value"
        } else value
        return "\"${safe.replace("\"", "\"\"")}\""
    }

    fun encode(products: List<Product>): String = buildString {
        append('\uFEFF') // UTF-8 BOM helps Excel display Kazakh and Russian text.
        append("id,name,quantity,category,image_url\r\n")
        products.forEach { product ->
            append(listOf(
                cell(product.id), cell(product.name), product.quantity.toString(),
                cell(product.category), cell(product.imageUrl)
            ).joinToString(","))
            append("\r\n")
        }
    }
}