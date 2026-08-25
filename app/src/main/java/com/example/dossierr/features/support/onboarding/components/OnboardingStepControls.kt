package com.example.dossierr.features.support.onboarding.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingStepControls(
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    isLastStep: Boolean = false,
    isLoading: Boolean = false,
    nextButtonEnabled: Boolean = true
) {

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.spacedBy(12.dp),
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        // =================================================
        // Back Button
        // =================================================

        if (onBack != null) {

            OutlinedButton(
                onClick = onBack,
                enabled = !isLoading,
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Back"
                )
            }
        }

        // =================================================
        // Continue / Complete Profile
        // =================================================

        Button(
            onClick = onNext,
            enabled =
                nextButtonEnabled &&
                        !isLoading,
            modifier = Modifier.weight(1f)
        ) {

            if (isLoading) {

                CircularProgressIndicator(
                    modifier =
                        Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )

            } else {

                Text(
                    text =
                        if (isLastStep) {
                            "Complete Profile"
                        } else {
                            "Continue"
                        }
                )
            }
        }
    }
}