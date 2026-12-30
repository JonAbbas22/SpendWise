package com.example.expensetracker.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.expensetracker.components.SecondaryOutlinedButton
import com.example.expensetracker.components.SpendWiseCard
import com.example.expensetracker.components.SpendWiseTextField
import com.example.expensetracker.models.CurrencyOption
import com.example.expensetracker.models.SupportedCurrencies
import com.example.expensetracker.theme.DarkBackground
import com.example.expensetracker.theme.NeonLime
import com.example.expensetracker.theme.SpendWiseTheme
import com.example.expensetracker.utils.Validators
import com.example.expensetracker.viewmodel.ProfileUiState

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onUpdateProfile: (String, String, (Boolean) -> Unit) -> Unit,
    onSelectCurrency: (CurrencyOption) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onExportReports: (android.content.Context) -> Unit,
    onClearAllData: () -> Unit,
    onReloadSampleData: () -> Unit,
    onLogout: () -> Unit,
    onClearMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showEditProfile by remember { mutableStateOf(false) }
    var showCurrencyPicker by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showClearDataConfirm by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onClearMessage()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Profile & Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SpendWiseTheme.colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            // Profile Hero Card
            item {
                val initials = uiState.settings.userName
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercase() }
                    .ifEmpty { "SW" }

                SpendWiseCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(NeonLime),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleLarge,
                                color = DarkBackground,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.settings.userName,
                                style = MaterialTheme.typography.titleLarge,
                                color = SpendWiseTheme.colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = uiState.settings.userEmail,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SpendWiseTheme.colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${uiState.transactionCount} recorded transactions",
                                style = MaterialTheme.typography.labelSmall,
                                color = SpendWiseTheme.colors.accentText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(onClick = { showEditProfile = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit Profile",
                                tint = SpendWiseTheme.colors.accentText
                            )
                        }
                    }
                }
            }

            // Preferences Card
            item {
                SpendWiseCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 6.dp)
                ) {
                    SettingsActionRow(
                        icon = Icons.Rounded.CurrencyExchange,
                        title = "Currency",
                        subtitle = "${uiState.settings.currencyCode} (${uiState.settings.currencySymbol})",
                        onClick = { showCurrencyPicker = true }
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        icon = Icons.Rounded.DarkMode,
                        title = "Dark Theme",
                        subtitle = if (uiState.settings.isDarkTheme) "Obsidian & Neon Lime" else "Clean Daylight Mode",
                        checked = uiState.settings.isDarkTheme,
                        onCheckedChange = onToggleDarkTheme
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Notifications,
                        title = "Notifications & Budget Alerts",
                        subtitle = "Warn when spending reaches 80% of budget",
                        checked = uiState.settings.notificationsEnabled,
                        onCheckedChange = onToggleNotifications
                    )
                }
            }

            // Data & Export Card
            item {
                SpendWiseCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 6.dp)
                ) {
                    SettingsActionRow(
                        icon = Icons.Rounded.FileDownload,
                        title = "Export Reports (CSV)",
                        subtitle = "Share your complete transaction history",
                        onClick = { onExportReports(context) }
                    )
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.Restore,
                        title = "Reload Sample Data",
                        subtitle = "Restore demo transactions and budgets",
                        onClick = onReloadSampleData
                    )
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.DeleteSweep,
                        title = "Clear Financial Data",
                        subtitle = "Remove all transactions and budgets",
                        tint = SpendWiseTheme.colors.expense,
                        onClick = { showClearDataConfirm = true }
                    )
                }
            }

            // Legal & About Card
            item {
                SpendWiseCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 6.dp)
                ) {
                    SettingsActionRow(
                        icon = Icons.Rounded.Policy,
                        title = "Privacy Policy",
                        subtitle = "How SpendWise protects your local data",
                        onClick = { showPrivacyDialog = true }
                    )
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.Info,
                        title = "About SpendWise",
                        subtitle = "Version 1.0 • Personal Finance Tracker",
                        onClick = { showAboutDialog = true }
                    )
                }
            }

            // Logout Button
            item {
                SecondaryOutlinedButton(
                    text = "Logout",
                    onClick = { showLogoutConfirm = true },
                    leadingIcon = Icons.AutoMirrored.Rounded.Logout,
                    contentColor = SpendWiseTheme.colors.expense,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    if (showEditProfile) {
        EditProfileDialog(
            initialName = uiState.settings.userName,
            initialEmail = uiState.settings.userEmail,
            onDismiss = { showEditProfile = false },
            onSave = { name, email ->
                onUpdateProfile(name, email) { ok ->
                    if (ok) showEditProfile = false
                }
            }
        )
    }

    if (showCurrencyPicker) {
        AlertDialog(
            onDismissRequest = { showCurrencyPicker = false },
            title = { Text("Select Currency", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    SupportedCurrencies.forEach { option ->
                        val selected = option.code == uiState.settings.currencyCode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectCurrency(option)
                                    showCurrencyPicker = false
                                }
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = {
                                    onSelectCurrency(option)
                                    showCurrencyPicker = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = NeonLime)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${option.symbol}  ${option.code} — ${option.name}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = SpendWiseTheme.colors.textPrimary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCurrencyPicker = false }) { Text("Close") }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Policy", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "SpendWise stores all transactions, budgets, categories, and account preferences locally on your device using encrypted SQLite (Room) and DataStore.\n\n" +
                        "Your financial records are never uploaded to third-party servers, and CSV exports are generated strictly on demand when you choose to share them.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Got It", color = SpendWiseTheme.colors.accentText, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About SpendWise", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "SpendWise v1.0\n\n" +
                        "A modern personal finance and expense tracker built with Kotlin, Jetpack Compose, Material 3, Room Database, DataStore, and MVVM Architecture.\n\n" +
                        "Track every expense, analyze trends, and hit your monthly savings goals.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close", color = SpendWiseTheme.colors.accentText, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showClearDataConfirm) {
        AlertDialog(
            onDismissRequest = { showClearDataConfirm = false },
            title = { Text("Clear All Data?") },
            text = { Text("This will delete all saved transactions and budgets from the database. Categories and your profile will be kept.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDataConfirm = false
                        onClearAllData()
                    }
                ) {
                    Text("Clear All", color = SpendWiseTheme.colors.expense, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDataConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("Sign Out?") },
            text = { Text("Your transactions and budgets remain safely stored on this device. Sign out of your SpendWise session?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    }
                ) {
                    Text("Logout", color = SpendWiseTheme.colors.expense, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color = SpendWiseTheme.colors.accentText,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = SpendWiseTheme.colors.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SpendWiseTheme.colors.textSecondary
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = SpendWiseTheme.colors.textSecondary
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SpendWiseTheme.colors.accentText.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = SpendWiseTheme.colors.accentText,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = SpendWiseTheme.colors.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SpendWiseTheme.colors.textSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DarkBackground,
                checkedTrackColor = NeonLime
            )
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = SpendWiseTheme.colors.outlineSubtle.copy(alpha = 0.45f)
    )
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialEmail: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }
    var nameErr by remember { mutableStateOf<String?>(null) }
    var emailErr by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SpendWiseTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameErr = null
                    },
                    label = "Full Name",
                    errorMessage = nameErr
                )
                SpendWiseTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailErr = null
                    },
                    label = "Email Address",
                    errorMessage = emailErr
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val nErr = Validators.validateName(name)
                    val eErr = Validators.validateEmail(email)
                    nameErr = nErr
                    emailErr = eErr
                    if (nErr == null && eErr == null) {
                        onSave(name, email)
                    }
                }
            ) {
                Text("Save", color = SpendWiseTheme.colors.accentText, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
