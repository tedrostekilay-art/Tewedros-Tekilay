package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.data.YouthCouncilDatabase
import com.example.data.YouthCouncilRepository
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize SQLite Room database and single-source-of-truth repository
        val database = YouthCouncilDatabase.getDatabase(applicationContext)
        val repository = YouthCouncilRepository(database.youthCouncilDao())
        
        // Instantiate ViewModel via constructor-injection Factory
        val viewModel = ViewModelProvider(
            this,
            ViewModelFactory(repository)
        )[YouthCouncilViewModel::class.java]

        setContent {
            MyApplicationTheme {
                val currentScreen by viewModel.currentScreen.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        @OptIn(ExperimentalMaterial3Api::class)
                        TopAppBar(
                            title = {
                                Text(
                                    text = "BGR Youth Council",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.primary
                            ),
                            actions = {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = "Verified Council App",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(end = 16.dp)
                                )
                            }
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("main_bottom_navigation")
                        ) {
                            NavigationBarItem(
                                selected = currentScreen == Screen.DASHBOARD,
                                onClick = { viewModel.navigateTo(Screen.DASHBOARD) },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Home,
                                        contentDescription = "Home"
                                    )
                                },
                                label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("nav_item_dashboard")
                            )
                            NavigationBarItem(
                                selected = currentScreen == Screen.REGISTRY,
                                onClick = { viewModel.navigateTo(Screen.REGISTRY) },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Groups,
                                        contentDescription = "የሰላም ሚና"
                                    )
                                },
                                label = { Text("የሰላም ሚና", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("nav_item_registry")
                            )
                            NavigationBarItem(
                                selected = currentScreen == Screen.PEACE_FORUM,
                                onClick = { viewModel.navigateTo(Screen.PEACE_FORUM) },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Forum,
                                        contentDescription = "Peace Hub"
                                    )
                                },
                                label = { Text("Peace Hub", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("nav_item_peace_forum")
                            )
                            NavigationBarItem(
                                selected = currentScreen == Screen.AI_ADVISOR,
                                onClick = { viewModel.navigateTo(Screen.AI_ADVISOR) },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.SupportAgent,
                                        contentDescription = "AI Advisor"
                                    )
                                },
                                label = { Text("AI Advisor", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("nav_item_ai_advisor")
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Smoothly animate between views to enrich user experience
                        AnimatedContent(
                            targetState = currentScreen,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "screen_transition"
                        ) { screen ->
                            when (screen) {
                                Screen.DASHBOARD -> DashboardScreen(viewModel = viewModel)
                                Screen.OPPORTUNITIES -> OpportunitiesScreen(viewModel = viewModel)
                                Screen.REGISTRY -> RegistryScreen(viewModel = viewModel)
                                Screen.PEACE_FORUM -> PeaceForumScreen(viewModel = viewModel)
                                Screen.AI_ADVISOR -> AIAdvisorScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
