
package com.example.dossierr.features.support.auth.login.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.dossierr.features.support.auth.components.AuthButton
import com.example.dossierr.features.support.auth.components.AuthTextField
import com.example.dossierr.features.support.auth.components.PasswordVisibilityToggle

@Composable
fun LoginForm(
    email: String,
    password: String,
    passwordVisible: Boolean,
    loading: Boolean,
    emailError: String? = null,
    passwordError: String? = null,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onLoginClick: () -> Unit
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        AuthTextField(
            value = email,
            onValueChange = onEmailChange,
            label = "Email",
            error = emailError,
            enabled = !loading
        )

        AuthTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = "Password",
            error = passwordError,
            enabled = !loading,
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

        TextButton(
            modifier = Modifier
                .align(Alignment.End)
                .offset(y = (-8).dp),
            onClick = onForgotPasswordClick
        ) {
            Text(
                text = "Forgot Password?",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFFD32F2F)
            )
        }

        AuthButton(
            text = "Sign In",
            loading = loading,
            onClick = onLoginClick
        )
    }
}

