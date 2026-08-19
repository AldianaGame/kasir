package com.example.ui.pos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.ProductEntity
import com.example.data.model.SaleTransactionEntity
import com.example.data.repository.PosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CartItemState(
    val product: ProductEntity,
    val quantity: Int
) {
    val subtotal: Double = product.sellPrice * quantity
    val subtotalCost: Double = product.costPrice * quantity
    val subtotalMargin: Double = subtotal - subtotalCost
}

data class PosUiState(
    val searchQuery: String = "",
    val selectedCategory: String = "Semua",
    val cart: List<CartItemState> = emptyList(),
    val discount: Double = 0.0,
    val paymentMethod: String = "Tunai",
    val cashReceived: Double = 0.0,
    val customerName: String = "",
    val notes: String = "",
    val isCheckoutSheetOpen: Boolean = false,
    val completedTransaction: SaleTransactionEntity? = null,
    val completedCartItems: List<CartItemState> = emptyList(),
    val isReceiptDialogOpen: Boolean = false,
    val isBarcodeScannerOpen: Boolean = false,
    val lastScannedBarcode: String? = null,
    val lastScannedProduct: ProductEntity? = null,
    val scanResultMessage: String? = null,
    val isScanSuccess: Boolean = false
) {
    val subtotalGross: Double = cart.sumOf { it.subtotal }
    val totalHpp: Double = cart.sumOf { it.subtotalCost }
    val totalPayable: Double = (subtotalGross - discount).coerceAtLeast(0.0)
    val totalMargin: Double = totalPayable - totalHpp
    val marginPercentage: Double = if (totalPayable > 0) (totalMargin / totalPayable) * 100.0 else 0.0
    val totalCartItemsCount: Int = cart.sumOf { it.quantity }
    val changeAmount: Double = if (paymentMethod == "Tunai" && cashReceived >= totalPayable) cashReceived - totalPayable else 0.0
    val isPaymentSufficient: Boolean = paymentMethod != "Tunai" || cashReceived >= totalPayable
}

class PosViewModel(
    private val repository: PosRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PosUiState())
    val uiState: StateFlow<PosUiState> = _uiState.asStateFlow()

    val products: StateFlow<List<ProductEntity>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<String>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredProducts: StateFlow<List<ProductEntity>> = combine(
        products,
        _uiState
    ) { allProds, state ->
        allProds.filter { prod ->
            val matchQuery = state.searchQuery.isBlank() ||
                    prod.name.contains(state.searchQuery, ignoreCase = true) ||
                    prod.barcode.contains(state.searchQuery, ignoreCase = true) ||
                    prod.category.contains(state.searchQuery, ignoreCase = true)
            val matchCat = state.selectedCategory == "Semua" || prod.category.equals(state.selectedCategory, ignoreCase = true)
            matchQuery && matchCat
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun selectCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun addToCart(product: ProductEntity) {
        val currentCart = _uiState.value.cart.toMutableList()
        val index = currentCart.indexOfFirst { it.product.id == product.id }
        if (index >= 0) {
            val item = currentCart[index]
            if (item.quantity < product.stock) {
                currentCart[index] = item.copy(quantity = item.quantity + 1)
            }
        } else {
            if (product.stock > 0) {
                currentCart.add(CartItemState(product = product, quantity = 1))
            }
        }
        _uiState.value = _uiState.value.copy(cart = currentCart)
    }

    fun removeFromCart(productId: Long) {
        val currentCart = _uiState.value.cart.filter { it.product.id != productId }
        _uiState.value = _uiState.value.copy(cart = currentCart)
    }

    fun updateQuantity(productId: Long, newQty: Int) {
        if (newQty <= 0) {
            removeFromCart(productId)
            return
        }
        val currentCart = _uiState.value.cart.map {
            if (it.product.id == productId) {
                val clamped = newQty.coerceAtMost(it.product.stock)
                it.copy(quantity = clamped)
            } else it
        }
        _uiState.value = _uiState.value.copy(cart = currentCart)
    }

    fun clearCart() {
        _uiState.value = _uiState.value.copy(
            cart = emptyList(),
            discount = 0.0,
            cashReceived = 0.0,
            customerName = "",
            notes = "",
            isCheckoutSheetOpen = false
        )
    }

    fun setDiscount(amount: Double) {
        _uiState.value = _uiState.value.copy(discount = amount)
    }

    fun setPaymentMethod(method: String) {
        _uiState.value = _uiState.value.copy(paymentMethod = method)
    }

    fun setCashReceived(amount: Double) {
        _uiState.value = _uiState.value.copy(cashReceived = amount)
    }

    fun setCustomerName(name: String) {
        _uiState.value = _uiState.value.copy(customerName = name)
    }

    fun setNotes(notes: String) {
        _uiState.value = _uiState.value.copy(notes = notes)
    }

    fun openCheckoutSheet() {
        if (_uiState.value.cart.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(
                isCheckoutSheetOpen = true,
                cashReceived = _uiState.value.totalPayable
            )
        }
    }

    fun closeCheckoutSheet() {
        _uiState.value = _uiState.value.copy(isCheckoutSheetOpen = false)
    }

    fun openBarcodeScanner() {
        _uiState.value = _uiState.value.copy(
            isBarcodeScannerOpen = true,
            scanResultMessage = null,
            lastScannedProduct = null
        )
    }

    fun closeBarcodeScanner() {
        _uiState.value = _uiState.value.copy(
            isBarcodeScannerOpen = false,
            scanResultMessage = null,
            lastScannedProduct = null
        )
    }

    fun clearScanMessage() {
        _uiState.value = _uiState.value.copy(
            scanResultMessage = null,
            lastScannedProduct = null
        )
    }

    /**
     * Handles a barcode scanned from the camera or entered manually.
     * Looks up product by exact barcode, or falling back to ID or catalog match.
     * If found and in stock, adds 1 unit to cart and sets success message.
     */
    fun onBarcodeScanned(
        rawBarcode: String,
        autoAddToCart: Boolean = true,
        onResult: (Boolean, String, ProductEntity?) -> Unit = { _, _, _ -> }
    ) {
        val trimmed = rawBarcode.trim()
        if (trimmed.isBlank()) return

        viewModelScope.launch {
            // First check database by exact barcode
            var product = repository.getProductByBarcode(trimmed)

            // Fallback: search in current in-memory products by barcode or ID
            if (product == null) {
                product = products.value.find { 
                    it.barcode.equals(trimmed, ignoreCase = true) || 
                    it.id.toString() == trimmed ||
                    (trimmed.length >= 4 && it.barcode.endsWith(trimmed))
                }
            }

            if (product != null) {
                if (product.stock > 0) {
                    if (autoAddToCart) {
                        addToCart(product)
                    }
                    val msg = "Berhasil: ${product.name} dimasukkan ke keranjang"
                    _uiState.value = _uiState.value.copy(
                        lastScannedBarcode = trimmed,
                        lastScannedProduct = product,
                        scanResultMessage = msg,
                        isScanSuccess = true
                    )
                    onResult(true, msg, product)
                } else {
                    val msg = "Peringatan: ${product.name} stok habis (0 pcs)!"
                    _uiState.value = _uiState.value.copy(
                        lastScannedBarcode = trimmed,
                        lastScannedProduct = product,
                        scanResultMessage = msg,
                        isScanSuccess = false
                    )
                    onResult(false, msg, product)
                }
            } else {
                // If not found, update search query so user can see related products or add it
                _uiState.value = _uiState.value.copy(
                    searchQuery = trimmed,
                    lastScannedBarcode = trimmed,
                    lastScannedProduct = null,
                    scanResultMessage = "Barcode '$trimmed' tidak ditemukan di katalog produk",
                    isScanSuccess = false
                )
                onResult(false, "Barcode '$trimmed' tidak ditemukan", null)
            }
        }
    }

    fun dismissReceiptDialog() {
        _uiState.value = _uiState.value.copy(
            isReceiptDialogOpen = false,
            completedTransaction = null,
            completedCartItems = emptyList()
        )
    }

    fun processPayment(onSuccess: (SaleTransactionEntity) -> Unit = {}) {
        val state = _uiState.value
        if (state.cart.isEmpty()) return

        val repoCartItems = state.cart.map {
            PosRepository.CartItem(product = it.product, quantity = it.quantity)
        }

        viewModelScope.launch {
            val completed = repository.processCheckout(
                cartItems = repoCartItems,
                discount = state.discount,
                paymentMethod = state.paymentMethod,
                amountPaid = if (state.paymentMethod == "Tunai") state.cashReceived else state.totalPayable,
                customerName = state.customerName,
                notes = state.notes
            )

            val currentItems = state.cart.toList()
            _uiState.value = _uiState.value.copy(
                cart = emptyList(),
                discount = 0.0,
                cashReceived = 0.0,
                customerName = "",
                notes = "",
                isCheckoutSheetOpen = false,
                completedTransaction = completed,
                completedCartItems = currentItems,
                isReceiptDialogOpen = true
            )
            onSuccess(completed)
        }
    }

    class Factory(private val repository: PosRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PosViewModel(repository) as T
        }
    }
}
