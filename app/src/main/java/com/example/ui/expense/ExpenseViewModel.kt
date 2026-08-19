package com.example.ui.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.ExpenseEntity
import com.example.data.repository.PosRepository
import com.example.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExpenseCategoryBreakdown(
    val category: String,
    val totalAmount: Double,
    val percentage: Double,
    val count: Int
)

data class ExpenseUiState(
    val availableMonths: List<DateUtils.MonthRange> = DateUtils.getRecentMonths(12),
    val selectedMonth: DateUtils.MonthRange = DateUtils.getCurrentMonthRange(),
    val isAddEditSheetOpen: Boolean = false,
    val editingExpense: ExpenseEntity? = null,
    val deleteConfirmExpense: ExpenseEntity? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModel(
    private val repository: PosRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseUiState())
    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()

    private val selectedMonthRange = MutableStateFlow(DateUtils.getCurrentMonthRange())

    val monthlyExpenses: StateFlow<List<ExpenseEntity>> = selectedMonthRange
        .flatMapLatest { month ->
            repository.getExpensesForRange(month.startMillis, month.endMillis)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalMonthlyExpenses: StateFlow<Double> = monthlyExpenses.map { list ->
        list.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val categoryBreakdown: StateFlow<List<ExpenseCategoryBreakdown>> = monthlyExpenses.map { list ->
        val total = list.sumOf { it.amount }
        val grouped = list.groupBy { it.category }
        grouped.map { (cat, items) ->
            val sum = items.sumOf { it.amount }
            val pct = if (total > 0) (sum / total) * 100.0 else 0.0
            ExpenseCategoryBreakdown(
                category = cat,
                totalAmount = sum,
                percentage = pct,
                count = items.size
            )
        }.sortedByDescending { it.totalAmount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectMonth(month: DateUtils.MonthRange) {
        _uiState.value = _uiState.value.copy(selectedMonth = month)
        selectedMonthRange.value = month
    }

    fun openAddExpense() {
        _uiState.value = _uiState.value.copy(
            isAddEditSheetOpen = true,
            editingExpense = null
        )
    }

    fun openEditExpense(expense: ExpenseEntity) {
        _uiState.value = _uiState.value.copy(
            isAddEditSheetOpen = true,
            editingExpense = expense
        )
    }

    fun closeAddEditSheet() {
        _uiState.value = _uiState.value.copy(
            isAddEditSheetOpen = false,
            editingExpense = null
        )
    }

    fun confirmDelete(expense: ExpenseEntity) {
        _uiState.value = _uiState.value.copy(deleteConfirmExpense = expense)
    }

    fun dismissDeleteConfirm() {
        _uiState.value = _uiState.value.copy(deleteConfirmExpense = null)
    }

    fun saveExpense(
        id: Long,
        title: String,
        category: String,
        amount: Double,
        timestamp: Long,
        notes: String
    ) {
        viewModelScope.launch {
            val entity = ExpenseEntity(
                id = id,
                title = title.trim(),
                category = category.trim().ifBlank { "Lain-lain" },
                amount = amount,
                timestamp = timestamp,
                notes = notes.trim()
            )
            if (id == 0L) {
                repository.insertExpense(entity)
            } else {
                repository.updateExpense(entity)
            }
            closeAddEditSheet()
        }
    }

    fun deleteConfirmed() {
        val expense = _uiState.value.deleteConfirmExpense ?: return
        viewModelScope.launch {
            repository.deleteExpense(expense)
            dismissDeleteConfirm()
        }
    }

    class Factory(private val repository: PosRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ExpenseViewModel(repository) as T
        }
    }
}
