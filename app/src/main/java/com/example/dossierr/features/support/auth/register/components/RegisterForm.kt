
package com.example.dossierr.features.support.auth.register.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.dossierr.features.support.auth.components.AuthButton
import com.example.dossierr.features.support.auth.components.AuthTextField
import com.example.dossierr.features.support.auth.components.PasswordVisibilityToggle

@Composable
fun RegisterForm(
    fullName: String,
    email: String,
    password: String,
    confirmPassword: String,
    registrationComplete: Boolean,
    passwordVisible: Boolean,
    confirmPasswordVisible: Boolean,
    loading: Boolean,

    fullNameError: String?,
    emailError: String?,
    passwordError: String?,
    confirmPasswordError: String?,

    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onRegisterClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AuthTextField(
            value = fullName,
            onValueChange = onFullNameChange,
            label = "Full Name",
            placeholder = "Enter your full name",
            error = fullNameError,
            enabled = !loading && !registrationComplete,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text
            )
        )

        AuthTextField(
            value = email,
            onValueChange = onEmailChange,
            label = "Email",
            placeholder = "Enter your email address",
            error = emailError,
            enabled = !loading && !registrationComplete,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            )
        )

        AuthTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = "Password",
            placeholder = "At least 6 characters",
            error = passwordError,
            enabled = !loading && !registrationComplete,
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                PasswordVisibilityToggle(
                    visible = passwordVisible,
                    onToggle = onTogglePasswordVisibility
                )
            }
        )

        AuthTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = "Confirm Password",
            placeholder = "Re-enter your password",
            error = confirmPasswordError,
            enabled = !loading && !registrationComplete,
            visualTransformation = if (confirmPasswordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                PasswordVisibilityToggle(
                    visible = confirmPasswordVisible,
                    onToggle = onToggleConfirmPasswordVisibility
                )
            }
        )

        AuthButton(
            text = if (registrationComplete) "Verification email sent" else "Create account",
            enabled = !registrationComplete,
            loading = loading,
            onClick = onRegisterClick
        )
    }
}
