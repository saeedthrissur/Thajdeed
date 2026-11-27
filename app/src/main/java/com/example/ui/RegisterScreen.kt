package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: MahalluViewModel,
    registryRecords: List<RegistryRecord>
) {
    val context = LocalContext.current
    var selectedSubTab by remember { mutableStateOf(0) } // 0: Registers, 1: Certificate Generator

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Tab row for Registry vs Certificate
        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ഔദ്യോഗിക രജിസ്റ്ററുകൾ", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Official Registers", fontSize = 10.sp)
                    }
                }
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("സർട്ടിഫിക്കറ്റ് പ്രിന്റർ", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Certificate Hub", fontSize = 10.sp)
                    }
                }
            )
        }

        if (selectedSubTab == 0) {
            RegistryTab(viewModel, registryRecords)
        } else {
            CertificateTab(viewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistryTab(viewModel: MahalluViewModel, records: List<RegistryRecord>) {
    var filterType by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }

    val recordTypes = listOf("All", "NIKAH", "DEATH", "GRAVE", "WAQF", "ASSET", "RENT", "MADRASA", "DARAS")

    val filteredRecords = records.filter {
        filterType == "All" || it.type == filterType
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("മഹല്ല് രജിസ്റ്ററുകൾ", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Official Mahallu Records & Registrations", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }

        Button(
            onClick = { showAddDialog = true },
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add")
            Spacer(modifier = Modifier.width(4.dp))
            Text("രേഖ ചേർക്കുക")
        }
    }

    // Filter Chips Row
    LazyColumn(modifier = Modifier.height(48.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                recordTypes.forEach { type ->
                    FilterChip(
                        selected = filterType == type,
                        onClick = { filterType = type },
                        label = { Text(type, fontSize = 11.sp) }
                    )
                }
            }
        }
    }

    if (filteredRecords.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("രജിസ്റ്ററുകളിൽ വിവരങ്ങളൊന്നും കാണുന്നില്ല", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filteredRecords) { record ->
                RegistryRecordItem(record, onDelete = { viewModel.deleteRegistryRecord(record) })
            }
        }
    }

    // Add Registry Dialog
    if (showAddDialog) {
        var type by remember { mutableStateOf("NIKAH") }
        var primaryName by remember { mutableStateOf("") }
        var secondaryName by remember { mutableStateOf("") }
        var details by remember { mutableStateOf("") }
        var amountStr by remember { mutableStateOf("") }
        var status by remember { mutableStateOf("Active") }
        var remarks by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("പുതിയ രജിസ്റ്റർ ചേർക്കുക") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text("രജിസ്റ്റർ ഇനം (Select Registry Category) *", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        var typeExpanded by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = { typeExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                                Text(type)
                            }
                            DropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                                listOf("NIKAH", "DEATH", "GRAVE", "WAQF", "ASSET", "RENT", "MADRASA", "DARAS").forEach { t ->
                                    DropdownMenuItem(text = { Text(t) }, onClick = { type = t; typeExpanded = false })
                                }
                            }
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = primaryName,
                            onValueChange = { primaryName = it },
                            label = { Text(
                                when (type) {
                                    "NIKAH" -> "വരന്റെ പേര് (Groom Name) *"
                                    "DEATH" -> "മരണപ്പെട്ടയാളുടെ പേര് (Deceased Name) *"
                                    "RENT" -> "വാടകക്കാരന്റെ പേര് (Tenant Name) *"
                                    "MADRASA", "DARAS" -> "വിദ്യാർത്ഥിയുടെ പേര് (Student Name) *"
                                    "WAQF", "ASSET" -> "വസ്തു / അസറ്റിന്റെ പേര് (Asset Name) *"
                                    else -> "പ്രധാന പേര് (Primary Name) *"
                                }
                            ) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = secondaryName,
                            onValueChange = { secondaryName = it },
                            label = { Text(
                                when (type) {
                                    "NIKAH" -> "വധുവിന്റെ പേര് (Bride Name) *"
                                    "DEATH" -> "രക്ഷിതാവ് / ഭർത്താവ് / ഭാര്യ (Guardian/Spouse)"
                                    "MADRASA", "DARAS" -> "രക്ഷിതാവിന്റെ പേര് (Parent/Guardian)"
                                    else -> "മറ്റു വിവരങ്ങൾ / ഉപ നാമം"
                                }
                            ) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = details,
                            onValueChange = { details = it },
                            label = { Text("വിശദവിവരങ്ങൾ (Description / Status) *") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = amountStr,
                            onValueChange = { amountStr = it },
                            label = { Text("തുക (ഫീസ് / വാടക / സംഭാവന - ₹)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = remarks,
                            onValueChange = { remarks = it },
                            label = { Text("കുറിപ്പുകൾ (Remarks)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (primaryName.isBlank() || details.isBlank()) return@Button
                        val record = RegistryRecord(
                            type = type,
                            primaryName = primaryName,
                            secondaryName = secondaryName,
                            details = details,
                            amount = amountStr.toDoubleOrNull() ?: 0.0,
                            status = status,
                            remarks = remarks
                        )
                        viewModel.insertRegistryRecord(record)
                        showAddDialog = false
                    }
                ) {
                    Text("രജിസ്റ്റർ ചെയ്യുക")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("റദ്ദാക്കുക")
                }
            }
        )
    }
}

@Composable
fun RegistryRecordItem(record: RegistryRecord, onDelete: () -> Unit) {
    val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(record.date))
    val badgeColor = when (record.type) {
        "NIKAH" -> Color(0xFFD4A373) // Gold
        "DEATH" -> Color(0xFFBA1A1A) // Red/Crimson
        "GRAVE" -> Color.Gray
        "WAQF" -> Color(0xFF006644) // Emerald
        "ASSET", "RENT" -> Color(0xFF1F4E3D)
        else -> Color(0xFF2D6A4F) // Madrasa / Daras
    }

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Type Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(badgeColor.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = record.type,
                    color = badgeColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (record.secondaryName.isNotEmpty()) "${record.primaryName} 🤝 ${record.secondaryName}" else record.primaryName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = record.details,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                if (record.amount > 0) {
                    Text(
                        text = "തുക/ഫീസ്: ₹${record.amount}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "തീയതി: $dateStr",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CertificateTab(viewModel: MahalluViewModel) {
    val context = LocalContext.current
    var certType by remember { mutableStateOf("MARRIAGE") } // MARRIAGE, DEATH, NOC, CLEARANCE, DIVORCE
    var refNo by remember { mutableStateOf("MA/CERT/2026/102") }
    var applicantName by remember { mutableStateOf("") }
    var spouseName by remember { mutableStateOf("") }
    var fatherName by remember { mutableStateOf("") }
    var dateOfEvent by remember { mutableStateOf("15-05-2026") }
    var placeOfEvent by remember { mutableStateOf("Mahallu Masjid Auditorium") }
    var remarks by remember { mutableStateOf("Verified with Mahallu marriage registry volume 12, page 45.") }

    var previewMode by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "ഔദ്യോഗിക സർട്ടിഫിക്കറ്റ് പ്രിന്റർ",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Instant Bilingual Certificate Generator",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )

        if (!previewMode) {
            // Certificate settings
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("സർട്ടിഫിക്കറ്റ് ഇനം തിരഞ്ഞെടുക്കുക (Select Type)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("MARRIAGE", "DEATH", "NOC", "CLEARANCE", "DIVORCE").forEach { t ->
                            FilterChip(
                                selected = certType == t,
                                onClick = { certType = t },
                                label = { Text(t, fontSize = 10.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = refNo,
                        onValueChange = { refNo = it },
                        label = { Text("റഫറൻസ് നമ്പർ (Ref No)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = applicantName,
                        onValueChange = { applicantName = it },
                        label = { Text(
                            when (certType) {
                                "MARRIAGE" -> "വരന്റെ പേര് (Groom Name)"
                                "DEATH" -> "മരണപ്പെട്ടയാളുടെ പേര് (Deceased Name)"
                                else -> "അപേക്ഷകന്റെ പേര് (Applicant Name)"
                            }
                        ) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (certType == "MARRIAGE" || certType == "DIVORCE") {
                        OutlinedTextField(
                            value = spouseName,
                            onValueChange = { spouseName = it },
                            label = { Text("വധുവിന്റെ പേര് (Bride Name)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = fatherName,
                        onValueChange = { fatherName = it },
                        label = { Text("പിതാവ് / രക്ഷിതാവ് (Father/Guardian Name)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dateOfEvent,
                            onValueChange = { dateOfEvent = it },
                            label = { Text("തീയതി (Date of Event)") },
                            modifier = Modifier.weight(1.5f)
                        )
                        OutlinedTextField(
                            value = placeOfEvent,
                            onValueChange = { placeOfEvent = it },
                            label = { Text("സ്ഥലം (Place)") },
                            modifier = Modifier.weight(2f)
                        )
                    }

                    OutlinedTextField(
                        value = remarks,
                        onValueChange = { remarks = it },
                        label = { Text("കുറിപ്പുകൾ / സാക്ഷ്യപ്പെടുത്തൽ (Verification Remarks)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            if (applicantName.isNotEmpty()) previewMode = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Print, contentDescription = "Generate")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("സർട്ടിഫിക്കറ്റ് നിർമ്മിക്കുക (Generate Certificate)")
                    }
                }
            }
        } else {
            // Display Certificate layout
            CertificatePreviewLayout(
                type = certType,
                refNo = refNo,
                applicantName = applicantName,
                spouseName = spouseName,
                fatherName = fatherName,
                dateOfEvent = dateOfEvent,
                placeOfEvent = placeOfEvent,
                remarks = remarks,
                onBack = { previewMode = false }
            )
        }
    }
}

@Composable
fun CertificatePreviewLayout(
    type: String,
    refNo: String,
    applicantName: String,
    spouseName: String,
    fatherName: String,
    dateOfEvent: String,
    placeOfEvent: String,
    remarks: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val today = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())

    val certificateText = buildString {
        appendLine("📜 *MAHALLU OFFICIAL CERTIFICATE* 📜")
        appendLine("Ref: $refNo")
        appendLine("Date: $today")
        appendLine("---------------------------------------")
        appendLine("Type: ${type.uppercase()} CERTIFICATE")
        appendLine("This is to certify that Mr/Mrs: $applicantName")
        if (fatherName.isNotEmpty()) appendLine("Son/Daughter of: $fatherName")
        if (spouseName.isNotEmpty()) appendLine("Spouse: $spouseName")
        appendLine("Event Date: $dateOfEvent")
        appendLine("Event Location: $placeOfEvent")
        appendLine("Verification Status: Approved & Sealed")
        appendLine("Remarks: $remarks")
        appendLine("---------------------------------------")
        appendLine("Issued digitally by Mahallu Executive Committee.")
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                Spacer(modifier = Modifier.width(4.dp))
                Text("തിരുത്തുക")
            }

            Button(
                onClick = {
                    val shareIntent = android.content.Intent()
                    shareIntent.action = android.content.Intent.ACTION_SEND
                    shareIntent.type = "text/plain"
                    shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, certificateText)
                    context.startActivity(android.content.Intent.createChooser(shareIntent, "സർട്ടിഫിക്കറ്റ് ഷെയർ ചെയ്യുക"))
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Share, contentDescription = "Share")
                Spacer(modifier = Modifier.width(4.dp))
                Text("ഷെയർ / പ്രിന്റ്")
            }
        }

        // Formal Printed Certificate Card Layout
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(2.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header of Mosque
                Icon(
                    imageVector = Icons.Default.AccountBalance,
                    contentDescription = "Emblem",
                    tint = Color(0xFF006644),
                    modifier = Modifier.size(40.dp)
                )

                Text(
                    text = "മഹല്ല് ജമാഅത്ത് കമ്മിറ്റി ഓഫീസ്",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF006644),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "OFFICE OF THE MAHALLU JAMAAH COMMITTEE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Official Digitized Certificate System",
                    fontSize = 9.sp,
                    color = Color.Gray
                )

                HorizontalDivider(color = Color(0xFF006644), thickness = 2.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "No: $refNo", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Date: $today", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Certificate Title
                Text(
                    text = when (type) {
                        "MARRIAGE" -> "വിവാഹ സർട്ടിഫിക്കറ്റ് (MARRIAGE CERTIFICATE)"
                        "DEATH" -> "മരണ സർട്ടിഫിക്കറ്റ് (DEATH CERTIFICATE)"
                        "NOC" -> "വിവാഹ നിശ്ചയ അനുമതി പത്രം (NOC FOR MARRIAGE)"
                        "CLEARANCE" -> "വിടുതൽ സർട്ടിഫിക്കറ്റ് (CLEARANCE CERTIFICATE)"
                        else -> "വിവാഹ മോചന സർട്ടിഫിക്കറ്റ് (DIVORCE CERTIFICATE)"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD4A373),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .border(1.dp, Color(0xFFD4A373), RoundedCornerShape(4.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Body text
                val bodyText = when (type) {
                    "MARRIAGE" -> "This is to officially certify that the marriage between $applicantName and $spouseName (Daughter of $fatherName) was successfully solemnized at $placeOfEvent on $dateOfEvent as registered under the Mahallu Marriage Registry."
                    "DEATH" -> "This is to officially certify that Mr/Mrs $applicantName, child of $fatherName, expired on $dateOfEvent at $placeOfEvent and was buried in the Mahallu Kabristan in accordance with Islamic tradition."
                    "NOC" -> "This is to certify that $applicantName, child of $fatherName, is a member of this Mahallu, and there is no objection (NOC) for his/her marriage registration with other Mahallu panels."
                    "CLEARANCE" -> "This is to certify that $applicantName, child of $fatherName, has cleared all Mahallu monthly subscriptions (വരിസംഖ്യ) and liabilities, and is cleared in good standing."
                    else -> "This is to certify that the divorce (ത്വലാഖ്) between $applicantName and $spouseName has been officially registered with the Mahallu council on $dateOfEvent."
                }

                Text(
                    text = bodyText,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Remarks
                Text(
                    text = "സാക്ഷ്യം / Remarks: $remarks",
                    fontSize = 11.sp,
                    color = Color.DarkGray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Signatures row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .border(1.dp, Color(0xFF006644), RoundedCornerShape(24.dp))
                                .background(Color(0xFF006644).copy(alpha = 0.05f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = "Seal", tint = Color(0xFF006644))
                        }
                        Text("OFFICIAL SEAL", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "DigiSign_MahalluAdmin",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF006644)
                        )
                        HorizontalDivider(color = Color.LightGray, thickness = 1.dp, modifier = Modifier.width(100.dp))
                        Text("MAHALLU PRESIDENT", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    }
                }
            }
        }
    }
}
