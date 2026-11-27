package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.*
import com.example.ui.theme.MahalluTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MahalluViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            // Collect preference state flows
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val primaryColorHex by viewModel.primaryColorHex.collectAsStateWithLifecycle()
            val secondaryColorHex by viewModel.secondaryColorHex.collectAsStateWithLifecycle()
            val logoEmoji by viewModel.logoEmoji.collectAsStateWithLifecycle()
            val logoUri by viewModel.logoUri.collectAsStateWithLifecycle()
            val isGuestMode by viewModel.isGuestMode.collectAsStateWithLifecycle()

            MahalluTheme(
                themeMode = themeMode,
                primaryColorHex = primaryColorHex,
                secondaryColorHex = secondaryColorHex
            ) {
                var currentTab by remember { mutableStateOf(0) }

                // Collect state flows
                val families by viewModel.families.collectAsStateWithLifecycle()
                val members by viewModel.members.collectAsStateWithLifecycle()
                val registryRecords by viewModel.registryRecords.collectAsStateWithLifecycle()
                val transactions by viewModel.financialTransactions.collectAsStateWithLifecycle()
                val meetings by viewModel.meetingRecords.collectAsStateWithLifecycle()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        Column {
                            TopAppBar(
                                navigationIcon = {
                                    if (currentTab == 5 || currentTab == 6) {
                                        IconButton(onClick = { currentTab = 0 }) {
                                            Icon(
                                                imageVector = Icons.Default.ArrowBack,
                                                contentDescription = "Back to Home",
                                                tint = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                    } else {
                                        Box(modifier = Modifier.padding(start = 12.dp, end = 4.dp)) {
                                            AppLogo(
                                                logoEmoji = logoEmoji,
                                                logoUri = logoUri,
                                                size = 32.dp,
                                                fallbackIcon = Icons.Default.AccountBalance,
                                                tintColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                    }
                                },
                                title = {
                                    Column {
                                        Text(
                                            text = when (currentTab) {
                                                5 -> "ഉദ്യോഗസ്ഥ പ്രൊഫൈൽ (Profile)"
                                                6 -> "ആപ്പ് ക്രമീകരണങ്ങൾ (Settings)"
                                                else -> "മഹല്ല് ഡിജിറ്റൽ അസിസ്റ്റന്റ്"
                                            },
                                            fontSize = 18.sp,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Text(
                                            text = when (currentTab) {
                                                5 -> "Officer credentials & security parameters"
                                                6 -> "Visual options, content database & local keys"
                                                else -> "Mahallu Admin Suite - Secure & Decentralized"
                                            },
                                            fontSize = 10.sp,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                actions = {
                                    if (families.isNotEmpty() && currentTab < 5) {
                                        IconButton(
                                            onClick = {
                                                viewModel.seedSampleData()
                                            },
                                            modifier = Modifier.testTag("seed_data_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = "Re-seed Demo Data",
                                                tint = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                    }
                                    // Top right profile button
                                    IconButton(
                                        onClick = { currentTab = 5 },
                                        modifier = Modifier.testTag("action_profile_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AccountCircle,
                                            contentDescription = "Profile Details",
                                            tint = if (currentTab == 5) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            )

                            // Thin beautiful yellow bar for Guest Mode active state
                            if (isGuestMode) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFF9C74F)) // Beautiful Amber/Gold color
                                        .padding(vertical = 4.dp, horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = "Guest Mode Active",
                                            modifier = Modifier.size(14.dp),
                                            tint = Color.Black
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "ഗസ്റ്റ് മോഡ് (ഡെമോ കാണുന്നതിനായി സാമ്പിൾ വിവരങ്ങൾ ലോഡ് ചെയ്തിരിക്കുന്നു)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black
                                        )
                                    }
                                }
                            }
                        }
                    },
                    bottomBar = {
                        // Only show bottom navigation for main screens to keep it simple and clean
                        if (currentTab < 5) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.testTag("main_navigation_bar")
                            ) {
                                NavigationBarItem(
                                    selected = currentTab == 0,
                                    onClick = { currentTab = 0 },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                                    label = { Text("ഹോം (Home)", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                    alwaysShowLabel = true,
                                    modifier = Modifier.testTag("nav_home")
                                )
                                NavigationBarItem(
                                    selected = currentTab == 1,
                                    onClick = { currentTab = 1 },
                                    icon = { Icon(Icons.Default.People, contentDescription = "Survey") },
                                    label = { Text("സർവ്വേ (Survey)", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                    alwaysShowLabel = true,
                                    modifier = Modifier.testTag("nav_survey")
                                )
                                NavigationBarItem(
                                    selected = currentTab == 2,
                                    onClick = { currentTab = 2 },
                                    icon = { Icon(Icons.Default.Description, contentDescription = "Registers") },
                                    label = { Text("രജിസ്റ്റർ (Reg)", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                    alwaysShowLabel = true,
                                    modifier = Modifier.testTag("nav_registers")
                                )
                                NavigationBarItem(
                                    selected = currentTab == 3,
                                    onClick = { currentTab = 3 },
                                    icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Finance") },
                                    label = { Text("ധനകാര്യം", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                    alwaysShowLabel = true,
                                    modifier = Modifier.testTag("nav_finance")
                                )
                                NavigationBarItem(
                                    selected = currentTab == 4,
                                    onClick = { currentTab = 4 },
                                    icon = { Icon(Icons.Default.Leaderboard, contentDescription = "Admin") },
                                    label = { Text("അഡ്മിൻ", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                    alwaysShowLabel = true,
                                    modifier = Modifier.testTag("nav_admin")
                                )
                            }
                        }
                    },
                    floatingActionButton = {
                        // Settings button bottom right corner (hidden when already on Settings/Profile screens)
                        if (currentTab < 5) {
                            FloatingActionButton(
                                onClick = { currentTab = 6 },
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .testTag("floating_settings_button")
                                    .padding(bottom = 16.dp, end = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "App Settings"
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
                        when (currentTab) {
                            0 -> DashboardScreen(
                                viewModel = viewModel,
                                families = families,
                                members = members,
                                transactions = transactions,
                                onNavigateToTab = { currentTab = it }
                            )
                            1 -> SurveyScreen(
                                viewModel = viewModel,
                                families = families,
                                members = members
                            )
                            2 -> RegisterScreen(
                                viewModel = viewModel,
                                registryRecords = registryRecords
                            )
                            3 -> FinanceScreen(
                                viewModel = viewModel,
                                transactions = transactions,
                                families = families
                            )
                            4 -> AdminScreen(
                                viewModel = viewModel,
                                meetings = meetings,
                                members = members,
                                families = families
                            )
                            5 -> ProfileScreen(
                                viewModel = viewModel
                            )
                            6 -> SettingsScreen(
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }
    }
}
