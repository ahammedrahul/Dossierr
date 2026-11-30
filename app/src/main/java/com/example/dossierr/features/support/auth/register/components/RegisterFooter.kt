
package com.example.dossierr.features.support.auth.register.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp

@Composable
fun RegisterFooter(
    onLoginClick: () -> Unit,
    onTermsClick: () -> Unit = {},
    onPrivacyClick: () -> Unit = {},
) {
    val uriHandler = LocalUriHandler.current
    val primaryBlue = Color(0xFF0083B0)

    val annotatedTermsPrivacyText = buildAnnotatedString {
        append("By creating an account you agree to our ")

        val termsLink = LinkAnnotation.Clickable(
            tag = "TERMS",
            styles = TextLinkStyles(
                style = SpanStyle(
                    color = primaryBlue,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                )
            ),
        ) {
            onTermsClick()
            runCatching { uriHandler.openUri("https://dossierr.com/terms") }
        }
        withLink(termsLink) {
            append("Terms of Service")
        }

        append(" and ")

        val privacyLink = LinkAnnotation.Clickable(
            tag = "PRIVACY",
            styles = TextLinkStyles(
                style = SpanStyle(
                    color = primaryBlue,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                )
            ),
        ) {
            onPrivacyClick()
            runCatching { uriHandler.openUri("https://dossierr.com/privacy") }
        }
        withLink(privacyLink) {
            append("Privacy Policy")
        }

        append(".")
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Already have an account?",
                color = MaterialTheme.colorScheme.onSurface
            )

            TextButton(
                onClick = onLoginClick
            ) {
                Text(
                    text = "Sign In",
                    color = primaryBlue,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            text = annotatedTermsPrivacyText,
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        )
    }
}

