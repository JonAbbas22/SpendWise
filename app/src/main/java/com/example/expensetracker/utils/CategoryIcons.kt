package com.example.expensetracker.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.ui.graphics.vector.ImageVector

data class CategoryIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector
)

object CategoryIcons {

    val allOptions: List<CategoryIconOption> = listOf(
        CategoryIconOption("restaurant", "Food", Icons.Rounded.Restaurant),
        CategoryIconOption("shopping_bag", "Shopping", Icons.Rounded.ShoppingBag),
        CategoryIconOption("directions_car", "Transport", Icons.Rounded.DirectionsCar),
        CategoryIconOption("school", "Education", Icons.Rounded.School),
        CategoryIconOption("movie", "Entertainment", Icons.Rounded.Movie),
        CategoryIconOption("favorite", "Health", Icons.Rounded.Favorite),
        CategoryIconOption("receipt_long", "Bills", Icons.AutoMirrored.Rounded.ReceiptLong),
        CategoryIconOption("payments", "Salary", Icons.Rounded.Payments),
        CategoryIconOption("laptop_mac", "Freelance", Icons.Rounded.LaptopMac),
        CategoryIconOption("category", "Other", Icons.Rounded.Category),
        CategoryIconOption("home", "Home", Icons.Rounded.Home),
        CategoryIconOption("flight", "Travel", Icons.Rounded.Flight),
        CategoryIconOption("fitness_center", "Fitness", Icons.Rounded.FitnessCenter),
        CategoryIconOption("local_cafe", "Coffee", Icons.Rounded.LocalCafe),
        CategoryIconOption("pets", "Pets", Icons.Rounded.Pets),
        CategoryIconOption("card_giftcard", "Gifts", Icons.Rounded.CardGiftcard),
        CategoryIconOption("wallet", "Wallet", Icons.Rounded.AccountBalanceWallet)
    )

    fun fromKey(key: String): ImageVector {
        return allOptions.firstOrNull { it.key == key }?.icon ?: Icons.Rounded.Category
    }
}
