package com.example.dossierr.features.support.auth.register.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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

    passwordVisible: Boolean,

    confirmPasswordVisible: Boolean,

    loading: Boolean,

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
            label = "Full Name"
        )

        AuthTextField(
            value = email,
            onValueChange = onEmailChange,
            label = "Email"
        )

        AuthTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = "Password",
            visualTransformation =
                if (passwordVisible) {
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
            visualTransformation =
                if (confirmPasswordVisible) {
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
            text = "Create Account",
            loading = loading,
            onClick = onRegisterClick
        )
    }
}