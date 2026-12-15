package com.example.expensetracker

import android.app.Application
import com.example.expensetracker.data.PreferencesManager
import com.example.expensetracker.database.SpendWiseDatabase
import com.example.expensetracker.repository.SpendWiseRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SpendWiseApp : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: SpendWiseDatabase by lazy { SpendWiseDatabase.getInstance(this) }
    val preferencesManager: PreferencesManager by lazy { PreferencesManager(this) }
    val repository: SpendWiseRepository by lazy {
        SpendWiseRepository(database, preferencesManager)
    }

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            repository.ensureSeeded()
        }
    }
}
