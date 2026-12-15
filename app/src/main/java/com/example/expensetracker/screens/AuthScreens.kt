package com.example.expensetracker.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.expensetracker.components.PrimaryLimeButton
import com.example.expensetracker.components.SpendWiseCard
import com.example.expensetracker.components.SpendWiseLogo
import com.example.expensetracker.components.SpendWiseTextField
import com.example.expensetracker.theme.DarkBackground
import com.example.expensetracker.theme.NeonLime
import com.example.expensetracker.theme.SpendWiseTheme
import com.example.expensetracker.utils.Validators
import com.example.expensetracker.viewmodel.AuthUiState

@Composable
fun LoginScreen(
    authUiState: AuthUiState,
    initialEmail: String,
    onLogin: (email: String, password: String, rememberMe: Boolean) -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onClearError: () -> Unit
) {
    var email by remember(initialEmail) { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(true) }
    var passwordVisible by remember { mutableStateOf(false) }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        SpendWiseLogo(size = 72.dp)
        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Welcome Back",
            style = MaterialTheme.typography.headlineLarge,
            color = SpendWiseTheme.colors.textPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Sign in to continue tracking with SpendWise",
            style = MaterialTheme.typography.bodyMedium,
            color = SpendWiseTheme.colors.textSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        AuthBanner(authUiState = authUiState)

        SpendWiseTextField(
            value = email,
            onValueChange = {
                email = it
                emailError = null
                onClearError()
            },
            label = "Email Address",
            placeholder = "alex@spendwise.app",
            leadingIcon = Icons.Rounded.Email,
            errorMessage = emailError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        SpendWiseTextField(
            value = password,
            onValueChange = {
                password = it
                passwordError = null
                onClearError()
            },
            label = "Password",
            placeholder = "Minimum 6 characters",
            leadingIcon = Icons.Rounded.Lock,
            errorMessage = passwordError,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                        tint = SpendWiseTheme.colors.textSecondary
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { rememberMe = !rememberMe }
            ) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = { rememberMe = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = NeonLime,
                        checkmarkColor = DarkBackground,
                        uncheckedColor = SpendWiseTheme.colors.textSecondary
                    )
                )
                Text(
                    text = "Remember me",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SpendWiseTheme.colors.textPrimary
                )
            }

            TextButton(onClick = {
                onClearError()
                onNavigateToForgotPassword()
            }) {
                Text(
                    text = "Forgot Password?",
                    style = MaterialTheme.typography.labelLarge,
                    color = SpendWiseTheme.colors.accentText
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (authUiState.isLoading) {
            CircularProgressIndicator(color = NeonLime)
        } else {
            PrimaryLimeButton(
                text = "Sign In",
                onClick = {
                    val eErr = Validators.validateEmail(email)
                    val pErr = Validators.validatePassword(password)
                    emailError = eErr
                    passwordError = pErr
                    if (eErr == null && pErr == null) {
                        onLogin(email, password, rememberMe)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quick demo fill helper card
        SpendWiseCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = SpendWiseTheme.colors.cardElevated.copy(alpha = 0.6f),
            contentPadding = PaddingValues(12.dp),
            onClick = {
                email = "alex@spendwise.app"
                password = "SpendWise123"
                emailError = null
                passwordError = null
                onClearError()
            }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Demo Account",
                        style = MaterialTheme.typography.labelMedium,
                        color = SpendWiseTheme.colors.accentText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "alex@spendwise.app • SpendWise123",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SpendWiseTheme.colors.textSecondary
                    )
                }
                Text(
                    text = "Tap to fill",
                    style = MaterialTheme.typography.labelMedium,
                    color = SpendWiseTheme.colors.textPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Don't have an account?",
                style = MaterialTheme.typography.bodyMedium,
                color = SpendWiseTheme.colors.textSecondary
            )
            TextButton(onClick = {
                onClearError()
                onNavigateToRegister()
            }) {
                Text(
                    text = "Create Account",
                    style = MaterialTheme.typography.labelLarge,
                    color = SpendWiseTheme.colors.accentText,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun RegisterScreen(
    authUiState: AuthUiState,
    onRegister: (fullName: String, email: String, password: String) -> Unit,
    onBackToLogin: () -> Unit,
    onClearError: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        IconButton(onClick = {
            onClearError()
            onBackToLogin()
        }) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = SpendWiseTheme.colors.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Create Account",
            style = MaterialTheme.typography.headlineLarge,
            color = SpendWiseTheme.colors.textPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Start managing your finances smarter with SpendWise",
            style = MaterialTheme.typography.bodyMedium,
            color = SpendWiseTheme.colors.textSecondary
        )

        Spacer(modifier = Modifier.height(22.dp))

        AuthBanner(authUiState = authUiState)

        SpendWiseTextField(
            value = fullName,
            onValueChange = {
                fullName = it
                nameError = null
                onClearError()
            },
            label = "Full Name",
            placeholder = "Alex Morgan",
            leadingIcon = Icons.Rounded.Person,
            errorMessage = nameError,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )

        Spacer(modifier = Modifier.height(14.dp))

        SpendWiseTextField(
            value = email,
            onValueChange = {
                email = it
                emailError = null
                onClearError()
            },
            label = "Email Address",
            placeholder = "you@example.com",
            leadingIcon = Icons.Rounded.Email,
            errorMessage = emailError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        SpendWiseTextField(
            value = password,
            onValueChange = {
                password = it
                passwordError = null
                onClearError()
            },
            label = "Password",
            placeholder = "Minimum 6 characters",
            leadingIcon = Icons.Rounded.Lock,
            errorMessage = passwordError,
            visualTransformation = if (passVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passVisible = !passVisible }) {
                    Icon(
                        imageVector = if (passVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = "Toggle password visibility",
                        tint = SpendWiseTheme.colors.textSecondary
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        SpendWiseTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                confirmError = null
                onClearError()
            },
            label = "Confirm Password",
            placeholder = "Re-enter password",
            leadingIcon = Icons.Rounded.Lock,
            errorMessage = confirmError,
            visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { confirmVisible = !confirmVisible }) {
                    Icon(
                        imageVector = if (confirmVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = "Toggle confirm password visibility",
                        tint = SpendWiseTheme.colors.textSecondary
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (authUiState.isLoading) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = NeonLime)
            }
        } else {
            PrimaryLimeButton(
                text = "Create Account",
                onClick = {
                    val nErr = Validators.validateName(fullName)
                    val eErr = Validators.validateEmail(email)
                    val pErr = Validators.validatePassword(password)
                    val cErr = Validators.validateConfirmPassword(password, confirmPassword)
                    nameError = nErr
                    emailError = eErr
                    passwordError = pErr
                    confirmError = cErr
                    if (nErr == null && eErr == null && pErr == null && cErr == null) {
                        onRegister(fullName, email, password)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Already have an account?",
                style = MaterialTheme.typography.bodyMedium,
                color = SpendWiseTheme.colors.textSecondary
            )
            TextButton(onClick = {
                onClearError()
                onBackToLogin()
            }) {
                Text(
                    text = "Sign In",
                    style = MaterialTheme.typography.labelLarge,
                    color = SpendWiseTheme.colors.accentText,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    authUiState: AuthUiState,
    onSendResetCode: (email: String) -> Unit,
    onBack: () -> Unit,
    onClearError: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        IconButton(onClick = {
            onClearError()
            onBack()
        }) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = SpendWiseTheme.colors.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Forgot Password",
            style = MaterialTheme.typography.headlineLarge,
            color = SpendWiseTheme.colors.textPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Enter your registered SpendWise email address to verify your account and reset your password.",
            style = MaterialTheme.typography.bodyMedium,
            color = SpendWiseTheme.colors.textSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        AuthBanner(authUiState = authUiState)

        SpendWiseTextField(
            value = email,
            onValueChange = {
                email = it
                emailError = null
                onClearError()
            },
            label = "Registered Email",
            placeholder = "alex@spendwise.app",
            leadingIcon = Icons.Rounded.Email,
            errorMessage = emailError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (authUiState.isLoading) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = NeonLime)
            }
        } else {
            PrimaryLimeButton(
                text = "Continue to Reset",
                onClick = {
                    val err = Validators.validateEmail(email)
                    emailError = err
                    if (err == null) {
                        onSendResetCode(email)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ResetPasswordScreen(
    email: String,
    expectedCode: String,
    authUiState: AuthUiState,
    onResetPassword: (email: String, newPassword: String) -> Unit,
    onBack: () -> Unit,
    onClearError: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    var codeError by remember { mutableStateOf<String?>(null) }
    var passError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        IconButton(onClick = {
            onClearError()
            onBack()
        }) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = SpendWiseTheme.colors.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Reset Password",
            style = MaterialTheme.typography.headlineLarge,
            color = SpendWiseTheme.colors.textPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Account: $email",
            style = MaterialTheme.typography.bodyMedium,
            color = SpendWiseTheme.colors.accentText
        )

        Spacer(modifier = Modifier.height(16.dp))

        SpendWiseCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = NeonLime.copy(alpha = 0.12f),
            borderColor = NeonLime.copy(alpha = 0.45f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Verification Code",
                        style = MaterialTheme.typography.labelMedium,
                        color = SpendWiseTheme.colors.textSecondary
                    )
                    Text(
                        text = expectedCode,
                        style = MaterialTheme.typography.titleLarge,
                        color = SpendWiseTheme.colors.accentText,
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(onClick = {
                    code = expectedCode
                    codeError = null
                }) {
                    Text(
                        text = "Auto-fill",
                        color = SpendWiseTheme.colors.accentText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AuthBanner(authUiState = authUiState)

        SpendWiseTextField(
            value = code,
            onValueChange = {
                code = it
                codeError = null
                onClearError()
            },
            label = "6-Digit Verification Code",
            placeholder = expectedCode,
            leadingIcon = Icons.Rounded.Key,
            errorMessage = codeError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        SpendWiseTextField(
            value = newPassword,
            onValueChange = {
                newPassword = it
                passError = null
                onClearError()
            },
            label = "New Password",
            placeholder = "Minimum 6 characters",
            leadingIcon = Icons.Rounded.Lock,
            errorMessage = passError,
            visualTransformation = if (passVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passVisible = !passVisible }) {
                    Icon(
                        imageVector = if (passVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = "Toggle password",
                        tint = SpendWiseTheme.colors.textSecondary
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        SpendWiseTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                confirmError = null
                onClearError()
            },
            label = "Confirm New Password",
            placeholder = "Re-enter new password",
            leadingIcon = Icons.Rounded.Lock,
            errorMessage = confirmError,
            visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { confirmVisible = !confirmVisible }) {
                    Icon(
                        imageVector = if (confirmVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = "Toggle confirm password",
                        tint = SpendWiseTheme.colors.textSecondary
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        PrimaryLimeButton(
            text = "Update Password",
            onClick = {
                val cErr = if (code.trim() != expectedCode) "Invalid verification code" else null
                val pErr = Validators.validatePassword(newPassword)
                val cfErr = Validators.validateConfirmPassword(newPassword, confirmPassword)
                codeError = cErr
                passError = pErr
                confirmError = cfErr
                if (cErr == null && pErr == null && cfErr == null) {
                    onResetPassword(email, newPassword)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AuthBanner(authUiState: AuthUiState) {
    AnimatedVisibility(visible = authUiState.errorMessage != null || authUiState.infoMessage != null) {
        val isError = authUiState.errorMessage != null
        val text = authUiState.errorMessage ?: authUiState.infoMessage.orEmpty()
        val bg = if (isError) SpendWiseTheme.colors.expenseSoft else SpendWiseTheme.colors.incomeSoft
        val fg = if (isError) SpendWiseTheme.colors.expense else SpendWiseTheme.colors.income

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(bg)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = fg,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
