package mx.uanl.fime.voley

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsVolleyball
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import mx.uanl.fime.voley.ui.screens.HistoryScreen
import mx.uanl.fime.voley.ui.screens.LiveMatchScreen
import mx.uanl.fime.voley.ui.screens.ProfileScreen
import mx.uanl.fime.voley.ui.screens.RoutinesScreen
import mx.uanl.fime.voley.ui.theme.CasinoColors
import mx.uanl.fime.voley.ui.theme.FimeVoleyTheme
import mx.uanl.fime.voley.viewmodel.*

private enum class AppTab(val label: String, val icon: ImageVector) {
    LIVE("En Vivo", Icons.Default.SportsVolleyball),
    HISTORY("Historial", Icons.Default.History),
    ROUTINES("Rutinas", Icons.Default.FitnessCenter),
    PROFILE("Perfil", Icons.Default.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as FimeVoleyApplication
        val factory = VoleyViewModelFactory(app.repository)

        setContent {
            FimeVoleyTheme {
                FimeVoleyRootApp(factory = factory)
            }
        }
    }
}

@Composable
private fun FimeVoleyRootApp(factory: VoleyViewModelFactory) {
    var selectedTab by remember { mutableStateOf(AppTab.LIVE) }

    val liveVm: LiveMatchViewModel = viewModel(factory = factory)
    val historyVm: HistoryViewModel = viewModel(factory = factory)
    val routinesVm: RoutinesViewModel = viewModel(factory = factory)
    val profileVm: ProfileViewModel = viewModel(factory = factory)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CasinoColors.BgObsidian,
        bottomBar = {
            NavigationBar(
                containerColor = CasinoColors.BgDeep,
                tonalElevation = 8.dp
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CasinoColors.FimeNeon,
                            selectedTextColor = CasinoColors.FimeNeon,
                            indicatorColor = CasinoColors.FimeForest.copy(alpha = 0.30f),
                            unselectedIconColor = CasinoColors.TextSecondary,
                            unselectedTextColor = CasinoColors.TextSecondary
                        )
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
            when (selectedTab) {
                AppTab.LIVE -> LiveMatchScreen(viewModel = liveVm)
                AppTab.HISTORY -> HistoryScreen(viewModel = historyVm)
                AppTab.ROUTINES -> RoutinesScreen(viewModel = routinesVm)
                AppTab.PROFILE -> ProfileScreen(viewModel = profileVm)
            }
        }
    }
}
