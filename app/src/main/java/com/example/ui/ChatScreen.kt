package com.example.ui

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
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MahalluViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(viewModel: MahalluViewModel, modifier: Modifier = Modifier) {
    var selectedChatSubTab by remember { mutableStateOf(0) } // 0: Live Chat, 1: Groups & Nodes, 2: Group Engine, 3: Broadcast Channels
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Chat Header
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "വികേന്ദ്രീകൃത ചാറ്റ് എഞ്ചിൻ (Decentralized Chat Engine)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "Ultra-secure metadata-shredded Simplex routing model without persistent IDs",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                )
            }
        }

        // Sub Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedChatSubTab,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(selected = selectedChatSubTab == 0, onClick = { selectedChatSubTab = 0 }) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.Chat, contentDescription = "Live Chat", modifier = Modifier.size(16.dp))
                    Text("ലൈവ് ചാറ്റ് (Live Simulator)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Tab(selected = selectedChatSubTab == 1, onClick = { selectedChatSubTab = 1 }) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.Hub, contentDescription = "Groups", modifier = Modifier.size(16.dp))
                    Text("ഗ്രൂപ്പുകൾ (Spaces & Nodes)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Tab(selected = selectedChatSubTab == 2, onClick = { selectedChatSubTab = 2 }) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.SettingsSuggest, contentDescription = "Engine", modifier = Modifier.size(16.dp))
                    Text("ഗ്രൂപ്പ് എഞ്ചിൻ (Auto Discovery)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Tab(selected = selectedChatSubTab == 3, onClick = { selectedChatSubTab = 3 }) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.VolumeUp, contentDescription = "Channels", modifier = Modifier.size(16.dp))
                    Text("ബ്രോഡ്കാസ്റ്റ് (Channels)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedChatSubTab) {
                0 -> LiveChatSimulatorTab(viewModel)
                1 -> GroupsAndNodesTab()
                2 -> GroupDiscoveryEngineTab()
                3 -> BroadcastChannelsTab()
            }
        }
    }
}

// -------------------------------------------------------------------------
// Sub Tab 0: Live Chat & Metadata-Shredding Simulator
// -------------------------------------------------------------------------
@Composable
fun LiveChatSimulatorTab(viewModel: MahalluViewModel) {
    val coroutineScope = rememberCoroutineScope()
    var messageText by remember { mutableStateOf("") }
    var chatRouting by remember { mutableStateOf("simplex") } // simplex, onion, relay
    var messages = remember {
        mutableStateListOf(
            ChatMessage("System", "നിങ്ങളുടെ മെസ്സേജുകൾ എൻക്രിപ്റ്റ് ചെയ്തു സുരക്ഷിതമായി കൈമാറാൻ സജ്ജമാണ്.", true, "0.0.0.0", "EPHEMERAL-DH-KEY-INIT"),
            ChatMessage("മഹല്ല് അസിസ്റ്റന്റ്", "അസ്സലാമു അലൈകും, വികേന്ദ്രീകൃത നെറ്റ്‌വർക്കിലേക്ക് സ്വാഗതം. എങ്ങിനെ സഹായിക്കണം?", false, "SHREDDED", "EPHEMERAL-KEY-A89E")
        )
    }
    var metadataLogs = remember {
        mutableStateListOf(
            "⚡ Simplex Routing initialized with zero persistent IDs.",
            "🔒 Local DB Sync State: SQLite/SQLCipher database fully synced and encrypted."
        )
    }
    var isReplying by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Routing Protocol Selector
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ഹൈബ്രിഡ് റൂട്ടിംഗ് പ്രോട്ടോക്കോൾ (Select Routing Engine):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val routingEngines = listOf(
                        Triple("simplex", "Simplex P2P (Onion)", Icons.Default.AltRoute),
                        Triple("relay", "Secure Relay", Icons.Default.Security)
                    )
                    routingEngines.forEach { (engine, title, icon) ->
                        val isSelected = chatRouting == engine
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                .border(1.dp, if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                                .clickable {
                                    chatRouting = engine
                                    metadataLogs.add("🔄 Protocol switched to: ${title.uppercase()}. EPHEMERAL DH Keys regenerated.")
                                }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(icon, contentDescription = title, modifier = Modifier.size(12.dp), tint = if (isSelected) Color.White else MaterialTheme.colorScheme.primary)
                                Text(title, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }

        // Comparison and Pros/Cons Row
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (chatRouting == "simplex") {
                    Text("💡 Simplex P2P (Onion Routing)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    Text("• Explanation: Message routing is done peer-to-peer over several layers of encryptions. Strips off all routing logs.", fontSize = 10.sp)
                    Text("• PROS: Maximum privacy, no central servers. Zero metadata trails.", fontSize = 10.sp, color = Color(0xFF007A3E), fontWeight = FontWeight.SemiBold)
                    Text("• CONS: Higher battery consumption for real-time mesh connection.", fontSize = 10.sp, color = Color.Red.copy(alpha = 0.8f))
                } else {
                    Text("💡 Secure Relay Protocol", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    Text("• Explanation: Delivers message to destination via isolated transient server relays. Keeps no records.", fontSize = 10.sp)
                    Text("• PROS: Highly efficient battery usage, fast delivery guaranteed.", fontSize = 10.sp, color = Color(0xFF007A3E), fontWeight = FontWeight.SemiBold)
                    Text("• CONS: Relay servers act as temporary message buffers during offline delivery.", fontSize = 10.sp, color = Color.Red.copy(alpha = 0.8f))
                }
            }
        }

        // Live Messages Container
        Row(modifier = Modifier.weight(1f)) {
            // Main Chat Area (70% width)
            Column(modifier = Modifier.weight(0.65f)) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages) { msg ->
                        Column(
                            horizontalAlignment = if (msg.isMine) Alignment.End else Alignment.Start,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (msg.isMine) 12.dp else 0.dp,
                                            bottomEnd = if (msg.isMine) 0.dp else 12.dp
                                        )
                                    )
                                    .background(
                                        if (msg.isMine) MaterialTheme.colorScheme.primaryContainer 
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Text(text = msg.sender, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = msg.text, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Key: ${msg.key.take(12)}... | IP: ${msg.ip}",
                                fontSize = 8.sp,
                                color = Color.Gray,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                if (isReplying) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                // Input Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = { Text("മെസ്സേജ് ടൈപ്പ് ചെയ്യുക...", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp)
                    )
                    IconButton(
                        onClick = {
                            if (messageText.isNotEmpty()) {
                                val userMsgText = messageText
                                val userKey = "KEY-" + UUID.randomUUID().toString().substring(0, 6).uppercase()
                                messages.add(ChatMessage("You", userMsgText, true, "192.168.1.100", userKey))
                                messageText = ""
                                
                                // Logs metadata shredding live!
                                metadataLogs.add("📤 Packet Generated: size=${userMsgText.length * 2}b")
                                metadataLogs.add("🔒 AES-GCM encrypted message body.")
                                metadataLogs.add("✂️ METADATA SHREDDED: Stripped IP 192.168.1.100 and timestamps!")
                                metadataLogs.add("🔑 Dynamic Key pair generated: $userKey -> Destination Node ID")

                                coroutineScope.launch {
                                    isReplying = true
                                    delay(1000)
                                    isReplying = false
                                    
                                    val botReply = when {
                                        userMsgText.contains("ഹലോ", ignoreCase = true) || userMsgText.contains("hello", ignoreCase = true) -> "ഹലോ! എങ്ങനെ സഹായിക്കണം? വികേന്ദ്രീകൃത റൂട്ടിങ് സുരക്ഷിതമാണ്."
                                        userMsgText.contains("മഹല്ല്", ignoreCase = true) -> "അൽ-നൂർ മഹല്ല് എഞ്ചിൻ വിവരങ്ങൾ ഓഫ്‌ലൈൻ ഡാറ്റാബേസിൽ നിന്നും എടുത്തിരിക്കുന്നു."
                                        else -> "തീർച്ചയായും! സുരക്ഷിതമായ ലിങ്ക് വഴി എൻക്രിപ്റ്റഡ് ഡാറ്റ സന്ദേശം അയച്ചിട്ടുണ്ട്."
                                    }
                                    val replyKey = "KEY-REPLY-" + UUID.randomUUID().toString().substring(0, 6).uppercase()
                                    messages.add(ChatMessage("മഹല്ല് അസിസ്റ്റന്റ്", botReply, false, "SHREDDED", replyKey))
                                    metadataLogs.add("📥 Received Packet: decrypted successfully")
                                    metadataLogs.add("🧹 Stripped incoming metadata logs instantly")
                                }
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
            }

            // Packet Metadata Shredder Log Terminal (35% width)
            Column(
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight()
                    .background(Color.Black)
                    .border(1.dp, Color.DarkGray)
                    .padding(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.Terminal, contentDescription = "Terminal", tint = Color.Green, modifier = Modifier.size(12.dp))
                    Text("SHREDDER LOGS", color = Color.Green, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
                Text("Zero metadata traces", color = Color.Gray, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    metadataLogs.forEach { log ->
                        Text(
                            text = log,
                            color = if (log.contains("SHREDDED")) Color.Yellow else Color.Green.copy(alpha = 0.8f),
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 10.sp
                        )
                    }
                }
                Button(
                    onClick = { metadataLogs.clear(); metadataLogs.add("🧹 Shredder Terminal Cleared.") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Clear Logs", fontSize = 8.sp, color = Color.White)
                }
            }
        }
    }
}

data class ChatMessage(
    val sender: String,
    val text: String,
    val isMine: Boolean,
    val ip: String,
    val key: String
)

// -------------------------------------------------------------------------
// Sub Tab 1: Group Types & Decentralized Spaces Directory
// -------------------------------------------------------------------------
@Composable
fun GroupsAndNodesTab() {
    var selectedCategory by remember { mutableStateOf("nuclear") } // nuclear, org, geo, affinity

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "ഗ്രൂപ്പുകൾ & സുരക്ഷിത തട്ടുകൾ (Group Types & Hierarchy)",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Select group tier to manage nuclear families, organization wings or local nodes:",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }

        // Horizontal Selector Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val categories = listOf(
                    Pair("nuclear", "Family"),
                    Pair("org", "Org Wing"),
                    Pair("geo", "Geo Node"),
                    Pair("affinity", "Affinity")
                )
                categories.forEach { (cat, title) ->
                    val isSelected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(8.dp))
                            .clickable { selectedCategory = cat }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // Explanations, Pros & Cons, and Mock Data for the selected category
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (selectedCategory) {
                        "nuclear" -> {
                            Text("👪 Nuclear / Atomic Family Spaces", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                            Text("Highly isolated, ultra-private local spaces limited to immediate household members. Shared policies restrict data copying or external forwarding.", fontSize = 11.sp, color = Color.DarkGray)
                            
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("🟢 PROS", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color(0xFF007A3E))
                                    Text("• Complete isolation\n• No leak vectors\n• Offline first storage", fontSize = 10.sp, color = Color.Gray)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("🔴 CONS", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.Red)
                                    Text("• Difficult recovery if key lost\n• Cannot invite outsiders", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                            
                            HorizontalDivider()
                            Text("Active Family Spaces:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            MockGroupItem("Baitul Noor Family Space", "4 members • Encrypted with AES-GCM")
                            MockGroupItem("Kizhakkayil Household", "5 members • Encrypted with AES-GCM")
                        }
                        "org" -> {
                            Text("🏢 Organizational Wings", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                            Text("Workplace, company, and mosque committee wings with structured role hierarchies (President, Secretary, Auditor, Member). Each role has specific view clearances.", fontSize = 11.sp, color = Color.DarkGray)

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("🟢 PROS", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color(0xFF007A3E))
                                    Text("• Structured role permissions\n• Formal records auditing", fontSize = 10.sp, color = Color.Gray)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("🔴 CONS", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.Red)
                                    Text("• Complex setup\n• Relies on central cert verification", fontSize = 10.sp, color = Color.Gray)
                                }
                            }

                            HorizontalDivider()
                            Text("Active Organizational Spaces:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            MockGroupItem("Mahallu General Executive Committee", "15 officials • High clearance")
                            MockGroupItem("Youth Welfare Subcommittee", "8 officials • Standard clearance")
                        }
                        "geo" -> {
                            Text("🗺️ Geo-Hierarchical Nodes", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                            Text("Auto-categorized community spaces covering Local, District, State, Country, Continental, and World zones. Connects you with nearby Mahallu structures automatically.", fontSize = 11.sp, color = Color.DarkGray)

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("🟢 PROS", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color(0xFF007A3E))
                                    Text("• Instant regional disaster alerts\n• Zero manual join needed", fontSize = 10.sp, color = Color.Gray)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("🔴 CONS", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.Red)
                                    Text("• High chat volume\n• Requires coarse geohash info", fontSize = 10.sp, color = Color.Gray)
                                }
                            }

                            HorizontalDivider()
                            Text("Active Regional Nodes:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            MockGroupItem("Al-Noor Mahallu Node (Local)", "1250 active members")
                            MockGroupItem("Malappuram West Zone (District)", "25 Mahallu branches connected")
                        }
                        "affinity" -> {
                            Text("🤝 Identity & Affinity Hubs", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                            Text("Dedicated network vectors for shared Religion, Caste, Community, or specific interest sectors. Focuses on social services, education funding, and charitable donations.", fontSize = 11.sp, color = Color.DarkGray)

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("🟢 PROS", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color(0xFF007A3E))
                                    Text("• Targeted charity campaigns\n• High bonding & support", fontSize = 10.sp, color = Color.Gray)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("🔴 CONS", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.Red)
                                    Text("• Risks silo bubble thinking\n• Requires careful moderator logs", fontSize = 10.sp, color = Color.Gray)
                                }
                            }

                            HorizontalDivider()
                            Text("Active Affinity Hubs:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            MockGroupItem("Zakath & Pension Relief Fund Hub", "420 patrons • Verified SSL keys")
                            MockGroupItem("Vocal Mahallu Discussion Circle", "150 active participants")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MockGroupItem(name: String, details: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Group, contentDescription = "Group Icon", tint = Color.White, modifier = Modifier.size(16.dp))
        }
        Column {
            Text(name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(details, fontSize = 10.sp, color = Color.Gray)
        }
    }
}

// -------------------------------------------------------------------------
// Sub Tab 2: Automated Group Engine & Discovery
// -------------------------------------------------------------------------
@Composable
fun GroupDiscoveryEngineTab() {
    var isMeshDiscoveryEnabled by remember { mutableStateOf(false) }
    var isInterestGraphMappingEnabled by remember { mutableStateOf(false) }
    var isContextualSuggestionsEnabled by remember { mutableStateOf(true) }
    var privacyThreshold by remember { mutableStateOf("strict") } // strict, moderate, open

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "ഓട്ടോമേറ്റഡ് ഗ്രൂപ്പ് എഞ്ചിൻ (Group Engine & Discovery)",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Customize automatic mesh networking, geo-hash suggestions, and interest graph mapping settings:",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }

        // Toggles
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Mesh discovery
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("1. പ്രോക്സിമിറ്റി ഡിസ്കവറി (Proximity & Regional Discovery)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Uses local network mesh (WiFi/Bluetooth P2P) or privacy-preserving coarse geo-hashes to discover adjacent Mahallu offices.", fontSize = 10.sp, color = Color.Gray)
                        }
                        Switch(checked = isMeshDiscoveryEnabled, onCheckedChange = { isMeshDiscoveryEnabled = it })
                    }

                    HorizontalDivider()

                    // Interest graph
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("2. ഇന്ററസ്റ്റ് ഗ്രാഫ് മാപ്പിങ് (Interest-Graph Mapping)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Clientside analysis of your local Mahallu activities to auto-suggest relevant fundraising, charity campaigns, or affinity groups.", fontSize = 10.sp, color = Color.Gray)
                        }
                        Switch(checked = isInterestGraphMappingEnabled, onCheckedChange = { isInterestGraphMappingEnabled = it })
                    }

                    HorizontalDivider()

                    // Contextual suggestion
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("3. ക്രമബന്ധിത ഗ്രൂപ്പ് നിർദ്ദേശം (Contextual Hierarchy Suggestions)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Prompts you to connect with Parent, Child, or Sister Mahallu circles automatically based on verified branch nodes.", fontSize = 10.sp, color = Color.Gray)
                        }
                        Switch(checked = isContextualSuggestionsEnabled, onCheckedChange = { isContextualSuggestionsEnabled = it })
                    }
                }
            }
        }

        // Privacy threshold select
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("4. വ്യക്തിവിവര സുരക്ഷാ തലം (Privacy Thresholds)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    Text("Controls your visibility in other local node suggestion search indexes:", fontSize = 11.sp, color = Color.Gray)

                    val thresholds = listOf(
                        Triple("strict", "കടുത്ത സുരക്ഷ (Strict Private)", "Completely hides your profile from all discovery algorithms, suggestions, and mesh packets."),
                        Triple("moderate", "സാധാരണ സുരക്ഷ (Moderate)", "Allows suggestion matching strictly with verified parent or sister branches only."),
                        Triple("open", "തുറന്ന രീതി (Open Discovery)", "Allows local mesh and geohash discovery for fast connection with any near Mahallus.")
                    )

                    thresholds.forEach { (thr, name, desc) ->
                        val isSelected = privacyThreshold == thr
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                .clickable { privacyThreshold = thr }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RadioButton(selected = isSelected, onClick = { privacyThreshold = thr })
                            Column {
                                Text(name, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                                Text(desc, fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// Sub Tab 3: Broadcast Channels Console
// -------------------------------------------------------------------------
@Composable
fun BroadcastChannelsTab() {
    var isLinkedToFeedbackGroup by remember { mutableStateOf(true) }
    var discoverySwitch by remember { mutableStateOf("private") } // public, private

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "ബ്രോഡ്കാസ്റ്റ് ചാനലുകൾ (Broadcast Channels)",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Send secure cryptographic circulars, announcements, and news feeds to the entire mahallu community:",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }

        // Live stats on channels
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CellTower, contentDescription = "Tower", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
                    Column {
                        Text("വികേന്ദ്രീകൃത ചാനൽ പവർ (Feed Distribution)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Announcements are pushed peer-to-peer using local mesh loops. Saves 90% cloud server bandwidth.", fontSize = 11.sp, color = Color.DarkGray)
                    }
                }
            }
        }

        // Controls
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ചാനൽ കോൺഫിഗറേഷൻ (Channel Configuration)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)

                    // 1. Group-Channel Linkage
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("1. ചർച്ചാ ഗ്രൂപ്പ് ബന്ധിപ്പിക്കുക (Group-Channel Linkage)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Connects broadcast channel directly with a restricted feedback group so members can discuss announcements.", fontSize = 10.sp, color = Color.Gray)
                        }
                        Switch(checked = isLinkedToFeedbackGroup, onCheckedChange = { isLinkedToFeedbackGroup = it })
                    }

                    HorizontalDivider()

                    // 2. Verified Claims
                    Text("2. ഒപ്പ് സാക്ഷ്യപ്പെടുത്തൽ (Verified Authorization Claims)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Each announcement is cryptographically signed using the Mahallu Secretary's local RSA private key. Protects against identity spoofing.", fontSize = 10.sp, color = Color.Gray)
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .border(0.5.dp, Color.LightGray, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "SHA256 SIGNATURE KEY: c4ca4238a0b923820dcc509a6f75849b...",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.sp,
                            color = Color.DarkGray
                        )
                    }

                    HorizontalDivider()

                    // 3. Public/Private discovery
                    Text("3. ചാനൽ പരസ്യമാക്കുക (Public/Private Discovery Switch)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { discoverySwitch = "public" },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (discoverySwitch == "public") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Text("Public Indexing", fontSize = 10.sp, color = if (discoverySwitch == "public") Color.White else MaterialTheme.colorScheme.onSurface)
                        }
                        Button(
                            onClick = { discoverySwitch = "private" },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (discoverySwitch == "private") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Text("Invite Only (Hidden)", fontSize = 10.sp, color = if (discoverySwitch == "private") Color.White else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}
