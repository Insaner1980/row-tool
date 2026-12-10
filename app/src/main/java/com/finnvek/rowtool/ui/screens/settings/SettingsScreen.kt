package com.finnvek.rowtool.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.finnvek.rowtool.R
import com.finnvek.rowtool.data.preferences.AppPreferences
import com.finnvek.rowtool.data.preferences.ThemeMode
import com.finnvek.rowtool.ui.RowToolSectionHeadingText
import com.finnvek.rowtool.ui.theme.RowToolDimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreenContent(
    preferences: AppPreferences,
    versionName: String,
    actions: SettingsScreenActions,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = actions.onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_back),
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
            )
        },
    ) { contentPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier =
                    Modifier
                        .widthIn(max = RowToolDimens.MaxContentWidth)
                        .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = RowToolDimens.Space32),
            ) {
                item { SectionTitle(stringResource(R.string.settings_appearance)) }
                item { ThemeOptions(preferences.themeMode, actions.onThemeMode) }
                item { LanguageSetting() }
                item { SectionDivider() }
                item { SectionTitle(stringResource(R.string.settings_counter)) }
                item {
                    ToggleRow(
                        title = stringResource(R.string.settings_haptics),
                        summary = stringResource(R.string.settings_haptics_summary),
                        checked = preferences.hapticFeedbackEnabled,
                        onCheckedChange = actions.onHaptics,
                    )
                }
                item {
                    ToggleRow(
                        title = stringResource(R.string.settings_keep_awake),
                        summary = stringResource(R.string.settings_keep_awake_summary),
                        checked = preferences.keepScreenAwake,
                        onCheckedChange = actions.onKeepAwake,
                    )
                }
                item { SectionDivider() }
                item { SectionTitle(stringResource(R.string.settings_data)) }
                item {
                    ActionRow(
                        title = stringResource(R.string.action_export),
                        summary = stringResource(R.string.settings_export_summary),
                        onClick = actions.onExport,
                    )
                }
                item {
                    ActionRow(
                        title = stringResource(R.string.action_import),
                        summary = stringResource(R.string.settings_import_summary),
                        onClick = actions.onImport,
                    )
                }
                item { SectionDivider() }
                item { SectionTitle(stringResource(R.string.settings_about)) }
                item {
                    Column(
                        modifier =
                            Modifier.padding(
                                horizontal = RowToolDimens.Space16,
                                vertical = RowToolDimens.Space12,
                            ),
                        verticalArrangement = Arrangement.spacedBy(RowToolDimens.Space8),
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.settings_version, versionName),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(R.string.settings_finnvek),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = stringResource(R.string.settings_privacy),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(R.string.settings_business_model),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    RowToolSectionHeadingText(
        text = text,
        modifier =
            Modifier
                .padding(horizontal = RowToolDimens.Space16, vertical = RowToolDimens.Space8)
                .semantics { heading() },
    )
}

private val ThemeTrackPadding = 6.dp
private val ThemeOptionHorizontalPadding = RowToolDimens.Space8

@Composable
private fun ThemeOptions(
    selectedMode: ThemeMode,
    onThemeMode: (ThemeMode) -> Unit,
) {
    val options =
        listOf(
            ThemeMode.LIGHT to stringResource(R.string.settings_theme_light),
            ThemeMode.DARK to stringResource(R.string.settings_theme_dark),
            ThemeMode.SYSTEM to stringResource(R.string.settings_theme_system),
        )
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelLarge
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = RowToolDimens.Space16)) {
        val availableLabelWidth =
            with(LocalDensity.current) {
                ((maxWidth - ThemeTrackPadding * 2) / options.size - ThemeOptionHorizontalPadding * 2).toPx()
            }
        val stacked =
            remember(options, labelStyle, availableLabelWidth) {
                options.any { (_, label) -> textMeasurer.measure(label, labelStyle, maxLines = 1).size.width > availableLabelWidth }
            }
        val trackShape = if (stacked) MaterialTheme.shapes.large else CircleShape
        val optionShape = if (stacked) MaterialTheme.shapes.medium else CircleShape
        val track =
            Modifier
                .fillMaxWidth()
                .selectableGroup()
                .background(MaterialTheme.colorScheme.surfaceVariant, trackShape)
                .padding(ThemeTrackPadding)
        if (stacked) {
            Column(track) {
                for ((mode, label) in options) {
                    ThemeOption(label, mode == selectedMode, { onThemeMode(mode) }, optionShape, Modifier.fillMaxWidth())
                }
            }
        } else {
            Row(track) {
                for ((mode, label) in options) {
                    ThemeOption(label, mode == selectedMode, { onThemeMode(mode) }, optionShape, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ThemeOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .clip(shape)
                .then(if (selected) Modifier.background(MaterialTheme.colorScheme.primary) else Modifier)
                .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
                .heightIn(min = RowToolDimens.MinimumTouchSize)
                .padding(horizontal = ThemeOptionHorizontalPadding, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    summary: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .toggleable(
                    value = checked,
                    role = Role.Switch,
                    onValueChange = onCheckedChange,
                ).heightIn(min = RowToolDimens.MinimumTouchSize)
                .padding(horizontal = RowToolDimens.Space16, vertical = RowToolDimens.Space12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RowToolDimens.Space12),
    ) {
        SettingText(
            title = title,
            summary = summary,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
internal fun ActionRow(
    title: String,
    summary: String,
    onClick: () -> Unit,
) {
    SettingText(
        title = title,
        summary = summary,
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = RowToolDimens.MinimumTouchSize)
                .padding(horizontal = RowToolDimens.Space16, vertical = RowToolDimens.Space12),
    )
}

@Composable
private fun SettingText(
    title: String,
    summary: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(RowToolDimens.Space4),
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = summary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SectionDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}
