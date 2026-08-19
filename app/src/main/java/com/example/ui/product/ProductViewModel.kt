package com.example.ui.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.InventoryValuation
import com.example.data.model.ProductEntity
import com.example.data.repository.PosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProductUiState(
    val searchQuery: String = "",
    val selectedCategory: String = "Semua",
    val showOnlyLowStock: Boolean = false,
    val isAddEditSheetOpen: Boolean = false,
    val editingProduct: ProductEntity? = null,
    val isRestockDialogOpen: Boolean = false,
    val restockProduct: ProductEntity? = null,
    val deleteConfirmProduct: ProductEntity? = null
)

class ProductViewModel(
    private val repository: PosRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductUiState())
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    val allProducts: StateFlow<List<ProductEntity>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<String>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inventoryValuation: StateFlow<InventoryValuation> = repository.inventoryValuation
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            InventoryValuation(0, 0, 0.0, 0.0, 0.0, 0, 0)
        )

    val filteredProducts: StateFlow<List<ProductEntity>> = combine(
        allProducts,
        _uiState
    ) { prods, state ->
        prods.filter { p ->
            val matchQuery = state.searchQuery.isBlank() ||
                    p.name.contains(state.searchQuery, ignoreCase = true) ||
                    p.barcode.contains(state.searchQuery, ignoreCase = true) ||
                    p.category.contains(state.searchQuery, ignoreCase = true)
            val matchCat = state.selectedCategory == "Semua" || p.category.equals(state.selectedCategory, ignoreCase = true)
            val matchLowStock = !state.showOnlyLowStock || p.isLowStock
            matchQuery && matchCat && matchLowStock
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun selectCategory(cat: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = cat)
    }

    fun toggleLowStockFilter() {
        _uiState.value = _uiState.value.copy(showOnlyLowStock = !_uiState.value.showOnlyLowStock)
    }

    fun openAddProduct() {
        _uiState.value = _uiState.value.copy(
            isAddEditSheetOpen = true,
            editingProduct = null
        )
    }

    fun openEditProduct(product: ProductEntity) {
        _uiState.value = _uiState.value.copy(
            isAddEditSheetOpen = true,
            editingProduct = product
        )
    }

    fun closeAddEditSheet() {
        _uiState.value = _uiState.value.copy(
            isAddEditSheetOpen = false,
            editingProduct = null
        )
    }

    fun openRestockDialog(product: ProductEntity) {
        _uiState.value = _uiState.value.copy(
            isRestockDialogOpen = true,
            restockProduct = product
        )
    }

    fun closeRestockDialog() {
        _uiState.value = _uiState.value.copy(
            isRestockDialogOpen = false,
            restockProduct = null
        )
    }

    fun confirmDelete(product: ProductEntity) {
        _uiState.value = _uiState.value.copy(deleteConfirmProduct = product)
    }

    fun dismissDeleteConfirm() {
        _uiState.value = _uiState.value.copy(deleteConfirmProduct = null)
    }

    fun saveProduct(
        id: Long,
        barcode: String,
        name: String,
        category: String,
        costPrice: Double,
        sellPrice: Double,
        stock: Int,
        minStockAlert: Int,
        unit: String
    ) {
        viewModelScope.launch {
            val entity = ProductEntity(
                id = id,
                barcode = barcode.trim(),
                name = name.trim(),
                category = category.trim().ifBlank { "Umum" },
                costPrice = costPrice,
                sellPrice = sellPrice,
                stock = stock,
                minStockAlert = minStockAlert,
                unit = unit.trim().ifBlank { "Pcs" }
            )
            if (id == 0L) {
                repository.insertProduct(entity)
            } else {
                repository.updateProduct(entity)
            }
            closeAddEditSheet()
        }
    }

    fun restock(productId: Long, addQty: Int) {
        if (addQty <= 0) return
        viewModelScope.launch {
            repository.restockProduct(productId, addQty)
            closeRestockDialog()
        }
    }

    fun deleteConfirmed() {
        val product = _uiState.value.deleteConfirmProduct ?: return
        viewModelScope.launch {
            repository.deleteProduct(product)
            dismissDeleteConfirm()
        }
    }

    class Factory(private val repository: PosRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProductViewModel(repository) as T
        }
    }
}
