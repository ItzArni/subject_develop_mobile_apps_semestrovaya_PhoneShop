package ru.kemsu.phoneshop.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ru.kemsu.phoneshop.data.*

data class CatalogUiState(
    val rows: List<Line> = emptyList(), val brands: List<String> = emptyList(),
    val query: String = "", val brand: String = "", val sync: Sync = Sync.Loading,
    val hasCache: Boolean = false
)
data class DetailUiState(val line: Line?, val loading: Boolean)
data class CartUiState(val lines: List<Line> = emptyList(), val busy: Boolean = false) {
    val total = lines.sumOf { it.phone.cents * it.quantity }
    val count = lines.sumOf { it.quantity }
    val valid = lines.isNotEmpty() && lines.all { it.quantity <= it.phone.stock }
}
data class HistoryUiState(val orders: List<Receipt> = emptyList(), val loading: Boolean = true)

class ShopViewModel(private val shop: ShopRepository, private val saved: SavedStateHandle) : ViewModel() {
    private val sharing = SharingStarted.WhileSubscribed(5000)
    private val query = saved.getStateFlow("query", "")
    private val brand = saved.getStateFlow("brand", "")
    private val busy = MutableStateFlow(false)
    val message = MutableStateFlow<String?>(null)
    private val rows = shop.catalog.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val catalog = combine(rows, query, brand, shop.sync) { data, search, filter, sync ->
        val phones = data.orEmpty()
        CatalogUiState(
            phones.filter {
                (filter.isEmpty() || it.phone.brand == filter) &&
                    "${it.phone.brand} ${it.phone.title}".contains(search.trim(), ignoreCase = true)
            },
            phones.map { it.phone.brand }.distinct().sorted(), search, filter,
            if (data == null) Sync.Loading else sync, phones.isNotEmpty()
        )
    }.stateIn(viewModelScope, sharing, CatalogUiState())

    fun detail(id: Int) = combine(rows, shop.sync) { data, sync ->
        DetailUiState(data?.find { it.phone.id == id }, data == null || sync == Sync.Loading)
    }

    val cart = combine(rows, busy) { data, saving ->
        CartUiState(data.orEmpty().filter { it.quantity > 0 }, saving)
    }.stateIn(viewModelScope, sharing, CartUiState())

    val history = shop.history.map { HistoryUiState(it, false) }
        .stateIn(viewModelScope, sharing, HistoryUiState())

    init { refresh() }

    fun refresh() { viewModelScope.launch { shop.refresh() } }
    fun search(value: String) { saved["query"] = value }
    fun filter(value: String) { saved["brand"] = value }
    fun change(id: Int, delta: Int) = write { shop.change(id, delta) }
    fun checkout(lines: List<Line>) = write {
        shop.checkout(lines)
        message.value = "Заказ сохранён в разделе «Заказы»"
    }

    private fun write(block: suspend () -> Unit) {
        if (busy.value) return
        busy.value = true
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message.value = "Не удалось сохранить изменения. Проверьте корзину."
            } finally {
                busy.value = false
            }
        }
    }
}
