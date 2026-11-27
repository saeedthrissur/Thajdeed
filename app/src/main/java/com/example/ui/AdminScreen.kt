package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    viewModel: MahalluViewModel,
    meetings: List<MeetingRecord>,
    members: List<Member>,
    families: List<Family>
) {
    var selectedAdminTab by remember { mutableStateOf(0) } // 0: Meetings, 1: Categorised Reports, 2: Certificates, 3: Encrypted Sync

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Tab Row
        TabRow(
            selectedTabIndex = selectedAdminTab,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(selected = selectedAdminTab == 0, onClick = { selectedAdminTab = 0 }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp)) {
                    Text("യോഗങ്ങൾ", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("Meetings", fontSize = 9.sp)
                }
            }
            Tab(selected = selectedAdminTab == 1, onClick = { selectedAdminTab = 1 }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp)) {
                    Text("ലിസ്റ്റുകൾ", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("Welfare", fontSize = 9.sp)
                }
            }
            Tab(selected = selectedAdminTab == 2, onClick = { selectedAdminTab = 2 }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp)) {
                    Text("സർട്ടിഫിക്കറ്റ്", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("Certificates", fontSize = 9.sp)
                }
            }
            Tab(selected = selectedAdminTab == 3, onClick = { selectedAdminTab = 3 }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp)) {
                    Text("ബാക്കപ്പ് & സിങ്ക്", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("Backup", fontSize = 9.sp)
                }
            }
        }

        when (selectedAdminTab) {
            0 -> MeetingsTab(viewModel, meetings)
            1 -> CategorisedReportsTab(members, families)
            2 -> CertificateGeneratorTab(viewModel, members, families)
            3 -> EncryptedSyncTab(viewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeetingsTab(viewModel: MahalluViewModel, meetings: List<MeetingRecord>) {
    var showAddMeetingDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("മഹല്ല് കമ്മിറ്റി യോഗങ്ങൾ", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Committee, General Body & Agendas", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }

        Button(onClick = { showAddMeetingDialog = true }, shape = RoundedCornerShape(8.dp)) {
            Icon(Icons.Default.Add, contentDescription = "Add Meeting")
            Spacer(modifier = Modifier.width(4.dp))
            Text("മീറ്റിംഗ് ചേർക്കുക")
        }
    }

    if (meetings.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("മീറ്റിംഗ് വിവരങ്ങളൊന്നും രേഖപ്പെടുത്തിയിട്ടില്ല", color = Color.Gray)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(meetings) { meeting ->
                var expanded by remember { mutableStateOf(false) }
                val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(meeting.date))

                Card(
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(meeting.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${meeting.category} | $dateStr", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                            }
                            Row {
                                IconButton(onClick = { expanded = !expanded }) {
                                    Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = "Expand")
                                }
                                IconButton(onClick = { viewModel.deleteMeetingRecord(meeting) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        Text("ഹാജർ നില: ${meeting.attendanceCount} പേർ", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)

                        AnimatedVisibility(visible = expanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("അജണ്ട (Agenda):", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(meeting.agenda, fontSize = 12.sp)
                                HorizontalDivider()
                                Text("റിപ്പോർട്ട് വിവരണം (Minutes):", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(meeting.reportSummary, fontSize = 12.sp)
                                if (meeting.decisions.isNotEmpty()) {
                                    HorizontalDivider()
                                    Text("പ്രധാന തീരുമാനങ്ങൾ (Decisions):", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                    Text(meeting.decisions, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Meeting Dialog
    if (showAddMeetingDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Committee (കമ്മിറ്റി)") }
        var agenda by remember { mutableStateOf("") }
        var attendanceCountStr by remember { mutableStateOf("") }
        var reportSummary by remember { mutableStateOf("") }
        var decisions by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddMeetingDialog = false },
            title = { Text("മീറ്റിംഗ് വിവരങ്ങൾ രേഖപ്പെടുത്തുക") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("യോഗത്തിന്റെ വിഷയം (Meeting Title) *") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Text("യോഗത്തിന്റെ തരം (Category) *", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Committee (കമ്മിറ്റി)", "General Body (ജനറൽ ബോഡി)", "Public Program").forEach { cat ->
                                FilterChip(
                                    selected = category == cat,
                                    onClick = { category = cat },
                                    label = { Text(cat, fontSize = 10.sp) }
                                )
                            }
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = agenda,
                            onValueChange = { agenda = it },
                            label = { Text("അജണ്ടകൾ (Agendas) *") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = attendanceCountStr,
                            onValueChange = { attendanceCountStr = it },
                            label = { Text("ഹാജരുണ്ടായിരുന്നവർ (Attendance Count)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = reportSummary,
                            onValueChange = { reportSummary = it },
                            label = { Text("പ്രസിഡന്റ്/സെക്രട്ടറി വിവരണം (Minutes summary) *") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = decisions,
                            onValueChange = { decisions = it },
                            label = { Text("തീരുമാനങ്ങൾ (Decisions)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isBlank() || agenda.isBlank() || reportSummary.isBlank()) return@Button
                        val record = MeetingRecord(
                            title = title,
                            category = category,
                            agenda = agenda,
                            attendanceCount = attendanceCountStr.toIntOrNull() ?: 0,
                            reportSummary = reportSummary,
                            decisions = decisions
                        )
                        viewModel.insertMeetingRecord(record)
                        showAddMeetingDialog = false
                    }
                ) {
                    Text("രേഖപ്പെടുത്തുക")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMeetingDialog = false }) {
                    Text("റദ്ദാക്കുക")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategorisedReportsTab(members: List<Member>, families: List<Family>) {
    var selectedReportSection by remember { mutableStateOf(0) } // 0: Blood Groups, 1: Pravasis, 2: Yateems

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Selection buttons
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                onClick = { selectedReportSection = 0 },
                colors = ButtonDefaults.buttonColors(containerColor = if (selectedReportSection == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.weight(1.5f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("രക്ത ഗ്രൂപ്പുകൾ (Blood)", fontSize = 11.sp, color = if (selectedReportSection == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
                onClick = { selectedReportSection = 1 },
                colors = ButtonDefaults.buttonColors(containerColor = if (selectedReportSection == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.weight(1.3f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("പ്രവാസികൾ (NRI)", fontSize = 11.sp, color = if (selectedReportSection == 1) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
                onClick = { selectedReportSection = 2 },
                colors = ButtonDefaults.buttonColors(containerColor = if (selectedReportSection == 2) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.weight(1.3f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("യതീം മക്കൾ (Orphan)", fontSize = 11.sp, color = if (selectedReportSection == 2) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        when (selectedReportSection) {
            0 -> {
                // Blood Group Report
                Text("രക്തഗ്രൂപ്പ് റിപ്പോർട്ടുകൾ", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                val groups = listOf("O+", "A+", "B+", "AB+", "O-", "A-", "B-", "AB-")
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(groups) { bg ->
                        val matchingMembers = members.filter { it.bloodGroup.trim() == bg }
                        var reportExpanded by remember { mutableStateOf(false) }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                                .clickable { reportExpanded = !reportExpanded }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color.Red.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(bg, color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                        Text("രക്തഗ്രൂപ്പ് $bg ഉള്ളവർ", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Text("${matchingMembers.size} പേർ", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
                                }

                                AnimatedVisibility(visible = reportExpanded && matchingMembers.isNotEmpty()) {
                                    Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                        matchingMembers.forEach { m ->
                                            val fam = families.firstOrNull { it.id == m.familyId }
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Column {
                                                    Text(m.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    Text("Family: ${fam?.houseName ?: "N/A"}", fontSize = 10.sp, color = Color.Gray)
                                                }
                                                if (m.phone.isNotEmpty()) {
                                                    Text("📞 ${m.phone}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                                } else {
                                                    Text("📞 ${fam?.contactNo ?: "N/A"}", fontSize = 12.sp, color = Color.Gray)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // NRI Directory
                val nriList = members.filter { it.isPravasi }
                Text("മഹല്ല് പ്രവാസി ഡയറക്ടറി ( NRI - ${nriList.size} പേർ)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                if (nriList.isEmpty()) {
                    Text("പ്രവാസികളായ അംഗങ്ങളെയൊന്നും ചേർത്തിട്ടില്ല", color = Color.Gray, fontSize = 12.sp)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(nriList) { m ->
                            val fam = families.firstOrNull { it.id == m.familyId }
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
                                Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text(m.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("House: ${fam?.houseName} | Ward: ${fam?.wardNo}", fontSize = 11.sp, color = Color.Gray)
                                        Text("Edu: ${m.education} | Job: ${m.employment}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                    Icon(Icons.Default.FlightTakeoff, contentDescription = "Pravasi", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                // Orphan/Yateem Report
                val yateems = members.filter { it.isOrphan }
                Text("യതീം മക്കളുടെ വിവരങ്ങൾ ( Orphans - ${yateems.size} പേർ)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Red)
                if (yateems.isEmpty()) {
                    Text("രേഖകളിൽ യതീം മക്കളുടെ വിവരങ്ങളില്ല", color = Color.Gray, fontSize = 12.sp)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(yateems) { m ->
                            val fam = families.firstOrNull { it.id == m.familyId }
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
                                Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text(m.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("Age: ${m.age} | Blood: ${m.bloodGroup}", fontSize = 11.sp, color = Color.Gray)
                                        Text("Family: ${fam?.houseName} (Ward ${fam?.wardNo})", fontSize = 11.sp, color = Color.Gray)
                                    }
                                    Icon(Icons.Default.Favorite, contentDescription = "Welfare Sponsor Needed", tint = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EncryptedSyncTab(viewModel: MahalluViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var passwordInput by remember { mutableStateOf("mahallu123") }
    var encryptedBackupCode by remember { mutableStateOf("") }
    var importCode by remember { mutableStateOf("") }

    var statusMessage by remember { mutableStateOf("") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("വിവര സംരക്ഷണവും സിൻക്രോണൈസേഷനും", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Decentralized, Encrypted Offline Backups", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }

        // Encryption Password card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1. സുരക്ഷാ പാസ്‌വേഡ് സെറ്റ് ചെയ്യുക (Encryption Key)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("നിങ്ങളുടെ ഡാറ്റാബേസ് പൂർണ്ണമായും എൻക്രിപ്റ്റ് ചെയ്യാൻ ഉപയോഗിക്കുന്ന കീയാണിത്. ഇത് നഷ്ടപ്പെട്ടാൽ ബാക്കപ്പുകൾ റീസ്റ്റോർ ചെയ്യാൻ സാധിക്കില്ല.", fontSize = 11.sp, color = Color.DarkGray)
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            viewModel.updateEncryptionPassword(it)
                        },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Key") },
                        label = { Text("Encryption Password *") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Export Database
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("2. എൻക്രിപ്റ്റ് ചെയ്ത ബാക്കപ്പ് എടുക്കുക (Export Encrypted)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("നിങ്ങളുടെ കംപ്ലീറ്റ് ഡാറ്റ ഒരൊറ്റ സുരക്ഷിത കീ കോഡാക്കി മാറ്റുക. ഇത് കോപ്പി ചെയ്ത് സൂക്ഷിക്കുകയോ മറ്റു മഹല്ല് ഭാരവാഹികളുമായി ഷെയർ ചെയ്യുകയോ ചെയ്യാം.", fontSize = 11.sp, color = Color.DarkGray)

                    Button(
                        onClick = {
                            coroutineScope.launch {
                                try {
                                    val code = viewModel.exportEncryptedBackup(passwordInput)
                                    encryptedBackupCode = code
                                    statusMessage = "ബാക്കപ്പ് കോഡ് വിജയകരമായി ജനറേറ്റ് ചെയ്തിരിക്കുന്നു!"
                                } catch (e: Exception) {
                                    statusMessage = "Error: ${e.localizedMessage}"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Backup, contentDescription = "Export")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ബാക്കപ്പ് കോഡ് നിർമ്മിക്കുക (Generate Backup)")
                    }

                    if (encryptedBackupCode.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = encryptedBackupCode,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Encrypted Security Code (AES-256)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val clipboardManager = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                    val clipData = android.content.ClipData.newPlainText("Mahallu Encrypted Backup", encryptedBackupCode)
                                    clipboardManager.setPrimaryClip(clipData)
                                    statusMessage = "ബാക്കപ്പ് കോഡ് ക്ലിപ്പ്ബോർഡിലേക്ക് കോപ്പി ചെയ്തു!"
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("കോപ്പി ചെയ്യുക")
                            }

                            Button(
                                onClick = {
                                    val shareIntent = android.content.Intent().apply {
                                        action = android.content.Intent.ACTION_SEND
                                        type = "text/plain"
                                        putExtra(android.content.Intent.EXTRA_TEXT, encryptedBackupCode)
                                    }
                                    context.startActivity(android.content.Intent.createChooser(shareIntent, "സുരക്ഷിത ബാക്കപ്പ് ഷെയർ ചെയ്യുക"))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Share")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ഷെയർ ചെയ്യുക")
                            }
                        }
                    }
                }
            }
        }

        // Import Database
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("3. ബാക്കപ്പ് തിരികെ എടുക്കുക (Import Encrypted)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("ലഭിച്ച എൻക്രിപ്റ്റ് ചെയ്ത ബാക്കപ്പ് കോഡ് താഴെ പേസ്റ്റ് ചെയ്ത് സെക്യൂരിറ്റി പാസ്‌വേഡ് ഉപയോഗിച്ച് ഡിക്രിപ്റ്റ് ചെയ്തു വിവരങ്ങൾ പൂർണ്ണമായി റീസ്റ്റോർ ചെയ്യാം.", fontSize = 11.sp, color = Color.DarkGray)

                    OutlinedTextField(
                        value = importCode,
                        onValueChange = { importCode = it },
                        label = { Text("Paste Encrypted Backup Code Here") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                    )

                    Button(
                        onClick = {
                            if (importCode.isBlank()) {
                                statusMessage = "ദയവായി ബാക്കപ്പ് കോഡ് പേസ്റ്റ് ചെയ്യുക!"
                                return@Button
                            }
                            coroutineScope.launch {
                                val success = viewModel.importEncryptedBackup(importCode, passwordInput)
                                if (success) {
                                    statusMessage = "വിജയകരം! എല്ലാ മഹല്ല് വിവരങ്ങളും വിജയകരമായി റീസ്റ്റോർ ചെയ്തിരിക്കുന്നു. (Import Succeeded!)"
                                    importCode = ""
                                } else {
                                    statusMessage = "പരാജയപ്പെട്ടു! ദയവായി പാസ്‌വേഡും ബാക്കപ്പ് കോഡും വീണ്ടും പരിശോധിക്കുക."
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Import")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ബാക്കപ്പ് റീസ്റ്റോർ ചെയ്യുക (Decrypt & Import)")
                    }
                }
            }
        }

        // Open source license info
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("വിശ്വസ്തം, സുരക്ഷിതം, വികേന്ദ്രീകൃതം (Trust & Privacy)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("ഈ ആപ്ലിക്കേഷൻ 100% ഓഫ്‌ലൈനായാണ് പ്രവർത്തിക്കുന്നത്. ഒരു സെൻട്രൽ ക്ലൗഡ് സെർവറുമില്ല, നിങ്ങളുടെ മഹല്ല് രേഖകൾ മറ്റാർക്കും ലഭ്യമാകില്ല. ഇത് പൂർണ്ണമായും ഓപ്പൺ സോഴ്സാണ് (Open Source under GPLv3 license).", fontSize = 11.sp)
                }
            }
        }

        // Status Toast Simulation Box
        if (statusMessage.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "Status", tint = MaterialTheme.colorScheme.primary)
                        Text(statusMessage, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { statusMessage = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}


