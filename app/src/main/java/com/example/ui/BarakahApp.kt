package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.PrayerTimeCalculator
import com.example.data.UiState
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IbadahScreen
import com.example.ui.screens.IbadahTab
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.MoreTab
import com.example.ui.screens.TasksScreen

enum class BarakahDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    HOME("Beranda", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    TASKS("Tugas", Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle, "nav_tasks"),
    FINANCE("Keuangan", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_finance"),
    IBADAH("Ibadah", Icons.Rounded.Mosque, Icons.Outlined.Mosque, "nav_ibadah"),
    MORE("Lainnya", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_more"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarakahApp(
    viewModel: BarakahViewModel,
    userName: String,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    var currentDestination by remember { mutableStateOf(BarakahDestination.HOME) }
    var activeIbadahTab by remember { mutableStateOf(IbadahTab.SHOLAT) }
    var activeMoreTab by remember { mutableStateOf(MoreTab.AGENDA) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val transactionsState by viewModel.transactionsState.collectAsStateWithLifecycle()
    val prayerLogsState by viewModel.prayerLogsState.collectAsStateWithLifecycle()
    val quranProgressState by viewModel.quranProgressState.collectAsStateWithLifecycle()
    val dzikirState by viewModel.dzikirState.collectAsStateWithLifecycle()
    val agendaState by viewModel.agendaState.collectAsStateWithLifecycle()
    val quizResultsState by viewModel.quizResultsState.collectAsStateWithLifecycle()
    val gratitudeState by viewModel.gratitudeState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (currentDestination != BarakahDestination.HOME) {
        BackHandler {
            currentDestination = BarakahDestination.HOME
        }
    }

    val cityId = (profileState as? UiState.Success)?.data?.cityId ?: "jakarta"
    val todayKey = remember { PrayerTimeCalculator.formatDateKey() }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = if (currentDestination == BarakahDestination.HOME) "Barakah" else currentDestination.label,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = { showSignOutDialog = true },
                            modifier = Modifier.testTag("sign_out_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "Keluar akun",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                    windowInsets = WindowInsets.statusBars,
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        BarakahDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        Spacer(Modifier.weight(0.2f))
                        BarakahDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(
                        targetState = currentDestination,
                        label = "destination_crossfade",
                    ) { destination ->
                        when (destination) {
                            BarakahDestination.HOME -> HomeScreen(
                                userName = userName,
                                cityId = cityId,
                                todayKey = todayKey,
                                tasksState = tasksState,
                                transactionsState = transactionsState,
                                prayerLogsState = prayerLogsState,
                                quranProgressState = quranProgressState,
                                dzikirState = dzikirState,
                                agendaState = agendaState,
                                quizResultsState = quizResultsState,
                                gratitudeState = gratitudeState,
                                onTogglePrayer = viewModel::togglePrayer,
                                onNavigateTasks = { currentDestination = BarakahDestination.TASKS },
                                onNavigateFinance = { currentDestination = BarakahDestination.FINANCE },
                                onNavigateIbadah = { tab ->
                                    activeIbadahTab = tab
                                    currentDestination = BarakahDestination.IBADAH
                                },
                                onNavigateMore = { tab ->
                                    activeMoreTab = tab
                                    currentDestination = BarakahDestination.MORE
                                },
                            )

                            BarakahDestination.TASKS -> TasksScreen(
                                tasksState = tasksState,
                                todayKey = todayKey,
                                onAddTask = viewModel::addTask,
                                onUpdateTask = viewModel::updateTask,
                                onToggleTask = viewModel::toggleTask,
                                onDeleteTask = viewModel::deleteTask,
                            )

                            BarakahDestination.FINANCE -> FinanceScreen(
                                transactionsState = transactionsState,
                                todayKey = todayKey,
                                onAddTransaction = viewModel::addTransaction,
                                onUpdateTransaction = viewModel::updateTransaction,
                                onDeleteTransaction = viewModel::deleteTransaction,
                            )

                            BarakahDestination.IBADAH -> IbadahScreen(
                                selectedTab = activeIbadahTab,
                                onSelectTab = { activeIbadahTab = it },
                                cityId = cityId,
                                todayKey = todayKey,
                                prayerLogsState = prayerLogsState,
                                quranProgressState = quranProgressState,
                                dzikirState = dzikirState,
                                onSelectCity = viewModel::selectCity,
                                onTogglePrayer = viewModel::togglePrayer,
                                onMarkLastRead = viewModel::markLastRead,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onSaveDzikir = viewModel::saveDzikir,
                            )

                            BarakahDestination.MORE -> MoreHubScreen(
                                selectedTab = activeMoreTab,
                                onSelectTab = { activeMoreTab = it },
                                todayKey = todayKey,
                                agendaState = agendaState,
                                quizResultsState = quizResultsState,
                                gratitudeState = gratitudeState,
                                onAddAgenda = viewModel::addAgendaEvent,
                                onToggleReminder = viewModel::toggleAgendaReminder,
                                onDeleteAgenda = viewModel::deleteAgendaEvent,
                                onSaveQuizResult = viewModel::saveQuizAttempt,
                                onAddGratitude = viewModel::addGratitudeNote,
                                onDeleteGratitude = viewModel::deleteGratitudeNote,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Keluar dari Barakah?") },
            text = {
                Text("Data Anda tetap aman tersimpan di cloud dan akan kembali saat Anda masuk lagi dengan akun Google yang sama.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        signOutUser(credentialManager, scope)
                    },
                    modifier = Modifier.testTag("confirm_sign_out_button"),
                ) {
                    Text("Keluar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Batal")
                }
            },
        )
    }
}
