package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MahalluViewModel,
    families: List<Family>,
    members: List<Member>,
    transactions: List<FinancialTransaction>,
    onNavigateToTab: (Int) -> Unit
) {
    val context = LocalContext.current
    val logoEmoji by viewModel.logoEmoji.collectAsStateWithLifecycle()
    val logoUri by viewModel.logoUri.collectAsStateWithLifecycle()
    val isGuestMode by viewModel.isGuestMode.collectAsStateWithLifecycle()

    // Quick Stats Calculation
    val totalHouses = families.size
    val totalMembers = members.size
    val totalMale = members.count { it.gender.equals("Male", ignoreCase = true) }
    val totalFemale = members.count { it.gender.equals("Female", ignoreCase = true) }
    val totalPravasi = members.count { it.isPravasi }
    val totalOrphans = members.count { it.isOrphan }
    
    // Balance calculation
    val totalIncome = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val currentBalance = totalIncome - totalExpense

    // Micro banking stats
    val totalDeposits = transactions.filter { it.interestFreeStatus == "DEPOSIT" }.sumOf { it.amount }
    val totalLoansIssued = transactions.filter { it.interestFreeStatus == "LOAN_ISSUED" }.sumOf { it.amount }
    val totalLoansRepaid = transactions.filter { it.interestFreeStatus == "LOAN_REPAID" }.sumOf { it.amount }
    val currentFinancingFund = totalDeposits - totalLoansIssued + totalLoansRepaid

    // Announcement state
    var showAnnouncementDialog by remember { mutableStateOf(false) }
    var announcementTitle by remember { mutableStateOf("") }
    var announcementContent by remember { mutableStateOf("") }

    // Tutorial states
    var expandedTutorialTab by remember { mutableStateOf<Int?>(null) }

    // Modern colorful background gradient brushes
    val welcomeGradient = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Welcome Header Card (Vibrant Modern Design)
        item {
            Card(
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .background(welcomeGradient)
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = "അസ്സലാമു അലൈക്കും 🕌",
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "മഹല്ല് ഡിജിറ്റൽ വിംഗ്",
                                    fontSize = 24.sp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Mahallu Digital Hub - Secure Offline-First",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                                )
                            }
                            AppLogo(
                                logoEmoji = logoEmoji,
                                logoUri = logoUri,
                                size = 56.dp,
                                fallbackIcon = Icons.Default.AccountBalance,
                                tintColor = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "മഹല്ല് ശാക്തീകരണത്തിനും സുതാര്യമായ ഭരണക്രമത്തിനും വേണ്ടിയുള്ള സമ്പൂർണ്ണ ഡിജിറ്റൽ പരിഹാരം. നിങ്ങളുടെ ഡാറ്റ സുരക്ഷിതമായി എൻക്രിപ്റ്റ് ചെയ്തിരിക്കുന്നു.",
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // 2. Interactive Guest Mode Switch Card (Highly Visual & Explanatory)
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isGuestMode) Color(0xFFF9C74F).copy(alpha = 0.15f) 
                                     else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.5.dp, 
                        color = if (isGuestMode) Color(0xFFF9C74F) else MaterialTheme.colorScheme.outlineVariant, 
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isGuestMode) Color(0xFFF9C74F).copy(alpha = 0.25f) 
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isGuestMode) Icons.Default.SupervisorAccount else Icons.Default.VerifiedUser,
                                    contentDescription = "Guest Mode",
                                    tint = if (isGuestMode) Color(0xFFE5A910) else MaterialTheme.colorScheme.primary
                                )
                            }
                            Column {
                                Text(
                                    text = "ഗസ്റ്റ് മോഡ് (Guest Mode)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isGuestMode) Color(0xFFB58000) else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (isGuestMode) "റീഡ്-ഓൺലി പര്യവേക്ഷണം" else "റെഗുലർ അഡ്�                    Text(
                        text = if (isGuestMode) 
                            "ഗസ്റ്റ് മോഡ് നിലവിൽ സജീവമാണ്. പരീക്ഷണാടിസ്ഥാനത്തിൽ പരിശോധിക്കുന്നതിനായി ഡെമോ കുടുംബ വിവരങ്ങളും സാമ്പത്തിക കണക്കുകളും യാന്ത്രികമായി ലോഡ് ചെയ്തിട്ടുണ്ട്. ഡാറ്റ മാറ്റങ്ങൾ ഈ സെഷനിൽ താൽക്കാലികമായിരിക്കും."
                            else "അഡ്മിൻ മോഡ് സജീവമാണ്. നിങ്ങളുടെ മഹല്ലിലെ യഥാർത്ഥ വിവരങ്ങൾ ടൈപ്പ് ചെയ്യാനും സർട്ടിഫിക്കറ്റുകൾ തയ്യാറാക്കാനും സുരക്ഷിത ബാക്കപ്പുകൾ സൂക്ഷിക്കാനും സാധിക്കും.",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )��ൽ പരിശോധിക്കുന്നതിനായി ഡെമോ കുടുംബ വിവരങ്ങളും സാമ്പത്തിക കണക്കുകളും യാന്ത്രികമായി ലോഡ് ചെയ്തിട്ടുണ്ട്. ഡാറ്റ മാറ്റങ്ങൾ ഈ സെഷനിൽ താൽക്കാലികമായിരിക്കും."
                            : "അഡ്മിൻ മോഡ് സജീവമാണ്. നിങ്ങളുടെ മഹല്ലിലെ യഥാർത്ഥ വിവരങ്ങൾ ടൈപ്പ് ചെയ്യാനും സർട്ടിഫിക്കറ്റുകൾ തയ്യാറാക്കാനും സുരക്ഷിത ബാക്കപ്പുകൾ സൂക്ഷിക്കാനും സാധിക്കും.",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 3. Quick Stats Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "മഹല്ല് വിവരങ്ങൾ ഒറ്റനോട്ടത്തിൽ (Stats)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Text(
                    text = "താഴെ പറയുന്ന ലിങ്കുകളിൽ തൊട്ടുകൊണ്ട് നേരിട്ട് അതാത് വിവരങ്ങളിലേക്ക് പോകാം.",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        // Stats Grid Rows (Colorful UI Accent Styles)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "ആകെ വീടുകൾ",
                    subtitle = "Total Houses",
                    value = "$totalHouses",
                    icon = Icons.Default.Home,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToTab(1) }
                )
                StatCard(
                    title = "ആകെ അംഗങ്ങൾ",
                    subtitle = "Total Members",
                    value = "$totalMembers",
                    icon = Icons.Default.People,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToTab(1) }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "ലിംഗാനുപാതം",
                    subtitle = "Male / Female",
                    value = "$totalMale / $totalFemale",
                    icon = Icons.Default.Wc,
                    color = Color(0xFF17C3B2),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToTab(1) }
                )
                StatCard(
                    title = "പ്രവാസികൾ (NRI)",
                    subtitle = "NRI Directory",
                    value = "$totalPravasi",
                    icon = Icons.Default.FlightTakeoff,
                    color = Color(0xFFD4A373),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToTab(4) }
                )
            }
        }

        // Financial & Micro Banking Summary Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val formattedBalance = NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(currentBalance)
                val formattedFund = NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(currentFinancingFund)

                StatCard(
                    title = "പ്രധാന ഫണ്ട്",
                    subtitle = "Cash Ledger Balance",
                    value = formattedBalance,
                    icon = Icons.Default.Payments,
                    color = Color(0xFF2D6A4F),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToTab(3) }
                )
                StatCard(
                    title = "പലിശരഹിത നിധി",
                    subtitle = "Welfare Fund",
                    value = formattedFund,
                    icon = Icons.Default.VolunteerActivism,
                    color = Color(0xFF1D3557),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToTab(3) }
                )
            }
        }

        // Urgent Welfare Alert (Yateem support)
        if (totalOrphans > 0) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToTab(4) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Yateem",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "യതീം മക്കളുടെ സഹായ ഡയറക്ടറി ($totalOrphans പേർ)",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "നിർധനരായ യതീം മക്കളുടെ വിവരങ്ങൾ അഡ്മിൻ പാനലിൽ ലഭ്യമാണ്. വിശദാശങ്ങൾ കാണാൻ ഇവിടെ തൊടുക.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f)
                              )
                        }
                    }
                }
            }
        }

        // 4. PERSISTENT ACCORDION TUTORIALS SECTION (Simplified language & examples)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ImportContacts,
                            contentDescription = "Tutorial",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = "ആപ്പ് ഉപയോഗ സഹായി & ട്യൂട്ടോറിയൽ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Simplified guides with real-world examples",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // List of Tutorial Accordions
                    TutorialAccordionItem(
                        index = 0,
                        title = "🏠 ഹോം ഡാഷ്‌ബോർഡ് (Dashboard Guide)",
                        expandedIndex = expandedTutorialTab,
                        onToggle = { expandedTutorialTab = if (expandedTutorialTab == 0) null else 0 },
                        description = "മഹല്ലിലെ പ്രധാന സ്ഥിതിവിവരക്കണക്കുകൾ ഒറ്റനോട്ടത്തിൽ നിരീക്ഷിക്കാൻ സഹായിക്കുന്നു. കൂടാതെ മഹല്ല് പൊതു അറിയിപ്പുകൾ എസ്.എം.എസ് ആയി ഷെയർ ചെയ്യാനും ഇവിടെ സാധിക്കും.",
                        example = "ഉദാഹരണം: താഴെയുള്ള 'അറിയിപ്പ് അയക്കുക' ക്ലിക്ക് ചെയ്ത് നോക്കുക. മൊബൈൽ ഫോണിലെ എസ്.എം.എസ് വഴിയോ വാട്സാപ്പ് വഴിയോ ജനങ്ങളിലേക്ക് എത്തിക്കാനുള്ള വിവരങ്ങൾ സ്വയമേവ് ടൈപ്പ് ചെയ്യപ്പെടും."
                    )

                    TutorialAccordionItem(
                        index = 1,
                        title = "👥 കുടുംബ സർവ്വേ (Family Survey Guide)",
                        expandedIndex = expandedTutorialTab,
                        onToggle = { expandedTutorialTab = if (expandedTutorialTab == 1) null else 1 },
                        description = "മഹല്ല് ജമാഅത്തിന് കീഴിലുള്ള വീടുകളെയും അംഗങ്ങളെയും വിവരശേഖരണം നടത്തി സൂക്ഷിക്കാനുള്ള പ്രധാന സ്ക്രീൻ. ആളുകളുടെ ആവശ്യങ്ങൾ തിരിച്ചറിയാൻ കുടുംബങ്ങളെ A, B, C, D വിഭാഗങ്ങളായി തിരിക്കാം.\n\n• A: ഉയർന്ന സാമ്പത്തിക ഭദ്രതയുള്ളവർ (പ്രവാസികൾ, വ്യവസായികൾ).\n• B: സ്വയംപര്യാപ്തതയുള്ള സാധാരണ മധ്യവർഗം.\n• C: ധനസഹായം ആവശ്യമുള്ള അർഹരായ ആളുകൾ.\n• D: കടുത്ത സാമ്പത്തിക/ആരോഗ്യ പ്രയാസമനുഭവിക്കുന്ന അതിനിർധനർ.",
                        example = "ഉദാഹരണം: താഴത്തെ 'സർവ്വേ' ടാബിൽ പോയി 'പുതിയ കുടുംബം' ചേർക്കുക. വീട്ടുപേര്: 'അൽ-നൂർ ഹൗസ്', വാർഡ്: 'Ward 4', വിഭാഗം: 'C (അർഹർ)' എന്ന് രേഖപ്പെടുത്തുക. ആവശ്യക്കാർക്ക് സഹായങ്ങൾ ലഭ്യമാക്കാൻ ഇത് കമ്മിറ്റിയെ സഹായിക്കും."
                    )

                    TutorialAccordionItem(
                        index = 2,
                        title = "📝 ഡിജിറ്റൽ രജിസ്റ്ററുകൾ (Registers Guide)",
                        expandedIndex = expandedTutorialTab,
                        onToggle = { expandedTutorialTab = if (expandedTutorialTab == 2) null else 2 },
                        description = "മഹല്ലിലെ ജനനം, മരണം, വിവാഹങ്ങൾ (നിക്കാഹ്) എന്നിവയുടെ കൃത്യമായ ചരിത്രരേഖകൾ പരമ്പരാഗത ബുക്കുകളിൽ നിന്നും മാറി ഡിജിറ്റലായി രേഖപ്പെടുത്താം. ഈ വിവരങ്ങൾ സർട്ടിഫിക്കറ്റ് അച്ചടിക്കുന്നതിലേക്ക് നേരിട്ട് ലിങ്ക് ചെയ്യപ്പെടുന്നു.",
                        example = "ഉദാഹരണം: 'രജിസ്റ്റർ' ടാബിൽ പോയി ജനന രജിസ്റ്റർ ക്ലിക്ക് ചെയ്യുക. കുട്ടിയുടെ പേര്, മാതാപിതാക്കൾ, ജനിച്ച തീയതി എന്നിവ നൽകി സൂക്ഷിക്കാം."
                    )

                    TutorialAccordionItem(
                        index = 3,
                        title = "💰 സാമ്പത്തിക ലെഡ്ജർ (Finance Guide)",
                        expandedIndex = expandedTutorialTab,
                        onToggle = { expandedTutorialTab = if (expandedTutorialTab == 3) null else 3 },
                        description = "വരിസംഖ്യകൾ, പള്ളികളിലെ വെള്ളി പിരിവ്, ദുരിതാശ്വാസ നിധി എന്നിവയുടെ വരവ്-ചെലവ് കണക്കുകൾ പച്ചയും ചുവപ്പുമായി രേഖപ്പെടുത്താം. കൂടാതെ, പലിശയുടെ കെണിയിൽ പെടാതെ നിർധനരെ സഹായിക്കുന്നതിനായുള്ള 'പലിശരഹിത നിധി (Interest-Free Welfare Loan)' ഇവിടെ കൈകാര്യം ചെയ്യാം.",
                        example = "ഉദാഹരണം: 'ധനകാര്യം' ടാബിൽ പോയി 'പുതിയ ഇടപാട്' ചേർക്കുക. വരിസംഖ്യ വരുമാനം രേഖപ്പെടുത്തുമ്പോൾ ടൈപ്പ്: INCOME, തുക: 500 എന്ന് കൊടുക്കുക. പലിശരഹിത വായ്പ കൊടുക്കുമ്പോൾ ടൈപ്പ്: EXPENSE, സബ് ടാറ്റസ്: LOAN_ISSUED എന്ന് നൽകുക."
                    )

                    TutorialAccordionItem(
                        index = 4,
                        title = "🛡️ സുരക്ഷ & അഡ്മിൻ പാനൽ (Security & Admin Guide)",
                        expandedIndex = expandedTutorialTab,
                        onToggle = { expandedTutorialTab = if (expandedTutorialTab == 4) null else 4 },
                        description = "അഡ്മിൻ ടാബിൽ വച്ച് Mahallu യോഗങ്ങളുടെ മിനിറ്റ്സുകൾ എഴുതാനും വിവാഹ/മരണ സർട്ടിഫിക്കറ്റുകൾ കസ്റ്റം ഡിസൈനിൽ അച്ചടിച്ച് നൽകാനും സാധിക്കും. എല്ലാ ഡാറ്റയും മൊബൈലിൽ എൻക്രിപ്റ്റ് ചെയ്താണ് സൂക്ഷിക്കുന്നത്.",
                        example = "ഉദാഹരണം: 'അഡ്മിൻ' ടാബിൽ പോയി 'സർട്ടിഫിക്കറ്റ്' സെക്ഷനിൽ വധൂവരന്മാരുടെ പേര് നൽകി വിവാഹ സർട്ടിഫിക്കറ്റ് മിനിറ്റുകൾക്കുള്ളിൽ PDF ഡിസൈനായി അച്ചടിക്കാം. പ്രൊഫൈൽ ടാബിൽ പോയി Google Drive സുരക്ഷിത ബാക്കപ്പും ആക്ടിവേറ്റ് ചെയ്യാം."
                    )
                }
            }
        }

        // 5. Broadcast/SMS Announcement System Card
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sms,
                            contentDescription = "SMS",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = "മഹല്ല് അറിയിപ്പുകൾ / എസ്.എം.എസ് ഫീച്ചർ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Click below to draft and share custom text announcements",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "മഹല്ല് കമ്മിറ്റി യോഗങ്ങൾ, വരിസംഖ്യ കുടിശ്ശിക ഓർമ്മപ്പെടുത്തലുകൾ, അടിയന്തിര അറിയിപ്പുകൾ എന്നിവ മഹല്ലിലെ അംഗങ്ങൾക്ക് ഒറ്റ ക്ലിക്കിൽ വാട്സാപ്പ് / എസ്.എം.എസ് വഴി ഷെയർ ചെയ്യാനും അറിയിക്കാനും സഹായിക്കുന്നു.",
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showAnnouncementDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send Broadcast")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("അറിയിപ്പ് തയ്യാറാക്കുക (Send Announcement)")
                    }
                }
            }
        }
    }

    // Announcement Dialog with simplified inputs
    if (showAnnouncementDialog) {
        AlertDialog(
            onDismissRequest = { showAnnouncementDialog = false },
            title = { Text("മഹല്ല് പൊതു അറിയിപ്പ് (Draft Announcement)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "കമ്മിറ്റിയിൽ നിന്നുള്ള നിർദ്ദേശങ്ങൾ ടൈപ്പ് ചെയ്യുക. ഉദാഹരണം: 'മഹല്ല് കമ്മിറ്റി ജനറൽ ബോഡി യോഗം ജൂലൈ 10ന് വൈകുന്നേരം പള്ളിയിൽ നടക്കുന്നു.'",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    OutlinedTextField(
                        value = announcementTitle,
                        onValueChange = { announcementTitle = it },
                        label = { Text("വിഷയം (e.g. ജനറൽ ബോഡി യോഗം)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = announcementContent,
                        onValueChange = { announcementContent = it },
                        label = { Text("അറിയിപ്പിന്റെ വിവരങ്ങൾ (e.g. എല്ലാ അംഗങ്ങളും പങ്കെടുക്കുക)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val shareIntent = android.content.Intent().apply {
                            action = android.content.Intent.ACTION_SEND
                            type = "text/plain"
                            putExtra(
                                android.content.Intent.EXTRA_TEXT,
                                "📢 *മഹല്ല് പൊതു അറിയിപ്പ്* 📢\n\n*${announcementTitle}*\n${announcementContent}\n\n_മഹല്ല് കമ്മിറ്റി ഓഫീസിൽ നിന്നും ലഭിച്ചത്_"
                            )
                        }
                        context.startActivity(android.content.Intent.createChooser(shareIntent, "അറിയിപ്പ് ഷെയർ ചെയ്യുക"))
                        showAnnouncementDialog = false
                        announcementTitle = ""
                        announcementContent = ""
                    }
                ) {
                    Text("അറിയിപ്പ് ഷെയർ ചെയ്യുക")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAnnouncementDialog = false }) {
                    Text("റദ്ദാക്കുക (Cancel)")
                }
            }
        )
    }
}

@Composable
fun TutorialAccordionItem(
    index: Int,
    title: String,
    expandedIndex: Int?,
    onToggle: () -> Unit,
    description: String,
    example: String
) {
    val isExpanded = expandedIndex == index

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(
                width = 0.5.dp,
                color = if (isExpanded) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.5f),
                shape = RoundedCornerShape(8.dp)
            )
            .clip(RoundedCornerShape(8.dp))
            .clickable { onToggle() }
            .background(
                if (isExpanded) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                else MaterialTheme.colorScheme.surface
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = "Expand",
                tint = if (isExpanded) MaterialTheme.colorScheme.primary else Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                
                Text(
                    text = description,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = example,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    subtitle: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = color.copy(alpha = 0.3f),
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = color,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = value,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

