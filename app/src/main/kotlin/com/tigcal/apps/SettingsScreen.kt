package com.tigcal.apps

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tigcal.apps.ui.theme.TigcalAppsTheme

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory),
    onBack: () -> Unit
) {
    val themeState by viewModel.themeState.collectAsStateWithLifecycle()

    SettingsContent(
        themeState = themeState,
        onBack = onBack,
        onThemeSelect = { viewModel.setTheme(it) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    themeState: String,
    onBack: () -> Unit,
    onThemeSelect: (String) -> Unit
) {
    var showThemeDialog by remember { mutableStateOf(false) }

    val themeEntries = stringArrayResource(R.array.theme_entries)
    val themeValues = stringArrayResource(R.array.theme_values)

    val currentThemeLabel = themeEntries.getOrNull(themeValues.indexOf(themeState)) ?: themeState
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(text = stringResource(id = R.string.settings_header))
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_back),
                            contentDescription = stringResource(id = R.string.menu_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    scrolledContainerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                scrollBehavior = scrollBehavior,
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            item {
                SettingsHeader(title = stringResource(id = R.string.settings_appearance))
            }
            item {
                SettingsItem(
                    title = stringResource(id = R.string.settings_theme),
                    summary = currentThemeLabel,
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_palette),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    onClick = { showThemeDialog = true }
                )
            }
            item {
                HorizontalDivider()
            }
        }

        if (showThemeDialog) {
            ThemeSelectionDialog(
                initialValue = themeState,
                entries = themeEntries,
                values = themeValues,
                onDismiss = { showThemeDialog = false },
                onSelect = { newValue ->
                    onThemeSelect(newValue)
                    showThemeDialog = false
                }
            )
        }
    }
}

@Composable
private fun SettingsHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsItem(
    title: String,
    summary: String,
    icon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    ListItem(
        modifier = Modifier.clickable(
            onClick = onClick,
            role = Role.Button
        ),
        headlineContent = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
        },
        supportingContent =  {
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingContent = icon
    )
}

@Composable
private fun ThemeSelectionDialog(
    initialValue: String,
    entries: Array<String>,
    values: Array<String>,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(id = R.string.settings_theme_choose)) },
        text = {
            Column(Modifier.selectableGroup()) {
                values.forEachIndexed { index, value ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = (value == initialValue),
                                onClick = { onSelect(value) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (value == initialValue),
                            onClick = null
                        )
                        Text(
                            text = entries[index],
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = android.R.string.cancel))
            }
        }
    )
}

@PreviewLightDark
@Composable
private fun SettingsScreenPreview() {
    TigcalAppsTheme {
        SettingsContent(
            themeState = "default",
            onBack = {},
            onThemeSelect = {}
        )
    }
}
