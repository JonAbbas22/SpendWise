package com.example.expensetracker.navigation

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.graphics.vector.ImageVector

object SpendWiseRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
    const val RESET_PASSWORD = "reset_password/{email}/{codeHint}"

    const val HOME = "home"
    const val TRANSACTIONS = "transactions"
    const val ANALYTICS = "analytics"
    const val BUDGET = "budget"
    const val PROFILE = "profile"

    const val ADD_EDIT_TRANSACTION = "add_edit_transaction?transactionId={transactionId}"

    fun resetPassword(email: String, codeHint: String): String =
        "reset_password/${Uri.encode(email)}/${Uri.encode(codeHint)}"

    fun addEditTransaction(transactionId: Long = -1L): String =
        "add_edit_transaction?transactionId=$transactionId"
}

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val SpendWiseBottomNavItems = listOf(
    BottomNavItem(SpendWiseRoutes.HOME, "Home", Icons.Rounded.Home),
    BottomNavItem(SpendWiseRoutes.TRANSACTIONS, "Transactions", Icons.AutoMirrored.Rounded.ReceiptLong),
    BottomNavItem(SpendWiseRoutes.ANALYTICS, "Analytics", Icons.Rounded.BarChart),
    BottomNavItem(SpendWiseRoutes.BUDGET, "Budget", Icons.Rounded.AccountBalanceWallet),
    BottomNavItem(SpendWiseRoutes.PROFILE, "Profile", Icons.Rounded.Person)
)
