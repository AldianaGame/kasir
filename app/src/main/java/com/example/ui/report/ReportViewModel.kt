package com.example.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.CategoryPerformance
import com.example.data.model.ExpenseEntity
import com.example.data.model.InventoryValuation
import com.example.data.model.MonthlyFinanceSummary
import com.example.data.model.ProductSaleStat
import com.example.data.repository.PosRepository
import com.example.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

enum class ProductStatSort {
    TOP_SELLING_QTY,      // Terlaris (Qty)
    TOP_SELLING_REVENUE,  // Omset Tertinggi
    HIGHEST_MARGIN_VALUE, // Laba Kotor Tertinggi (Rp)
    HIGHEST_MARGIN_PCT,   // Margin % Tertinggi
    LOW_STOCK,            // Stok Kritis / Menipis
    SLOW_MOVING           // Slow Moving / Kurang Laku
}

data class ReportUiState(
    val availableMonths: List<DateUtils.MonthRange> = DateUtils.getRecentMonths(12),
    val selectedMonth: DateUtils.MonthRange = DateUtils.getCurrentMonthRange(),
    val productStatSort: ProductStatSort = ProductStatSort.TOP_SELLING_QTY,
    val selectedReportTab: Int = 0 // 0: Ringkasan Margin & Omset Bulanan, 1: Statistik Produk Lengkap, 2: Kategori & Inventaris
)

@OptIn(ExperimentalCoroutinesApi::class)
class ReportViewModel(
    private val repository: PosRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    private val selectedMonthRange = MutableStateFlow(DateUtils.getCurrentMonthRange())

    val monthlyFinanceSummary: StateFlow<MonthlyFinanceSummary> = selectedMonthRange
        .flatMapLatest { month ->
            repository.getMonthlyFinanceSummary(month)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            MonthlyFinanceSummary(
                yearMonth = "",
                monthDisplay = "",
                startTimestamp = 0,
                endTimestamp = 0,
                omset = 0.0,
                hpp = 0.0,
                grossMargin = 0.0,
                grossMarginPercentage = 0.0,
                totalExpenses = 0.0,
                netProfit = 0.0,
                netMarginPercentage = 0.0,
                totalTransactionsCount = 0,
                totalItemsSold = 0,
                averageTicketSize = 0.0
            )
        )

    val monthlyExpenses: StateFlow<List<ExpenseEntity>> = selectedMonthRange
        .flatMapLatest { month ->
            repository.getExpensesForRange(month.startMillis, month.endMillis)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val productSalesStats: StateFlow<List<ProductSaleStat>> = selectedMonthRange
        .flatMapLatest { month ->
            repository.getProductSalesStats(month.startMillis, month.endMillis)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categoryPerformances: StateFlow<List<CategoryPerformance>> = selectedMonthRange
        .flatMapLatest { month ->
            repository.getCategoryPerformance(month.startMillis, month.endMillis)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inventoryValuation: StateFlow<InventoryValuation> = repository.inventoryValuation
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            InventoryValuation(0, 0, 0.0, 0.0, 0.0, 0, 0)
        )

    fun selectMonth(month: DateUtils.MonthRange) {
        _uiState.value = _uiState.value.copy(selectedMonth = month)
        selectedMonthRange.value = month
    }

    fun selectReportTab(tabIndex: Int) {
        _uiState.value = _uiState.value.copy(selectedReportTab = tabIndex)
    }

    fun setProductStatSort(sort: ProductStatSort) {
        _uiState.value = _uiState.value.copy(productStatSort = sort)
    }

    class Factory(private val repository: PosRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReportViewModel(repository) as T
        }
    }
}
