package com.tigcal.apps

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tigcal.apps.ui.AppListItem

enum class MainScreenItems(
    @StringRes val labelResource: Int,
    @DrawableRes val painterResource: Int
) {
    ANDROID(R.string.menu_android, R.drawable.ic_android),
    WEB(R.string.menu_web, R.drawable.ic_web),
    OTHERS(R.string.menu_others, R.drawable.ic_others),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: AppViewModel = viewModel(factory = AppViewModel.Factory),
    onOpenClick: (App) -> Unit,
    onShareClick: (App) -> Unit,
    onAboutClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onFeedbackClick: () -> Unit,
    onAppClick: (App) -> Unit
) {
    val androidApps by viewModel.androidApps.collectAsStateWithLifecycle()
    val webApps by viewModel.webApps.collectAsStateWithLifecycle()
    val otherApps by viewModel.otherApps.collectAsStateWithLifecycle()

    val navigationSuiteItemColours = NavigationSuiteDefaults.itemColors(
        navigationBarItemColors = NavigationBarItemDefaults.colors(
            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedTextColor = MaterialTheme.colorScheme.primaryContainer,
        ),
        navigationRailItemColors = NavigationRailItemDefaults.colors(
            indicatorColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedIconColor = MaterialTheme.colorScheme.primaryContainer,
            selectedTextColor = MaterialTheme.colorScheme.primaryContainer,
        )
    )

    var selectedItem by remember { mutableStateOf(MainScreenItems.ANDROID) }
    NavigationSuiteScaffold(
        navigationSuiteItems = {
            MainScreenItems.entries.forEach { item ->
                item(
                    selected = selectedItem == item,
                    onClick = { selectedItem = item },
                    icon = {
                        Icon(
                            painter = painterResource(item.painterResource),
                            contentDescription = stringResource(item.labelResource),
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = { Text(stringResource(item.labelResource)) },
                    colors = navigationSuiteItemColours,
                )
            }
        }
    ) {
        var menuExpanded by remember { mutableStateOf(false) }
        val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                TopAppBar(
                    title = {
                        Text(text = stringResource(selectedItem.labelResource))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        scrolledContainerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    actions = {
                        IconButton(onClick = { menuExpanded = menuExpanded.not() }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_more),
                                contentDescription = stringResource(id = R.string.menu_more)
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(stringResource(id = R.string.about_header))
                                },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_about),
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onAboutClick()
                                },
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(stringResource(id = R.string.settings_header))
                                },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_settings),
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onSettingsClick()
                                },
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = {
                                    Text(stringResource(id = R.string.send_feedback_header))
                                },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_send_feedback),
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onFeedbackClick()
                                },
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                )
            }
        ) { padding ->
            val currentApps = when (selectedItem) {
                MainScreenItems.ANDROID -> androidApps
                MainScreenItems.WEB -> webApps
                MainScreenItems.OTHERS -> otherApps
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(currentApps) { app ->
                    AppListItem(
                        app = app,
                        onClick = { onAppClick(app) },
                        onOpenApp = { onOpenClick(app) },
                        onShareApp = { onShareClick(app) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
