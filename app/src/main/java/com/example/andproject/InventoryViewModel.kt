package com.example.andproject

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import retrofit2.HttpException
import java.io.IOException
import java.util.UUID

class InventoryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = InventoryRepository(AppDatabase.get(application).productDao())
    private val settings = SettingsRepository(application)
    private val catalogRepository = CatalogRepository()
    private val messages = Channel<String>(Channel.BUFFERED)
    val events = messages.receiveAsFlow()

    val products = repository.products
        .map<List<Product>, List<Product>?> { it }
        .catch {
            messages.send("Could not read inventory. Close and reopen the app.")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val darkTheme = settings.darkTheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()
    private val _catalog = MutableStateFlow<CatalogState>(CatalogState.Loading)
    val catalog = _catalog.asStateFlow()
    private var catalogJob: Job? = null
    var lastQuery = ""
        private set

    init { loadCatalog() }

    private fun action(block: suspend () -> String) {
        if (_busy.value) return
        _busy.value = true
        viewModelScope.launch {
            try {
                messages.send(block())
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                messages.send("Action failed. ${error.localizedMessage ?: "Please try again."}")
            } finally {
                _busy.value = false
            }
        }
    }

    fun save(
        existing: Product?, name: String, quantity: Int, category: String,
        onSaved: () -> Unit
    ) = action {
        require(name.isNotBlank() && quantity >= 0) { "Check the name and quantity." }
        val product = Product(
            id = existing?.id ?: UUID.randomUUID().toString(),
            name = name.trim(), quantity = quantity, category = category.trim(),
            imageUrl = existing?.imageUrl.orEmpty()
        )
        val saved = if (existing == null) repository.add(product) else repository.update(product)
        check(saved) { "Product no longer exists." }
        onSaved()
        "Product saved"
    }

    fun sell(id: String) = action {
        if (repository.sell(id)) "Sale recorded" else "No stock available"
    }

    fun restock(id: String) = action {
        if (repository.restock(id)) "One unit added" else "Cannot increase this quantity"
    }

    fun delete(product: Product, onDeleted: () -> Unit) = action {
        check(repository.delete(product)) { "Product no longer exists." }
        onDeleted()
        "Product deleted"
    }

    fun importProduct(product: ApiProduct) = action {
        val saved = repository.add(Product(
            id = "api-${product.id}", name = product.title,
            quantity = 0, category = product.category, imageUrl = product.thumbnail
        ))
        if (saved) "Added with 0 units. Restock to enter your own quantity."
        else "This catalogue product is already in your inventory"
    }

    fun setDarkTheme(enabled: Boolean) = action {
        settings.setDarkTheme(enabled)
        "Theme preference saved"
    }

    fun loadCatalog(query: String = "") {
        lastQuery = query.trim()
        val requestedQuery = lastQuery
        catalogJob?.cancel()
        _catalog.value = CatalogState.Loading
        catalogJob = viewModelScope.launch {
            try {
                val result = catalogRepository.load(requestedQuery)
                _catalog.value = if (result.isEmpty()) CatalogState.Empty
                else CatalogState.Success(result)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                val message = when (error) {
                    is IOException -> "Cannot connect. Check your internet and try again."
                    is HttpException -> "Server error (${error.code()}). Please retry."
                    else -> "Could not load the catalogue. Please retry."
                }
                _catalog.value = CatalogState.Error(message)
            }
        }
    }

    fun retryCatalog() = loadCatalog(lastQuery)

    fun exportCsv(uri: Uri) = action {
        val snapshot = repository.snapshot()
        withContext(Dispatchers.IO) {
            val resolver = getApplication<Application>().contentResolver
            val stream = resolver.openOutputStream(uri, "wt")
                ?: throw IOException("Cannot open the selected file.")
            stream.bufferedWriter(Charsets.UTF_8).use { it.write(CsvExporter.encode(snapshot)) }
        }
        "Exported ${snapshot.size} products"
    }
}