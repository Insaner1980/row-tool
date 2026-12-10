package com.finnvek.rowtool.ui

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.finnvek.rowtool.ui.theme.rowToolColors

@Composable
internal fun secondaryDialogActionColors() = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
internal fun confirmDialogActionColors() = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.rowToolColors.dialogConfirm)

@Composable
internal fun primaryTextActionColors() = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.rowToolColors.primaryReadable)

@Composable
internal fun destructiveDialogActionColors() =
    ButtonDefaults.textButtonColors(
        containerColor = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
    )
