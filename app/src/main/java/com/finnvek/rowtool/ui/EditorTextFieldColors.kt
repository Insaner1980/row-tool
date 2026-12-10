package com.finnvek.rowtool.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import com.finnvek.rowtool.ui.theme.rowToolColors

@Composable
internal fun editorTextFieldColors(): TextFieldColors {
    val fill = MaterialTheme.rowToolColors.inputFill
    val foreground = MaterialTheme.colorScheme.onSurfaceVariant
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = fill,
        unfocusedContainerColor = fill,
        disabledContainerColor = fill.copy(alpha = 0.4f),
        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
        focusedLabelColor = foreground,
        unfocusedLabelColor = foreground,
        focusedBorderColor = MaterialTheme.colorScheme.primaryContainer,
        cursorColor = MaterialTheme.rowToolColors.dialogConfirm,
        errorContainerColor = MaterialTheme.colorScheme.errorContainer,
        errorTextColor = MaterialTheme.colorScheme.onErrorContainer,
        errorLabelColor = MaterialTheme.colorScheme.onErrorContainer,
        errorSupportingTextColor = MaterialTheme.colorScheme.onErrorContainer,
        errorBorderColor = MaterialTheme.colorScheme.onErrorContainer,
        errorCursorColor = MaterialTheme.colorScheme.onErrorContainer,
    )
}
