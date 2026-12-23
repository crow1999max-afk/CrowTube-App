package com.crow.crowtube.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.crow.crowtube.ui.screens.DownloadScreen
import com.crow.crowtube.ui.screens.HistoryScreen
import com.crow.crowtube.ui.screens.SettingsScreen
import com.crow.crowtube.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrowTubeApp(viewModel: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("تحميل", "السجل", "الإعدادات")
    val icons = listOf(Icons.Default.Download, Icons.Default.History, Icons.Default.Settings)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "CrowTube",
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        icon = { Icon(icons[index], contentDescription = title) },
                        label = { Text(title) },
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> DownloadScreen(viewModel)
                1 -> HistoryScreen(viewModel)
                2 -> SettingsScreen()
            }
        }
    }
}