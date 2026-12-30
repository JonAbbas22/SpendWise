package com.example.expensetracker.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.models.CurrencyOption
import com.example.expensetracker.models.Transaction
import com.example.expensetracker.models.UserSettings
import com.example.expensetracker.repository.SpendWiseRepository
import com.example.expensetracker.utils.ReportExporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val settings: UserSettings = UserSettings(),
    val transactionCount: Int = 0,
    val transactions: List<Transaction> = emptyList(),
    val statusMessage: String? = null
)

class ProfileViewModel(
    private val repository: SpendWiseRepository
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ProfileUiState> = combine(
        repository.userSettingsFlow,
        repository.transactionsFlow,
        _statusMessage.asStateFlow()
    ) { settings, transactions, message ->
        ProfileUiState(
            settings = settings,
            transactionCount = transactions.size,
            transactions = transactions,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState()
    )

    fun clearMessage() {
        _statusMessage.value = null
    }

    fun updateProfile(fullName: String, email: String, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = repository.updateProfile(fullName, email)
            result.fold(
                onSuccess = {
                    _statusMessage.value = "Profile updated successfully"
                    onDone(true)
                },
                onFailure = { err ->
                    _statusMessage.value = err.message ?: "Failed to update profile"
                    onDone(false)
                }
            )
        }
    }

    fun selectCurrency(option: CurrencyOption) {
        viewModelScope.launch {
            repository.setCurrency(option.code, option.symbol)
            _statusMessage.value = "Currency changed to ${option.code} (${option.symbol})"
        }
    }

    fun toggleDarkTheme(isDark: Boolean) {
        viewModelScope.launch {
            repository.setDarkTheme(isDark)
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
        }
    }

    fun exportCsvReport(context: Context) {
        val current = uiState.value
        if (current.transactions.isEmpty()) {
            _statusMessage.value = "No transactions available to export"
            return
        }
        val result = ReportExporter.exportAndShareCsv(
            context = context,
            transactions = current.transactions,
            currencyCode = current.settings.currencyCode
        )
        result.fold(
            onSuccess = { file ->
                _statusMessage.value = "Exported ${current.transactions.size} transactions (${file.name})"
            },
            onFailure = { err ->
                _statusMessage.value = "Export failed: ${err.message ?: "Unknown error"}"
            }
        )
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllFinancialData()
            _statusMessage.value = "All transactions and budgets cleared"
        }
    }

    fun reloadSampleData() {
        viewModelScope.launch {
            repository.reloadDemoData()
            _statusMessage.value = "Sample transactions and budgets restored"
        }
    }
}
