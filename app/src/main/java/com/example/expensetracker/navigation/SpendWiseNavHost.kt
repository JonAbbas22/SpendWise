package com.example.expensetracker.navigation

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.expensetracker.screens.AddEditTransactionScreen
import com.example.expensetracker.screens.AnalyticsScreen
import com.example.expensetracker.screens.BudgetScreen
import com.example.expensetracker.screens.ForgotPasswordScreen
import com.example.expensetracker.screens.HomeDashboardScreen
import com.example.expensetracker.screens.LoginScreen
import com.example.expensetracker.screens.OnboardingScreen
import com.example.expensetracker.screens.ProfileScreen
import com.example.expensetracker.screens.RegisterScreen
import com.example.expensetracker.screens.ResetPasswordScreen
import com.example.expensetracker.screens.SplashScreen
import com.example.expensetracker.screens.TransactionsScreen
import com.example.expensetracker.theme.DarkBackground
import com.example.expensetracker.theme.NeonLime
import com.example.expensetracker.theme.SpendWiseTheme
import com.example.expensetracker.viewmodel.AnalyticsViewModel
import com.example.expensetracker.viewmodel.AppSessionViewModel
import com.example.expensetracker.viewmodel.BudgetViewModel
import com.example.expensetracker.viewmodel.DashboardViewModel
import com.example.expensetracker.viewmodel.ProfileViewModel
import com.example.expensetracker.viewmodel.SpendWiseViewModelFactory
import com.example.expensetracker.viewmodel.TransactionsViewModel

@Composable
fun SpendWiseAppContent(
    factory: SpendWiseViewModelFactory,
    sessionViewModel: AppSessionViewModel,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomBarRoutes = setOf(
        SpendWiseRoutes.HOME,
        SpendWiseRoutes.TRANSACTIONS,
        SpendWiseRoutes.ANALYTICS,
        SpendWiseRoutes.BUDGET,
        SpendWiseRoutes.PROFILE
    )
    val showBottomBar = currentRoute in bottomBarRoutes
    val showFab = currentRoute == SpendWiseRoutes.HOME || currentRoute == SpendWiseRoutes.TRANSACTIONS

    val dashboardViewModel: DashboardViewModel = viewModel(factory = factory)
    val transactionsViewModel: TransactionsViewModel = viewModel(factory = factory)
    val analyticsViewModel: AnalyticsViewModel = viewModel(factory = factory)
    val budgetViewModel: BudgetViewModel = viewModel(factory = factory)
    val profileViewModel: ProfileViewModel = viewModel(factory = factory)

    val sessionState by sessionViewModel.sessionState.collectAsStateWithLifecycle()
    val authUiState by sessionViewModel.authUiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                NavigationBar(
                    containerColor = SpendWiseTheme.colors.card,
                    tonalElevation = 0.dp
                ) {
                    SpendWiseBottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(SpendWiseRoutes.HOME) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DarkBackground,
                                selectedTextColor = SpendWiseTheme.colors.accentText,
                                indicatorColor = NeonLime,
                                unselectedIconColor = SpendWiseTheme.colors.textSecondary,
                                unselectedTextColor = SpendWiseTheme.colors.textSecondary
                            )
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (showFab) {
                FloatingActionButton(
                    onClick = { navController.navigate(SpendWiseRoutes.addEditTransaction()) },
                    shape = CircleShape,
                    containerColor = NeonLime,
                    contentColor = DarkBackground
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add Transaction"
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (showBottomBar) Modifier.padding(innerPadding) else Modifier
                )
        ) {
            NavHost(
                navController = navController,
                startDestination = SpendWiseRoutes.SPLASH
            ) {
                composable(SpendWiseRoutes.SPLASH) {
                    SplashScreen(
                        resolveDestination = { sessionViewModel.resolveStartRoute() },
                        onNavigate = { target ->
                            navController.navigate(target) {
                                popUpTo(SpendWiseRoutes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(SpendWiseRoutes.ONBOARDING) {
                    OnboardingScreen(
                        onFinished = {
                            sessionViewModel.completeOnboarding {
                                navController.navigate(SpendWiseRoutes.LOGIN) {
                                    popUpTo(SpendWiseRoutes.ONBOARDING) { inclusive = true }
                                }
                            }
                        }
                    )
                }

                composable(SpendWiseRoutes.LOGIN) {
                    LoginScreen(
                        authUiState = authUiState,
                        initialEmail = sessionState.activeUserEmail,
                        onLogin = { email, password, rememberMe ->
                            sessionViewModel.login(email, password, rememberMe) {
                                navController.navigate(SpendWiseRoutes.HOME) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        inclusive = true
                                    }
                                }
                            }
                        },
                        onNavigateToRegister = {
                            navController.navigate(SpendWiseRoutes.REGISTER)
                        },
                        onNavigateToForgotPassword = {
                            navController.navigate(SpendWiseRoutes.FORGOT_PASSWORD)
                        },
                        onClearError = { sessionViewModel.clearAuthMessages() }
                    )
                }

                composable(SpendWiseRoutes.REGISTER) {
                    RegisterScreen(
                        authUiState = authUiState,
                        onRegister = { fullName, email, password ->
                            sessionViewModel.register(fullName, email, password) {
                                navController.navigate(SpendWiseRoutes.HOME) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        inclusive = true
                                    }
                                }
                            }
                        },
                        onBackToLogin = { navController.popBackStack() },
                        onClearError = { sessionViewModel.clearAuthMessages() }
                    )
                }

                composable(SpendWiseRoutes.FORGOT_PASSWORD) {
                    ForgotPasswordScreen(
                        authUiState = authUiState,
                        onSendResetCode = { email ->
                            sessionViewModel.requestPasswordReset(email) { verifiedEmail, code ->
                                navController.navigate(SpendWiseRoutes.resetPassword(verifiedEmail, code))
                            }
                        },
                        onBack = { navController.popBackStack() },
                        onClearError = { sessionViewModel.clearAuthMessages() }
                    )
                }

                composable(
                    route = SpendWiseRoutes.RESET_PASSWORD,
                    arguments = listOf(
                        navArgument("email") { type = NavType.StringType },
                        navArgument("codeHint") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val email = Uri.decode(backStackEntry.arguments?.getString("email").orEmpty())
                    val codeHint = Uri.decode(backStackEntry.arguments?.getString("codeHint").orEmpty())
                    ResetPasswordScreen(
                        email = email,
                        expectedCode = codeHint,
                        authUiState = authUiState,
                        onResetPassword = { targetEmail, newPass ->
                            sessionViewModel.resetPassword(targetEmail, newPass) {
                                navController.navigate(SpendWiseRoutes.LOGIN) {
                                    popUpTo(SpendWiseRoutes.LOGIN) { inclusive = true }
                                }
                            }
                        },
                        onBack = { navController.popBackStack() },
                        onClearError = { sessionViewModel.clearAuthMessages() }
                    )
                }

                composable(SpendWiseRoutes.HOME) {
                    val uiState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
                    HomeDashboardScreen(
                        uiState = uiState,
                        onQuickAddTransaction = {
                            navController.navigate(SpendWiseRoutes.addEditTransaction())
                        },
                        onEditTransaction = { txId ->
                            navController.navigate(SpendWiseRoutes.addEditTransaction(txId))
                        },
                        onSeeAllTransactions = {
                            navController.navigate(SpendWiseRoutes.TRANSACTIONS) {
                                popUpTo(SpendWiseRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToBudget = {
                            navController.navigate(SpendWiseRoutes.BUDGET) {
                                popUpTo(SpendWiseRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToAnalytics = {
                            navController.navigate(SpendWiseRoutes.ANALYTICS) {
                                popUpTo(SpendWiseRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable(SpendWiseRoutes.TRANSACTIONS) {
                    val uiState by transactionsViewModel.uiState.collectAsStateWithLifecycle()
                    TransactionsScreen(
                        uiState = uiState,
                        onSearchQueryChange = transactionsViewModel::updateSearchQuery,
                        onTypeFilterChange = transactionsViewModel::updateTypeFilter,
                        onDateFilterChange = transactionsViewModel::updateDateFilter,
                        onCategoryFilterChange = transactionsViewModel::updateCategoryFilter,
                        onClearFilters = transactionsViewModel::clearFilters,
                        onAddTransaction = {
                            navController.navigate(SpendWiseRoutes.addEditTransaction())
                        },
                        onEditTransaction = { txId ->
                            navController.navigate(SpendWiseRoutes.addEditTransaction(txId))
                        },
                        onDeleteTransaction = { txId ->
                            transactionsViewModel.deleteTransaction(txId)
                        },
                        onRestoreTransaction = transactionsViewModel::restoreTransaction
                    )
                }

                composable(SpendWiseRoutes.ANALYTICS) {
                    val uiState by analyticsViewModel.uiState.collectAsStateWithLifecycle()
                    AnalyticsScreen(
                        uiState = uiState,
                        onSelectTimeframe = analyticsViewModel::selectTimeframe
                    )
                }

                composable(SpendWiseRoutes.BUDGET) {
                    val uiState by budgetViewModel.uiState.collectAsStateWithLifecycle()
                    BudgetScreen(
                        uiState = uiState,
                        onSaveMonthlyBudget = budgetViewModel::saveMonthlyBudget,
                        onSaveCategoryBudget = budgetViewModel::saveCategoryBudget,
                        onDeleteBudget = budgetViewModel::deleteBudget
                    )
                }

                composable(SpendWiseRoutes.PROFILE) {
                    val uiState by profileViewModel.uiState.collectAsStateWithLifecycle()
                    ProfileScreen(
                        uiState = uiState,
                        onUpdateProfile = profileViewModel::updateProfile,
                        onSelectCurrency = profileViewModel::selectCurrency,
                        onToggleDarkTheme = profileViewModel::toggleDarkTheme,
                        onToggleNotifications = profileViewModel::toggleNotifications,
                        onExportReports = profileViewModel::exportCsvReport,
                        onClearAllData = profileViewModel::clearAllData,
                        onReloadSampleData = profileViewModel::reloadSampleData,
                        onLogout = {
                            sessionViewModel.logout {
                                navController.navigate(SpendWiseRoutes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        },
                        onClearMessage = profileViewModel::clearMessage
                    )
                }

                composable(
                    route = SpendWiseRoutes.ADD_EDIT_TRANSACTION,
                    arguments = listOf(
                        navArgument("transactionId") {
                            type = NavType.LongType
                            defaultValue = -1L
                        }
                    )
                ) { backStackEntry ->
                    val txId = backStackEntry.arguments?.getLong("transactionId") ?: -1L
                    val txState by transactionsViewModel.uiState.collectAsStateWithLifecycle()
                    AddEditTransactionScreen(
                        transactionId = txId,
                        categories = txState.categories,
                        currencySymbol = txState.currencySymbol,
                        loadTransaction = transactionsViewModel::getTransactionById,
                        onSaveTransaction = { id, title, amount, type, category, dateMillis, description ->
                            transactionsViewModel.saveTransaction(
                                id = id,
                                title = title,
                                amount = amount,
                                type = type,
                                category = category,
                                dateMillis = dateMillis,
                                description = description
                            ) {
                                navController.popBackStack()
                            }
                        },
                        onDeleteTransaction = { id ->
                            transactionsViewModel.deleteTransaction(id) {
                                navController.popBackStack()
                            }
                        },
                        onAddCustomCategory = transactionsViewModel::addCustomCategory,
                        onCancel = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
