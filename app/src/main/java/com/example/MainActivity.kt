package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Scoreboard
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Scoreboard
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.MainDestination
import com.example.game.RummyViewModel
import com.example.ui.screens.GameTableScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.ScoreboardScreen
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldContainer
import com.example.ui.theme.FeltDeep
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryText
import com.example.ui.theme.Rummy249Theme
import com.example.ui.theme.SurfaceObsidian

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            Rummy249Theme {
                Rummy249App()
            }
        }
    }
}

@Composable
fun Rummy249App(
    viewModel: RummyViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val showBottomBar = state.destination != MainDestination.TABLE

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = FeltDeep,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = SurfaceObsidian,
                    contentColor = IvoryText
                ) {
                    NavigationBarItem(
                        selected = state.destination == MainDestination.LOBBY,
                        onClick = { viewModel.navigateTo(MainDestination.LOBBY) },
                        icon = {
                            Icon(
                                imageVector = if (state.destination == MainDestination.LOBBY) Icons.Filled.Style else Icons.Outlined.Style,
                                contentDescription = stringResource(R.string.tab_lobby)
                            )
                        },
                        label = { Text(stringResource(R.string.tab_lobby)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BrassGold,
                            selectedTextColor = BrassGold,
                            indicatorColor = BrassGoldContainer,
                            unselectedIconColor = IvoryMuted,
                            unselectedTextColor = IvoryMuted
                        ),
                        modifier = Modifier.testTag("tab_lobby")
                    )

                    NavigationBarItem(
                        selected = state.destination == MainDestination.SCOREBOARD,
                        onClick = { viewModel.navigateTo(MainDestination.SCOREBOARD) },
                        icon = {
                            Icon(
                                imageVector = if (state.destination == MainDestination.SCOREBOARD) Icons.Filled.Scoreboard else Icons.Outlined.Scoreboard,
                                contentDescription = stringResource(R.string.tab_scoreboard)
                            )
                        },
                        label = { Text("Pool ${state.config.poolLimit}") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BrassGold,
                            selectedTextColor = BrassGold,
                            indicatorColor = BrassGoldContainer,
                            unselectedIconColor = IvoryMuted,
                            unselectedTextColor = IvoryMuted
                        ),
                        modifier = Modifier.testTag("tab_scoreboard")
                    )

                    NavigationBarItem(
                        selected = state.destination == MainDestination.RULES,
                        onClick = { viewModel.navigateTo(MainDestination.RULES) },
                        icon = {
                            Icon(
                                imageVector = if (state.destination == MainDestination.RULES) Icons.Filled.MenuBook else Icons.Outlined.MenuBook,
                                contentDescription = stringResource(R.string.tab_rules)
                            )
                        },
                        label = { Text(stringResource(R.string.tab_rules)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BrassGold,
                            selectedTextColor = BrassGold,
                            indicatorColor = BrassGoldContainer,
                            unselectedIconColor = IvoryMuted,
                            unselectedTextColor = IvoryMuted
                        ),
                        modifier = Modifier.testTag("tab_rules")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(
                targetState = state.destination,
                animationSpec = tween(180),
                label = "screen_fade"
            ) { destination ->
                when (destination) {
                    MainDestination.LOBBY -> LobbyScreen(
                        state = state,
                        onPlayerCountChange = viewModel::updatePlayerCount,
                        onPoolLimitChange = viewModel::updatePoolLimit,
                        onStartMatch = viewModel::startNewChampionship,
                        onResumeMatch = viewModel::resumeTable,
                        onNavigate = viewModel::navigateTo
                    )

                    MainDestination.TABLE -> GameTableScreen(
                        state = state,
                        onBackToLobby = { viewModel.navigateTo(MainDestination.LOBBY) },
                        onNavigate = viewModel::navigateTo,
                        onDrawClosed = viewModel::drawFromClosedDeck,
                        onDrawOpen = viewModel::drawFromOpenDeck,
                        onToggleCard = viewModel::toggleCardSelection,
                        onAutoSort = viewModel::autoSortHand,
                        onSortBySuit = viewModel::sortBySuitGroups,
                        onGroupSelected = viewModel::groupSelectedCards,
                        onMoveSelected = viewModel::moveSelectedCard,
                        onDiscard = viewModel::discardSelectedCard,
                        onRequestDrop = { viewModel.setShowDropDialog(true) },
                        onConfirmDrop = viewModel::confirmHumanDrop,
                        onDismissDrop = { viewModel.setShowDropDialog(false) },
                        onRequestDeclare = { viewModel.setShowDeclareDialog(true) },
                        onConfirmDeclare = viewModel::confirmHumanDeclare,
                        onDismissDeclare = { viewModel.setShowDeclareDialog(false) },
                        onDismissWrongShow = viewModel::dismissWrongShowBanner,
                        onNextRound = viewModel::proceedNextRound,
                        onNewMatch = viewModel::startNewChampionship
                    )

                    MainDestination.SCOREBOARD -> ScoreboardScreen(
                        state = state,
                        onBack = {
                            if (state.hasActiveMatch) viewModel.navigateTo(MainDestination.TABLE)
                            else viewModel.navigateTo(MainDestination.LOBBY)
                        },
                        onOpenRecordDialog = { viewModel.setShowRecordRoundDialog(true) },
                        onDismissRecordDialog = { viewModel.setShowRecordRoundDialog(false) },
                        onSaveManualRound = viewModel::recordManualRound,
                        onUndoLastRound = viewModel::undoLastRound,
                        onResetPool = viewModel::resetPoolScores
                    )

                    MainDestination.RULES -> RulesScreen(
                        poolLimit = state.config.poolLimit,
                        onBack = {
                            if (state.hasActiveMatch) viewModel.navigateTo(MainDestination.TABLE)
                            else viewModel.navigateTo(MainDestination.LOBBY)
                        }
                    )
                }
            }
        }
    }
}
