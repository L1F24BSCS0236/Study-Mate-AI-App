package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.ui.screens.*
import com.example.ui.theme.StudyMateAITheme
import com.example.ui.viewmodel.StudyMateViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: StudyMateViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var isDarkTheme by remember { mutableStateOf(false) }

            StudyMateAITheme(darkTheme = isDarkTheme) {
                val session by viewModel.userSession.collectAsState()

                if (!session.isLoggedIn) {
                    AuthScreen(viewModel = viewModel, onAuthSuccess = {
                        // User successfully logged in
                    })
                } else {
                    AppShell(
                        viewModel = viewModel,
                        isDarkTheme = isDarkTheme,
                        onThemeToggle = { isDarkTheme = it }
                    )
                }
            }
        }
    }
}

@Composable
fun AppShell(
    viewModel: StudyMateViewModel,
    isDarkTheme: Boolean,
    onThemeToggle: (Boolean) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("app_shell"),
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("bottom_nav_bar")
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("tab_home")
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "Planner") },
                    label = { Text("Planner", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("tab_planner")
                )

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Psychology, contentDescription = "AI Assistant") },
                    label = { Text("AI", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("tab_ai")
                )

                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.StickyNote2, contentDescription = "Notes") },
                    label = { Text("Notes", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("tab_notes")
                )

                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("tab_profile")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(viewModel = viewModel, onNavigateToTab = { selectedTab = it })
                1 -> PlannerScreen(viewModel = viewModel)
                2 -> AiScreen(viewModel = viewModel)
                3 -> NotesScreen(viewModel = viewModel)
                4 -> ProfileScreen(
                    viewModel = viewModel,
                    onLogout = { selectedTab = 0 },
                    isDarkTheme = isDarkTheme,
                    onThemeToggle = onThemeToggle
                )
            }
        }
    }
}
