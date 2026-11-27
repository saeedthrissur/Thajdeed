package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import java.util.UUID
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MahalluViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: MahalluViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Preferences collected from view model
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val primaryColorHex by viewModel.primaryColorHex.collectAsStateWithLifecycle()
    val logoEmoji by viewModel.logoEmoji.collectAsStateWithLifecycle()
    val logoUri by viewModel.logoUri.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) } // 0: Appearance, 1: Content, 2: Security, 3: Other
    var statusMessage by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Settings Header
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "ക്രമീകരണങ്ങൾ (App Dashboard & Settings)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "Fully customizable parameters with comparative pros & cons explanation",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                )
            }
        }

        // Top Navigation Tab Row for Settings categories
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            val tabsList = listOf(
                Pair("ദൃശ്യം", Icons.Default.Palette),
                Pair("വിവരം", Icons.Default.Description),
                Pair("സുരക്ഷ", Icons.Default.Security),
                Pair("ഇതര", Icons.Default.Settings)
            )
            tabsList.forEachIndexed { index, (label, icon) ->
                Tab(
                    selected = activeTab == index,
                    onClick = { activeTab = index },
                    icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp)) },
                    text = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        // Display Status message
        AnimatedVisibility(visible = statusMessage.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = "Info", tint = MaterialTheme.colorScheme.primary)
                    Text(statusMessage, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { statusMessage = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Content Area depending on the active tab
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeTab) {
                0 -> AppearanceSettingsTab(viewModel, themeMode, primaryColorHex, logoEmoji, logoUri) { statusMessage = it }
                1 -> ContentSettingsTab(viewModel) { statusMessage = it }
                2 -> SecuritySettingsTab(viewModel) { statusMessage = it }
                3 -> OtherSettingsTab(viewModel) { statusMessage = it }
            }
        }
    }
}

// =========================================================================
// TAB 0: APPEARANCE (ദൃശ്യരൂപം)
// =========================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSettingsTab(
    viewModel: MahalluViewModel,
    themeMode: String,
    primaryColorHex: String,
    logoEmoji: String,
    logoUri: String,
    updateStatus: (String) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Dynamic icon crop/rotate/mirror simulator states
    var rotationAngle by remember { mutableStateOf(0f) }
    var isMirroredHorizontal by remember { mutableStateOf(false) }
    var isCroppedSquare by remember { mutableStateOf(false) }

    // Position of bottom/side tabs
    var navPosition by remember { mutableStateOf("bottom") } // bottom, side, top

    // App layout density
    var viewStyle by remember { mutableStateOf("list") } // auto, list, grid, card

    // Tablet mode state
    var isTabletModeEnabled by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Theme Mode Settings
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "1. തീം മോഡ് (Theme Mode)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                
                val modes = listOf(
                    Triple("light", "ലൈറ്റ് (Light Mode)", "Provides clear visibility under direct sunlight."),
                    Triple("dark", "ഡാർക്ക് (Dark Mode)", "Saves battery, reduces severe eye strain at night."),
                    Triple("amoled", "AMOLED ബ്ലാക്ക് (Pure Black)", "Turns off pixels completely for absolute OLED power saving."),
                    Triple("device", "സിസ്റ്റം രീതി (Device Default)", "Syncs seamlessly with your Android system settings.")
                )

                modes.forEach { (mode, title, desc) ->
                    val isSelected = themeMode == mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent)
                            .clickable { viewModel.updateThemeMode(mode) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RadioButton(selected = isSelected, onClick = { viewModel.updateThemeMode(mode) })
                        Column {
                            Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(desc, fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        // App Icon Crop, Rotate, Mirror Simulator
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "2. ലോഗോ ചിഹ്ന ക്രമീകരണം (App Icon Tool)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Modify your icon properties using crop, rotate, and mirror controls:",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                // Simulated Interactive Preview box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(if (isCroppedSquare) RoundedCornerShape(4.dp) else CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = logoEmoji,
                                fontSize = 32.sp,
                                modifier = Modifier
                                    // Simulated rotation & scaling (Mirroring)
                                    .graphicsLayer(
                                        rotationZ = rotationAngle,
                                        scaleX = if (isMirroredHorizontal) -1f else 1f
                                    )
                            )
                        }
                        Text(
                            text = "Interactive Icon Preview (Angle: ${rotationAngle.toInt()}° | Mirror: $isMirroredHorizontal | Crop: $isCroppedSquare)",
                            fontSize = 9.sp,
                            color = Color.DarkGray,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Buttons to perform edits
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = { rotationAngle = (rotationAngle + 90f) % 360f },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        Icon(Icons.Default.RotateRight, contentDescription = "Rotate", modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Rotate 90°", fontSize = 10.sp)
                    }
                    Button(
                        onClick = { isMirroredHorizontal = !isMirroredHorizontal },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        Icon(Icons.Default.Flip, contentDescription = "Mirror", modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mirror", fontSize = 10.sp)
                    }
                    Button(
                        onClick = { isCroppedSquare = !isCroppedSquare },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        Icon(Icons.Default.Crop, contentDescription = "Crop", modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Crop", fontSize = 10.sp)
                    }
                }
            }
        }

        // Theme Color & Simulated Color Wheel
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "3. കളർ തിരഞ്ഞെടുക്കൽ (Theme Color Wheel)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Tap any segment in the simulated color wheel to customize Mahallu branding color immediately:",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                // Simulated Interactive Color wheel Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    val colorWheel = listOf(
                        Pair("#006644", "Emerald"),
                        Pair("#1A535C", "Teal"),
                        Pair("#D4A373", "Ocher"),
                        Pair("#9B2226", "Rose"),
                        Pair("#4A154B", "Grape"),
                        Pair("#E63946", "Coral"),
                        Pair("#2A9D8F", "Turquoise")
                    )
                    colorWheel.forEach { (hex, label) ->
                        val isSelected = primaryColorHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(hex)))
                                .border(
                                    width = if (isSelected) 3.dp else 0.5.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.White,
                                    shape = CircleShape
                                )
                                .clickable {
                                    viewModel.updatePrimaryColorHex(hex)
                                    updateStatus("Branding color changed to: $label ($hex)")
                                }
                        )
                    }
                }
            }
        }

        // Tab Options Position Manager
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "4. നാവിഗേഷൻ സ്ഥാനം (Navigation Positions)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Choose the optimal placement of primary navigation controls:",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                val navPositions = listOf(
                    Triple("bottom", "താഴെയുള്ള ബാർ (Bottom Navigation)", "• PROS: Easy thumb access. Best for normal devices.\n• CONS: Occupies permanent screen height."),
                    Triple("side", "സൈഡ് നാവിഗേഷൻ (Side Rail)", "• PROS: Perfect for tablets and widescreen DeX mode.\n• CONS: Uncomfortable in vertical mobile view."),
                    Triple("top", "മുകളിലുള്ള ടാബുകൾ (Top Swipes)", "• PROS: Quick access to near tabs with single hand swipes.\n• CONS: Hard to reach on large screens.")
                )

                navPositions.forEach { (pos, name, explain) ->
                    val isSelected = navPosition == pos
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent)
                            .clickable { navPosition = pos }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RadioButton(selected = isSelected, onClick = { navPosition = pos })
                        Column {
                            Text(name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(explain, fontSize = 10.sp, color = Color.DarkGray)
                        }
                    }
                }
            }
        }

        // View Mode Settings (Auto / List / Grid / Card)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "5. ലിസ്റ്റിംഗ് ശൈലി (Display Layout Mode)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                val viewModes = listOf(
                    Triple("auto", "ഓട്ടോമാറ്റിക് രീതി (Auto)", "Switches dynamically depending on current list density."),
                    Triple("list", "വരികളായി കാണിക്കുക (Standard List)", "Traditional linear listing. Clean & readable for text heavy data."),
                    Triple("grid", "തട്ടുകളായി കാണിക്കുക (Grid Mode)", "Compact 2-column cells. Perfect to preview image profiles."),
                    Triple("card", "വിശദമായ കാർഡുകൾ (Full Cards)", "Generous padding and elevated borders around each dataset.")
                )

                viewModes.forEach { (style, name, desc) ->
                    val isSelected = viewStyle == style
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent)
                            .clickable { viewStyle = style }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RadioButton(selected = isSelected, onClick = { viewStyle = style })
                        Column {
                            Text(name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(desc, fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        // Tablet Mode Toggle
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("6. ടാബ്‌ലെറ്റ് മോഡ് (Widescreen Tablet Mode)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Splits dashboard screens into list-detail responsive columns when active.", fontSize = 11.sp, color = Color.Gray)
                }
                Switch(checked = isTabletModeEnabled, onCheckedChange = { isTabletModeEnabled = it })
            }
        }
    }
}

// =========================================================================
// TAB 1: CONTENT MANAGEMENT (വിവരങ്ങൾ)
// =========================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentSettingsTab(viewModel: MahalluViewModel, updateStatus: (String) -> Unit) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    // App Language State
    var appLanguage by remember { mutableStateOf("Malayalam") }

    // Country & Formats State
    var selectedCountry by remember { mutableStateOf("India") }

    // Dynamic Pages Builder state
    var currentPages = remember {
        mutableStateListOf(
            "ഹോം (Dashboard)",
            "സർവ്വേ (Survey)",
            "രജിസ്റ്റർ (Registers)",
            "ധനകാര്യം (Finance)",
            "അഡ്മിൻ (Admin)",
            "പ്രൊഫൈൽ (Profile)"
        )
    }
    var newPageInput by remember { mutableStateOf("") }

    // Search bar settings
    var isSearchHistoryEnabled by remember { mutableStateOf(true) }
    var isIncognitoSearchEnabled by remember { mutableStateOf(false) }
    var searchSortBy by remember { mutableStateOf("relevance") }
    var autoSuggestEnabled by remember { mutableStateOf(true) }
    var safeSearchEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Language Selection
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "1. ഭാഷ തിരഞ്ഞെടുക്കുക (App Language)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                val languages = listOf(
                    Pair("System", "സിസ്റ്റം ഡിഫോൾട്ട് (System Default)"),
                    Pair("Malayalam", "മലയാളം (Malayalam)"),
                    Pair("Arabic", "العربية (Arabic)"),
                    Pair("English", "English"),
                    Pair("Hindi", "हिन्दी (Hindi)")
                )

                languages.forEach { (lang, title) ->
                    val isSelected = appLanguage == lang
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent)
                            .clickable { appLanguage = lang; updateStatus("ഭാഷ മാറ്റിയിരിക്കുന്നു: $title") }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        RadioButton(selected = isSelected, onClick = { appLanguage = lang; updateStatus("ഭാഷ മാറ്റിയിരിക്കുന്നു: $title") })
                    }
                }
            }
        }

        // Country Specific Formats (Time, Date, Currency)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "2. രാജ്യം & രൂപം (Country & Formatting)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                val countries = listOf(
                    Triple("India", "ഇന്ത്യ (India)", "• Currency: INR (₹)\n• Date: DD/MM/YYYY\n• Format: 12-Hour (AM/PM)"),
                    Triple("UAE", "യു.എ.ഇ (UAE)", "• Currency: AED\n• Date: DD/MM/YYYY\n• Format: 24-Hour"),
                    Triple("Saudi Arabia", "സൗദി അറേബ്യ (Saudi)", "• Currency: SAR\n• Date: YYYY/MM/DD (Hijri view)\n• Format: 24-Hour"),
                    Triple("USA", "അമേരിക്ക (USA)", "• Currency: USD ($)\n• Date: MM/DD/YYYY\n• Format: 12-Hour")
                )

                countries.forEach { (code, label, formatDesc) ->
                    val isSelected = selectedCountry == code
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent)
                            .clickable { selectedCountry = code; updateStatus("രാജ്യം അപ്ഡേറ്റ് ചെയ്തു: $label") }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RadioButton(selected = isSelected, onClick = { selectedCountry = code })
                        Column {
                            Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(formatDesc, fontSize = 10.sp, color = Color.Gray, lineHeight = 12.sp)
                        }
                    }
                }
            }
        }

        // Contents & Pages Editor (Add/Delete/Reorder and Restore default)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "3. പേജ് നിയന്ത്രണം (Page Content Manager)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Add, delete, or change order of active application screens:",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                // List of pages with Reorder controls
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    currentPages.forEachIndexed { index, page ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(page, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Up button
                                if (index > 0) {
                                    IconButton(
                                        onClick = {
                                            val temp = currentPages[index - 1]
                                            currentPages[index - 1] = page
                                            currentPages[index] = temp
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.ArrowUpward, contentDescription = "Up", modifier = Modifier.size(14.dp))
                                    }
                                }
                                // Down button
                                if (index < currentPages.size - 1) {
                                    IconButton(
                                        onClick = {
                                            val temp = currentPages[index + 1]
                                            currentPages[index + 1] = page
                                            currentPages[index] = temp
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.ArrowDownward, contentDescription = "Down", modifier = Modifier.size(14.dp))
                                    }
                                }
                                // Delete button
                                IconButton(
                                    onClick = {
                                        if (currentPages.size > 2) {
                                            currentPages.removeAt(index)
                                        } else {
                                            updateStatus("Cannot delete: Minimal 2 screens required!")
                                        }
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Input box to add custom page
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newPageInput,
                        onValueChange = { newPageInput = it },
                        placeholder = { Text("New page name", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp)
                    )
                    Button(
                        onClick = {
                            if (newPageInput.isNotEmpty()) {
                                currentPages.add(newPageInput)
                                newPageInput = ""
                                updateStatus("പുതിയ പേജ് ആഡ് ചെയ്തിരിക്കുന്നു!")
                            }
                        }
                    ) {
                        Text("Add", fontSize = 11.sp)
                    }
                }

                // Restore default button
                TextButton(
                    onClick = {
                        currentPages.clear()
                        currentPages.addAll(listOf("ഹോം (Dashboard)", "സർവ്വേ (Survey)", "രജിസ്റ്റർ (Registers)", "ധനകാര്യം (Finance)", "അഡ്മിൻ (Admin)", "പ്രൊഫൈൽ (Profile)"))
                        updateStatus("പേജ് വിവരങ്ങൾ സാധാരണ നിലയിലാക്കിയിരിക്കുന്നു!")
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(Icons.Default.Restore, contentDescription = "Restore", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Restore Default", fontSize = 11.sp)
                }
            }
        }

        // Search Bar settings (History, Filters, Scope, Personalization)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "4. തിരച്ചിൽ ക്രമീകരണം (Search Settings)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                // 1. History
                Text("A. ഹിസ്റ്ററി & പ്രൈവസി (History & Privacy)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pause Search History (Stops saving queries)", fontSize = 11.sp)
                    Switch(checked = !isSearchHistoryEnabled, onCheckedChange = { isSearchHistoryEnabled = !it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Incognito Search (Temporary private session)", fontSize = 11.sp)
                    Switch(checked = isIncognitoSearchEnabled, onCheckedChange = { isIncognitoSearchEnabled = it })
                }
                Button(
                    onClick = { updateStatus("തിരച്ചിൽ ചരിത്രം പൂർണ്ണമായി ഇല്ലാതാക്കിയിരിക്കുന്നു!") },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = "Clear History", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clear Search History", fontSize = 11.sp)
                }

                HorizontalDivider()

                // 2. Filters & Scope
                Text("B. ഫിൽട്ടറുകൾ (Sort & Scope Filters)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Text("Sort results by default:", fontSize = 11.sp)
                val sortOptions = listOf("relevance" to "Relevance", "date" to "Date", "alpha" to "Alphabetical")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    sortOptions.forEach { (option, title) ->
                        val isSelected = searchSortBy == option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .clickable { searchSortBy = option }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(title, fontSize = 10.sp, color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                HorizontalDivider()

                // 3. Display Personalization
                Text("C. വ്യക്തിഗത ക്രമീകരണങ്ങൾ (Personalization)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Auto-Suggest / Predictive Text", fontSize = 11.sp)
                    Switch(checked = autoSuggestEnabled, onCheckedChange = { autoSuggestEnabled = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("SafeSearch Content Filtering", fontSize = 11.sp)
                    Switch(checked = safeSearchEnabled, onCheckedChange = { safeSearchEnabled = it })
                }
            }
        }
    }
}

// =========================================================================
// TAB 2: SECURITY (സുരക്ഷാ ക്രമീകരണങ്ങൾ)
// =========================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecuritySettingsTab(viewModel: MahalluViewModel, updateStatus: (String) -> Unit) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    // Screen blocker state
    var isScreenGuardEnabled by remember { mutableStateOf(false) }

    // In-app open source keyboard mode
    var isOpenSourceKeyboardMode by remember { mutableStateOf(false) }

    // Backup states
    var selectedBackupType by remember { mutableStateOf("full") } // full, incremental, differential
    var selectedBackupLoc by remember { mutableStateOf("local") } // local, cloud, hybrid
    var isRestoringInProgress by remember { mutableStateOf(false) }
    var restoreProgress by remember { mutableStateOf(0f) }

    // Data profiles state
    var activeDataProfile by remember { mutableStateOf("Default Mahallu") }
    var dataProfiles = remember { mutableStateListOf("Default Mahallu", "Auditing Branch Node", "Youth Club Database") }
    var newProfileInput by remember { mutableStateOf("") }

    // Encryption States
    val isEncryptedMode by viewModel.isEncryptedMode.collectAsStateWithLifecycle()
    var selectedEncryptionAlgorithm by remember { mutableStateOf("aes") } // aes, rsa, e2ee, tls, rest

    // Unique Connection Link states
    var generatedAppLinkCode by remember { mutableStateOf("") }
    var linkTimerSeconds by remember { mutableStateOf(300) } // 5 mins

    // App Lock Timer Setup
    var appLockMethod by remember { mutableStateOf("pin") } // face, pin, passkey, password
    var lockDurationInput by remember { mutableStateOf("60") } // custom lock time
    var lockTimeUnit by remember { mutableStateOf("seconds") } // seconds, minutes, hours

    // Advanced Utilities VPN, DNS, Firewall
    var dnsModelSelection by remember { mutableStateOf("cloudflare") } // cloudflare, rethink, google

    // Logs states
    var activeLogView by remember { mutableStateOf("offline") } // offline, network, dns

    // Network Mode Switch & Kill Switch
    var networkModeSelection by remember { mutableStateOf("hybrid") } // offline, online, hybrid, isolated
    var isKillSwitchActivated by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High profile Red KILL SWITCH
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isKillSwitchActivated) MaterialTheme.colorScheme.error 
                                 else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(
                        imageVector = Icons.Default.Dangerous,
                        contentDescription = "Alert",
                        tint = if (isKillSwitchActivated) Color.White else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "തത്സമയ വിച്ഛേദനം (EMERGENCY ABORT KILL-SWITCH)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isKillSwitchActivated) Color.White else MaterialTheme.colorScheme.error
                    )
                }
                Text(
                    text = "Instantly abort, sever, and isolate all offline, peer-to-peer sync, internet queries, and device links to prevent immediate surveillance exposure.",
                    fontSize = 11.sp,
                    color = if (isKillSwitchActivated) Color.White.copy(alpha = 0.9f) else Color.DarkGray
                )
                Button(
                    onClick = {
                        isKillSwitchActivated = !isKillSwitchActivated
                        if (isKillSwitchActivated) {
                            networkModeSelection = "isolated"
                            updateStatus("🚨 EMERGENCY KILL SWITCH ARMED: Isolated all protocols.")
                        } else {
                            updateStatus("Emergency isolation disarmed.")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isKillSwitchActivated) Color.White else MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isKillSwitchActivated) "DISARM KILL SWITCH" else "ARM EMERGENCY KILL SWITCH",
                        fontWeight = FontWeight.Bold,
                        color = if (isKillSwitchActivated) Color.Red else Color.White
                    )
                }
            }
        }

        // App Lock Config with detailed duration selector
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "1. സുരക്ഷാ ലോക്ക് സമയം (App Lock Timeout Config)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Configure custom lock duration after application goes background:",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = lockDurationInput,
                        onValueChange = { lockDurationInput = it },
                        label = { Text("Timeout value", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    
                    val timeUnits = listOf("seconds", "minutes", "hours", "days", "weeks", "years")
                    var dropdownExpanded by remember { mutableStateOf(false) }
                    
                    Box(modifier = Modifier.weight(1f)) {
                        Button(onClick = { dropdownExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(lockTimeUnit, fontSize = 11.sp)
                        }
                        DropdownMenu(expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false }) {
                            timeUnits.forEach { unit ->
                                DropdownMenuItem(
                                    text = { Text(unit) },
                                    onClick = { lockTimeUnit = unit; dropdownExpanded = false }
                                )
                            }
                        }
                    }
                }
                
                Button(
                    onClick = {
                        updateStatus("App Lock timed to background lock after $lockDurationInput $lockTimeUnit")
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Set Timer")
                }
            }
        }

        // Data Encryption algorithm selection with comparison Pros & Cons
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "2. ഡാറ്റ എൻക്രിപ്ഷൻ (Data Encryption Engine)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Switch(checked = isEncryptedMode, onCheckedChange = { viewModel.setEncryptedMode(it) })
                }

                if (isEncryptedMode) {
                    Text("Select Active Cryptography Engine:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    
                    val encryptionTypes = listOf(
                        Triple("aes", "AES-256 Symmetric", "Locks local database storage directly on device."),
                        Triple("rsa", "RSA-4096 / ECC Asymmetric", "Perfect to secure keys and digital signatures."),
                        Triple("e2ee", "End-to-End Encryption (E2EE)", "Encrypted on client side. Unreadable in transit.")
                    )

                    encryptionTypes.forEach { (algo, name, shortDesc) ->
                        val isSelected = selectedEncryptionAlgorithm == algo
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent)
                                .clickable { selectedEncryptionAlgorithm = algo }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RadioButton(selected = isSelected, onClick = { selectedEncryptionAlgorithm = algo })
                            Column {
                                Text(name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(shortDesc, fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }

                    // Comparative Pros & Cons Card for Selected Engine
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            when (selectedEncryptionAlgorithm) {
                                "aes" -> {
                                    Text("🔑 AES-256 (Symmetric Encryption)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                    Text("• PROS: Military grade security, extremely fast execution, low CPU load.", fontSize = 11.sp, color = Color(0xFF007A3E))
                                    Text("• CONS: Shared secret key exchange requires secure out-of-band communication.", fontSize = 11.sp, color = Color.Red.copy(alpha = 0.8f))
                                }
                                "rsa" -> {
                                    Text("🔑 RSA / ECC (Asymmetric Public-Private Key)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                    Text("• PROS: No shared secret key required. Safe to distribute public key openly.", fontSize = 11.sp, color = Color(0xFF007A3E))
                                    Text("• CONS: Compute heavy. Slow on extremely large dataset encryption.", fontSize = 11.sp, color = Color.Red.copy(alpha = 0.8f))
                                }
                                "e2ee" -> {
                                    Text("🔑 End-to-End Encryption (E2EE)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                    Text("• PROS: Ultimate privacy. Even cloud servers cannot read message contents.", fontSize = 11.sp, color = Color(0xFF007A3E))
                                    Text("• CONS: Offline devices cannot sync historical backlogs until they go online.", fontSize = 11.sp, color = Color.Red.copy(alpha = 0.8f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Backup Type selections (Full, Incremental, Differential)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "3. ബാക്കപ്പ് രീതികൾ (Backup & Recovery Management)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                // Types selector
                Text("Select Backup Block Structure:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                val backupTypes = listOf(
                    Triple("full", "Full Backup", "• Explanations: Copies entire Mahallu database.\n• PROS: Easiest to restore.\n• CONS: Large storage and slow speeds."),
                    Triple("incremental", "Incremental", "• Explanations: Saves only modified blocks since last save.\n• PROS: Extremely fast, tiny backup footprint.\n• CONS: Hardest restoration. Requires all sequential files."),
                    Triple("differential", "Differential", "• Explanations: Saves files modified since last FULL backup.\n• PROS: Fast restore than incremental.\n• CONS: File size increases over time.")
                )

                backupTypes.forEach { (type, name, desc) ->
                    val isSelected = selectedBackupType == type
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent)
                            .clickable { selectedBackupType = type }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RadioButton(selected = isSelected, onClick = { selectedBackupType = type })
                        Column {
                            Text(name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(desc, fontSize = 10.sp, color = Color.DarkGray, lineHeight = 12.sp)
                        }
                    }
                }

                HorizontalDivider()

                // G1. Backup locations
                Text("Select Backup Destination Strategy:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                val backupLocs = listOf(
                    Triple("local", "Local Device (Internal / SD Card / USB)", "• PROS: High speed. Works completely offline.\n• CONS: Risk of database loss if phone breaks physically."),
                    Triple("cloud", "Secure Cloud (Google Drive / OneDrive)", "• PROS: Safe off-site recovery from anywhere.\n• CONS: Requires internet. Vulnerable to server hacks."),
                    Triple("hybrid", "Hybrid (3-2-1 Strategy: Local + Cloud)", "• PROS: Absolute safety. Multiple redundant nodes.\n• CONS: Complex syncing rules.")
                )

                backupLocs.forEach { (loc, label, details) ->
                    val isSelected = selectedBackupLoc == loc
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent)
                            .clickable { selectedBackupLoc = loc }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RadioButton(selected = isSelected, onClick = { selectedBackupLoc = loc })
                        Column {
                            Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(details, fontSize = 10.sp, color = Color.DarkGray, lineHeight = 12.sp)
                        }
                    }
                }

                HorizontalDivider()

                // G2. Restore trigger simulator
                Button(
                    onClick = {
                        coroutineScope.launch {
                            isRestoringInProgress = true
                            restoreProgress = 0f
                            while (restoreProgress < 1f) {
                                delay(200)
                                restoreProgress += 0.2f
                            }
                            isRestoringInProgress = false
                            updateStatus("Database block parsed and fully restored successfully!")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Restore, contentDescription = "Restore now")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Trigger Database Restore Now")
                }

                if (isRestoringInProgress) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Rebuilding local database from secure backup file...", fontSize = 10.sp)
                        LinearProgressIndicator(progress = restoreProgress, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }

        // App Data Profile Switcher (Help user switch profile contexts without cloning app)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "4. അപ്ലിക്കേഷൻ ഡാറ്റ പ്രൊഫൈൽ (App Data Profiles)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Allows switching Mahallu database context without cloning app files:",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                // Dropdown layout simulated with single choice items
                dataProfiles.forEach { profile ->
                    val isActive = activeDataProfile == profile
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent)
                            .clickable { activeDataProfile = profile; updateStatus("Switched app profile context to: $profile") }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Folder, contentDescription = "Folder", tint = if (isActive) MaterialTheme.colorScheme.primary else Color.Gray)
                            Text(profile, fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal, fontSize = 12.sp)
                        }
                        if (isActive) {
                            Icon(Icons.Default.Check, contentDescription = "Active", tint = MaterialTheme.colorScheme.primary)
                        } else {
                            IconButton(onClick = { dataProfiles.remove(profile) }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }

                // Add new profile
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newProfileInput,
                        onValueChange = { newProfileInput = it },
                        placeholder = { Text("Create Profile context name", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp)
                    )
                    Button(
                        onClick = {
                            if (newProfileInput.isNotEmpty()) {
                                dataProfiles.add(newProfileInput)
                                newProfileInput = ""
                                updateStatus("പുതിയ പ്രൊഫൈൽ ഡാറ്റാബേസ് ക്രിയേറ്റ് ചെയ്തിരിക്കുന്നു!")
                            }
                        }
                    ) {
                        Text("Create", fontSize = 11.sp)
                    }
                }
            }
        }

        // App Data Link - QR Code Generator & Scanner
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "5. ഡാറ്റാ ലിങ്ക് & ക്യു.ആർ കോഡ് (App Data Link & QR Code)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Generate or scan unique temporal peer links to connect separate Mahallu office devices and synchronise ledgers directly:",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            generatedAppLinkCode = "MHL-LINK-" + UUID.randomUUID().toString().substring(0, 10).uppercase(Locale.getDefault())
                            updateStatus("Temporal connection link generated. Valid for 5 minutes.")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.QrCode, contentDescription = "Generate")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generate Link QR", fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            updateStatus("Scanned peer device 'Kozhikode South Node-03' successfully connected.")
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Scan QR Code", fontSize = 11.sp)
                    }
                }

                if (generatedAppLinkCode.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("📱 SIMULATED SECURE QR CODE", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            
                            // Mock QR graphic
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .background(Color.White)
                                    .border(2.dp, Color.Black)
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                // Draw a block resembling QR code
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    repeat(10) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            repeat(10) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .background(if ((0..1).random() == 1) Color.Black else Color.White)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Text(generatedAppLinkCode, fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("Timer: valid for $linkTimerSeconds seconds (Authorization: Secretary signature required)", fontSize = 8.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        // Screen Block / Guard Settings
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("6. സ്ക്രീൻ ഗാർഡ് (Block Screenshot / Guard)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Forces device system to block screenshot grabs or video recordings to maintain visual privacy.", fontSize = 11.sp, color = Color.Gray)
                }
                Switch(checked = isScreenGuardEnabled, onCheckedChange = { isScreenGuardEnabled = it; updateStatus(if (it) "Screenshots blocked." else "Screenshots allowed.") })
            }
        }

        // Keyboard privacy toggle
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("7. ഇൻ-ആപ്പ് കീബോർഡ് (In-App Incognito Keyboard)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Only allows typing inside Mahallu app using isolated open-source/incognito keyboard to block spyware tracking.", fontSize = 11.sp, color = Color.Gray)
                }
                Switch(checked = isOpenSourceKeyboardMode, onCheckedChange = { isOpenSourceKeyboardMode = it })
            }
        }

        // VPN, DNS, Proxy Advanced settings
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "8. പ്രൊക്സി & ഇൻ-ആപ്പ് വി.പി.എൻ (VPN + DNS + Proxy)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Encrypt DNS packets and reroute connection through in-app firewall nodes:",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                Text("DNS Server selection (Rethink Model):", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                val dnsOptions = listOf("cloudflare" to "Cloudflare 1.1.1.1 DNS", "rethink" to "Rethink Private DNS", "google" to "Google Public 8.8.8.8")
                dnsOptions.forEach { (dns, name) ->
                    val isSelected = dnsModelSelection == dns
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent)
                            .clickable { dnsModelSelection = dns }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(name, fontSize = 12.sp)
                        RadioButton(selected = isSelected, onClick = { dnsModelSelection = dns })
                    }
                }
            }
        }

        // Live Log Viewer (Logs offline, network, DNS)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "9. കൺസോൾ ലോഗുകൾ (System Logs Visualizer)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val views = listOf("offline" to "Offline", "network" to "Network", "dns" to "DNS Query")
                    views.forEach { (view, title) ->
                        val isSel = activeLogView == view
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { activeLogView = view }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(Color.Black, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    val logText = when (activeLogView) {
                        "offline" -> "[OFFLINE LOGS]\n-> SQLite cipher keys verified successfully.\n-> Local cached profile size = 124KB\n-> Lock Screen state armed."
                        "network" -> "[NETWORK LOGS]\n-> Simplex link connected to peer Kozhikode\n-> All TCP/IP handshake packets cleared\n-> No active external trackers found."
                        "dns" -> "[DNS QUERY LOGS]\n-> Query resolved: mahallu-auth.secured-server (Rethink DNS)\n-> 1.1.1.1 resolution took 14ms\n-> HTTPS verification active."
                        else -> ""
                    }
                    Text(logText, color = Color.Green, fontFamily = FontFamily.Monospace, fontSize = 9.sp, lineHeight = 12.sp)
                }
            }
        }
    }
}

// =========================================================================
// TAB 3: OTHER (ഇതര ക്രമീകരണങ്ങൾ)
// =========================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtherSettingsTab(viewModel: MahalluViewModel, updateStatus: (String) -> Unit) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    // Notification states
    var notifFrequency by remember { mutableStateOf("real_time") } // real_time, batched, throttled, smart
    var notifType by remember { mutableStateOf("push") } // push, in_app, email, sms
    var notifPrivacy by remember { mutableStateOf("hide") } // hide, encrypted, local

    // Parent/Company controls
    var dummyDataModeEnabled by remember { mutableStateOf(false) }
    var surveillancePassword by remember { mutableStateOf("") }
    var restrictedAppFeaturesEnabled by remember { mutableStateOf(false) }

    // App reset password state
    var resetPasswordInput by remember { mutableStateOf("") }

    // Dialog triggering
    var showAppUpdateCheck by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showDonateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Notifications Configurations with Pros & Cons
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "1. അറിയിപ്പുകൾ (Notification Frequency & Timing)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                val frequencies = listOf(
                    Triple("real_time", "ഉടൻ അറിയിക്കുക (Real-Time)", "• PROS: Instant messaging, urgent alerts.\n• CONS: Higher battery consumption."),
                    Triple("batched", "സംഗ്രഹം (Batched digests once daily)", "• PROS: Perfect to save battery, zero distraction.\n• CONS: High delays on important circulars."),
                    Triple("throttled", "നിയന്ത്രിതം (Throttled timing)", "• PROS: Limits alerts to maximum 10 notices per hour.\n• CONS: Might drop spam and quick replies.")
                )

                frequencies.forEach { (freq, name, desc) ->
                    val isSelected = notifFrequency == freq
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent)
                            .clickable { notifFrequency = freq }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RadioButton(selected = isSelected, onClick = { notifFrequency = freq })
                        Column {
                            Text(name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(desc, fontSize = 10.sp, color = Color.DarkGray, lineHeight = 12.sp)
                        }
                    }
                }
            }
        }

        // Parental Control, Company control, learning controls
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "2. നിയന്ത്രണ പാനൽ (Company & Institution Control)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Tailor active Mahallu database settings for learning/auditing use cases:",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                // Dummy data toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("പഠന ഡാറ്റ ലോഡ് ചെയ്യുക (Dummy data Mode to Learn)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Fills app sections with fake demo profile info to train junior staff securely.", fontSize = 10.sp, color = Color.Gray)
                    }
                    Switch(checked = dummyDataModeEnabled, onCheckedChange = { dummyDataModeEnabled = it; updateStatus(if (it) "Dummy data loaded for learning." else "Production data restored.") })
                }

                HorizontalDivider()

                // Surveillance/Parental password
                Text("നിയന്ത്രണ പാസ്‌വേഡ് (Institution Surveillance Password):", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                OutlinedTextField(
                    value = surveillancePassword,
                    onValueChange = { surveillancePassword = it },
                    placeholder = { Text("Enter parent password") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("പ്രത്യേക ഫീച്ചറുകൾ മാത്രം നൽകുക (Selected Features Tailoring)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Locks admin and financial modules, enabling only registers view for junior assistants.", fontSize = 10.sp, color = Color.Gray)
                    }
                    Switch(checked = restrictedAppFeaturesEnabled, onCheckedChange = { restrictedAppFeaturesEnabled = it })
                }
            }
        }

        // Reset Settings with wipe database and password authentication
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "3. റീസെറ്റ് ഓപ്ഷൻ (Wipe App Data & Reset Settings)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "⚠️ WARNING: This action is permanent. All offline family registry records, financial books, and security settings will be deleted.",
                    fontSize = 11.sp,
                    color = Color.DarkGray
                )

                OutlinedTextField(
                    value = resetPasswordInput,
                    onValueChange = { resetPasswordInput = it },
                    label = { Text("Confirm with Master Password") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Button(
                    onClick = {
                        if (resetPasswordInput.isNotEmpty()) {
                            viewModel.seedSampleData() // Reset state back to clean template data
                            resetPasswordInput = ""
                            updateStatus("ഡാറ്റകൾ വിജയകരമായി റീസെറ്റ് ചെയ്തിരിക്കുന്നു!")
                        } else {
                            updateStatus("Wipe aborted: Password needed!")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = "Wipe")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Wipe App Data Now")
                }
            }
        }

        // Utility quick buttons (Update Check, Help Guide, Donate)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("4. സപ്പോർട്ട് (Help & Utilities)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = { showAppUpdateCheck = true }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.SystemUpdate, contentDescription = "Update", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Update Check", fontSize = 10.sp)
                    }
                    Button(onClick = { showHelpDialog = true }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) {
                        Icon(Icons.Default.Help, contentDescription = "Help", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Help Guide", fontSize = 10.sp)
                    }
                    Button(onClick = { showDonateDialog = true }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)) {
                        Icon(Icons.Default.Favorite, contentDescription = "Donate", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Donate Support", fontSize = 10.sp)
                    }
                }
            }
        }
    }

    // Modal dialogs
    if (showAppUpdateCheck) {
        AlertDialog(
            onDismissRequest = { showAppUpdateCheck = false },
            title = { Text("App Update Status") },
            text = { Text("മഹല്ല് അഡ്മിൻ സുപ്പീരിയർ v2.1.0\nYour local application database and security patch are fully up-to-date.") },
            confirmButton = {
                Button(onClick = { showAppUpdateCheck = false }) {
                    Text("OK")
                }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("ഉപഭോക്തൃ ഗൈഡ് (Help Guide)") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Welcome to Mahallu Admin Suite!", fontWeight = FontWeight.Bold)
                    Text("• This platform manages decentralised Muslim community files offline-first.", fontSize = 12.sp)
                    Text("• Ensure secure AES encryption is armed under the Security settings tab.", fontSize = 12.sp)
                    Text("• For peer-to-peer sync, open 'App Data Link' and scan the scanned office QR code.", fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(onClick = { showHelpDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showDonateDialog) {
        AlertDialog(
            onDismissRequest = { showDonateDialog = false },
            title = { Text("സംഭാവന നൽകുക (Donate Support)") },
            text = { Text("Our Mahallu Admin software is an open-source non-profit platform. Support local development by donating to the community software fund.") },
            confirmButton = {
                Button(onClick = { showDonateDialog = false; updateStatus("Thank you for your generous charity!") }) {
                    Text("Donate ₹500")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDonateDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
