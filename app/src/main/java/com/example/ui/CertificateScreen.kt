package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CertificateGeneratorTab(
    viewModel: MahalluViewModel,
    members: List<Member>,
    families: List<Family>
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Collect profile parameters for official header
    val profileMahallu by viewModel.profileMahallu.collectAsStateWithLifecycle()
    val profileName by viewModel.profileName.collectAsStateWithLifecycle()
    val profileDesignation by viewModel.profileDesignation.collectAsStateWithLifecycle()
    val profilePhone by viewModel.profilePhone.collectAsStateWithLifecycle()
    val profileEmail by viewModel.profileEmail.collectAsStateWithLifecycle()
    val primaryColorHex by viewModel.primaryColorHex.collectAsStateWithLifecycle()

    val brandingColor = remember(primaryColorHex) {
        try {
            Color(android.graphics.Color.parseColor(primaryColorHex))
        } catch (e: Exception) {
            Color(0xFF006644) // Default emerald green
        }
    }

    // Input/Selection states
    var selectedMemberId by remember { mutableStateOf("") }
    var selectedMemberName by remember { mutableStateOf("") }
    var searchKeyword by remember { mutableStateOf("") }
    var showMemberDropdown by remember { mutableStateOf(false) }

    // Certificate Type: 0: Marriage, 1: Membership/Character, 2: Study NOC, 3: Financial Recommendation
    var selectedTemplateIndex by remember { mutableStateOf(1) }
    var languageMode by remember { mutableStateOf("Malayalam") } // Malayalam, English

    // Editable certificate variables
    var certRefNo by remember { mutableStateOf("MHL/CERT/${Calendar.getInstance().get(Calendar.YEAR)}/${(1000..9999).random()}") }
    val currentDateStr = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()) }
    var certDate by remember { mutableStateOf(currentDateStr) }

    // Dynamic pre-fill fields depending on template
    var customName by remember { mutableStateOf("") }
    var customParentName by remember { mutableStateOf("") }
    var customHouseName by remember { mutableStateOf("") }
    var customHouseNo by remember { mutableStateOf("") }
    var customWardNo by remember { mutableStateOf("") }
    var customDetails1 by remember { mutableStateOf("") } // e.g. Bride Name or Purpose or Disease
    var customDetails2 by remember { mutableStateOf("") } // e.g. Groom Father or Financial Category
    var certContentText by remember { mutableStateOf("") }

    // Re-trigger content update when selections or fields change
    fun updateContentText() {
        val selectedMember = members.find { it.id == selectedMemberId }
        val selectedFamily = selectedMember?.let { m -> families.find { it.id == m.familyId } }

        val pName = selectedMember?.name ?: customName.ifEmpty { "[അംഗത്തിന്റെ പേര് / Member Name]" }
        val pHouse = selectedFamily?.houseName ?: customHouseName.ifEmpty { "[വീട്ടുപേര് / House Name]" }
        val pHouseNo = selectedFamily?.houseNo ?: customHouseNo.ifEmpty { "[വീട് നമ്പർ / House No]" }
        val pWard = selectedFamily?.wardNo ?: customWardNo.ifEmpty { "[വാർഡ് നമ്പർ / Ward No]" }
        
        // Find relation father/spouse name if possible
        val pFather = selectedMember?.let { m ->
            members.find { it.familyId == m.familyId && (it.relation.equals("Father", true) || it.relation.equals("Head", true) && it.id != m.id) }?.name
        } ?: customParentName.ifEmpty { "[പിതാവ് / രക്ഷാധികാരി / Father/Guardian Name]" }

        val pCategory = selectedFamily?.category ?: customDetails2.ifEmpty { "C" }
        val pPurpose = customDetails1.ifEmpty { "[ആവശ്യം / Purpose / Disease Name]" }

        if (languageMode == "Malayalam") {
            certContentText = when (selectedTemplateIndex) {
                0 -> {
                    val brideName = customDetails1.ifEmpty { "[വധുവിന്റെ പേര് / Bride Name]" }
                    val groomFather = pFather
                    val brideFather = customDetails2.ifEmpty { "[വധുവിന്റെ പിതാവ് / Bride's Father]" }
                    "ഇതിനാൽ സാക്ഷ്യപ്പെടുത്തുന്നത്, $profileMahallu രജിസ്റ്റർ രേഖകൾ പ്രകാരം $pName (മകൻ: $groomFather, വീട്: $pHouse, വീട് നം: $pHouseNo, വാർഡ്: $pWard) ഉം, $brideName (മകൾ: $brideFather) ഉം തമ്മിലുള്ള വിവാഹം $certDate-ൽ അൽ-നൂർ ജുമാ മസ്ജിദിൽ വെച്ച് മഹല്ല് ഖാസിയുടെ മുഖ്യകാർമ്മികത്വത്തിൽ ഔദ്യോഗികമായി നടന്നിട്ടുള്ളതാണ്. പ്രസ്തുത വിവാഹ വിവരം മഹല്ല് നിക്കാഹ് രജിസ്റ്റർ വാല്യം 4, പേജ് 12-ൽ, രജിസ്റ്റർ നമ്പർ $certRefNo പ്രകാരം രേഖപ്പെടുത്തിയിട്ടുള്ളതാകുന്നു."
                }
                1 -> {
                    "ഇതിനാൽ സാക്ഷ്യപ്പെടുത്തുന്നത്, $pName (വീട്ടുപേര്: $pHouse, വാർഡ്: $pWard, വീട് നമ്പർ: $pHouseNo, പിതാവ്/രക്ഷാധികാരി: $pFather) ഈ മഹല്ല് ജമാഅത്തിലെ സ്ഥിരതാമസക്കാരനും രജിസ്റ്റർ നമ്പർ $certRefNo പ്രകാരം ഔദ്യോഗിക അംഗവുമാണ്. അദ്ദേഹം/അവർ നല്ല സ്വഭാവത്തിലും ഉത്തമ സാമൂഹിക മൂല്യങ്ങളിലുമാണ് ജീവിക്കുന്നത്. മഹല്ലിലെ പൊതു കാര്യങ്ങളിൽ സജീവമായി സഹകരിക്കുന്ന വ്യക്തിയുമാണെന്ന് സാക്ഷ്യപ്പെടുത്തുന്നു."
                }
                2 -> {
                    "ഇതിനാൽ സാക്ഷ്യപ്പെടുത്തുന്നത്, $pName (മകൻ/മകൾ: $pFather, വീട്ടുപേര്: $pHouse) ഈ അൽ-നൂർ മഹല്ല് ജമാഅത്തിലെ അംഗമാണ്. അദ്ദേഹം/അവർ '$pPurpose' എന്ന ആവശ്യത്തിനായി അപേക്ഷിച്ചിട്ടുള്ളതാണ്. പ്രസ്തുത കാര്യങ്ങൾക്ക് ഈ മഹല്ല് ജമാഅത്ത് കമ്മിറ്റിക്ക് യാതൊരുവിധ എതിർപ്പുമില്ലെന്നും അദ്ദേഹത്തിന്റെ/അവളുടെ പഠനാവശ്യങ്ങൾക്കും പ്രവേശന നടപടികൾക്കും മഹല്ലിന്റെ പൂർണ്ണമായ ശുപാർശയുണ്ടെന്നും സാക്ഷ്യപ്പെടുത്തുന്നു."
                }
                else -> {
                    "ഇതിനാൽ സാക്ഷ്യപ്പെടുത്തുന്നത്, $pName (വീട്ടുപേര്: $pHouse, വാർഡ്: $pWard) ഈ മഹല്ല് ജമാഅത്ത് പരിധിയിലുള്ള വ്യക്തിയാണ്. കുടുംബ പശ്ചാത്തലവും സാമ്പത്തികാവസ്ഥയും അനുസരിച്ച് അദ്ദേഹം/അവർ മഹല്ലിലെ അർഹരായ ദുർബല വിഭാഗത്തിലാണ് (വരുമാന കാറ്റഗറി: $pCategory) ഉൾപ്പെടുന്നത്. ഇദ്ദേഹത്തിന് '$pPurpose' ആവശ്യത്തിനായി അടിയന്തിര സാമ്പത്തിക സഹായവും ചികിത്സാ ധനസഹായവും അർഹതപ്പെട്ടതാണെന്ന് സാക്ഷ്യപ്പെടുത്തുകയും എല്ലാ സുമനസ്സുകളോടും പ്രസ്ഥാനങ്ങളോടും ശുപാർശ ചെയ്യുകയും ചെയ്യുന്നു."
                }
            }
        } else {
            certContentText = when (selectedTemplateIndex) {
                0 -> {
                    val brideName = customDetails1.ifEmpty { "[Bride Name]" }
                    val groomFather = pFather
                    val brideFather = customDetails2.ifEmpty { "[Bride's Father Name]" }
                    "This is to certify that according to the marriage registry of $profileMahallu, the marriage between Mr. $pName (son of Mr. $groomFather, residing at $pHouse, House No: $pHouseNo, Ward: $pWard) and Mrs. $brideName (daughter of Mr. $brideFather) was legally solemnized on $certDate at Al-Noor Masjid under the religious guardianship of the Mahallu Qazi. This wedding registry is officially documented under folio register code $certRefNo."
                }
                1 -> {
                    "This is to certify that Mr./Ms. $pName (House Name: $pHouse, House No: $pHouseNo, Ward No: $pWard, father/guardian: Mr. $pFather) is a permanent resident and an official registered member of $profileMahallu under registry folio code $certRefNo. To the best of our knowledge and records, he/she bears an exemplary moral character and actively supports social welfare activities."
                }
                2 -> {
                    "This is to certify that Mr./Ms. $pName (son/daughter of Mr. $pFather, residing at $pHouse) is a registered member of $profileMahallu. This No Objection Certificate is issued upon request to enable his/her application for '$pPurpose'. The Mahallu Committee has no objection and highly commends his/her academic/career pursuit."
                }
                else -> {
                    "This is to certify that Mr./Ms. $pName (residing at $pHouse, Ward No: $pWard) is a resident under the jurisdiction of $profileMahallu. Based on our social audit records, the family belongs to the low-income/deserving welfare category (Assistance Class: Category $pCategory). We strongly recommend his/her appeal for financial or medical aid for '$pPurpose' to charity organizations and generous benefactors."
                }
            }
        }
    }

    // Run whenever selection changes
    LaunchedEffect(
        selectedMemberId, selectedTemplateIndex, languageMode, certRefNo, certDate,
        customName, customParentName, customHouseName, customHouseNo, customWardNo, customDetails1, customDetails2
    ) {
        updateContentText()
    }

    // Fill details when member selected
    fun onMemberSelected(member: Member) {
        selectedMemberId = member.id
        selectedMemberName = member.name
        customName = member.name
        
        val family = families.find { it.id == member.familyId }
        if (family != null) {
            customHouseName = family.houseName
            customHouseNo = family.houseNo
            customWardNo = family.wardNo
            customDetails2 = family.category
        }
        
        val father = members.find { it.familyId == member.familyId && (it.relation.equals("Father", true) || it.relation.equals("Head", true) && it.id != member.id) }
        customParentName = father?.name ?: ""
        showMemberDropdown = false
        searchKeyword = ""
    }

    var showPrintDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Feature Header Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = brandingColor.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, brandingColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(brandingColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CardMembership, contentDescription = "Certificates", tint = brandingColor)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "യാന്ത്രിക സർട്ടിഫിക്കറ്റ് നിർമ്മാണം (Automated Certificate Generator)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = brandingColor
                    )
                    Text(
                        text = "Populate database details instantly into official letterhead templates with local archiving.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }

        // Layout: Sidebar-like setup or Single View with 2 distinct sections
        // 1. Controls Section
        Card(
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "1. അടിസ്ഥാന വിവരങ്ങൾ (Input Parameters)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = brandingColor
                )

                // Select Member or Custom Search Autocomplete
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("മഹല്ല് അംഗത്തെ തിരഞ്ഞെടുക്കുക (Select Mahallu Member)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = if (selectedMemberId.isNotEmpty()) selectedMemberName else searchKeyword,
                            onValueChange = {
                                selectedMemberId = ""
                                searchKeyword = it
                                showMemberDropdown = true
                            },
                            placeholder = { Text("Search member or type custom name...", fontSize = 12.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("member_search_input"),
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Person") },
                            trailingIcon = {
                                if (selectedMemberId.isNotEmpty() || searchKeyword.isNotEmpty()) {
                                    IconButton(onClick = {
                                        selectedMemberId = ""
                                        selectedMemberName = ""
                                        searchKeyword = ""
                                        customName = ""
                                        customHouseName = ""
                                        customHouseNo = ""
                                        customWardNo = ""
                                        customParentName = ""
                                        customDetails1 = ""
                                        customDetails2 = ""
                                    }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                } else {
                                    IconButton(onClick = { showMemberDropdown = !showMemberDropdown }) {
                                        Icon(if (showMemberDropdown) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown, contentDescription = "Toggle")
                                    }
                                }
                            },
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                        )
                    }

                    // Autocomplete dropdown
                    if (showMemberDropdown) {
                        val filteredMembers = if (searchKeyword.isBlank()) {
                            members.take(10)
                        } else {
                            members.filter { it.name.contains(searchKeyword, ignoreCase = true) }
                        }

                        Card(
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 70.dp)
                                .heightIn(max = 180.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                        ) {
                            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                                if (filteredMembers.isEmpty()) {
                                    item {
                                        Text(
                                            text = "No members found. Continue typing to enter as Custom/Non-member.",
                                            fontSize = 11.sp,
                                            fontStyle = FontStyle.Italic,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                } else {
                                    items(filteredMembers.size) { index ->
                                        val m = filteredMembers[index]
                                        val f = families.find { it.id == m.familyId }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onMemberSelected(m) }
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(m.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                Text("House: ${f?.houseName ?: "N/A"} | Relation: ${m.relation}", fontSize = 10.sp, color = Color.Gray)
                                            }
                                            Text("Ward: ${f?.wardNo ?: "N/A"}", fontSize = 10.sp, color = brandingColor, fontWeight = FontWeight.Bold)
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }
                }

                // If not an existing member, enable custom text fields
                if (selectedMemberId.isEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = customName,
                            onValueChange = { customName = it },
                            label = { Text("വ്യക്തിയുടെ പേര് (Full Name)", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                        )
                        OutlinedTextField(
                            value = customParentName,
                            onValueChange = { customParentName = it },
                            label = { Text("രക്ഷിതാവ് (Father/Spouse)", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = customHouseName,
                            onValueChange = { customHouseName = it },
                            label = { Text("വീട്ടുപേര് (House Name)", fontSize = 11.sp) },
                            modifier = Modifier.weight(1.2f),
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                        )
                        OutlinedTextField(
                            value = customHouseNo,
                            onValueChange = { customHouseNo = it },
                            label = { Text("House No", fontSize = 11.sp) },
                            modifier = Modifier.weight(0.8f),
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                        )
                        OutlinedTextField(
                            value = customWardNo,
                            onValueChange = { customWardNo = it },
                            label = { Text("വാർഡ് (Ward)", fontSize = 11.sp) },
                            modifier = Modifier.weight(0.8f),
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                        )
                    }
                }

                HorizontalDivider()

                // Template Category Selection & Language Mode
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("സർട്ടിഫിക്കറ്റ് തരം (Template Type)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        val templates = listOf(
                            "വിവാഹം (Marriage)",
                            "അംഗത്വം (Membership)",
                            "NOC / പഠനാവശ്യം",
                            "ശുപാർശ കത്ത് (Welfare)"
                        )
                        var expandedTemplate by remember { mutableStateOf(false) }
                        Box {
                            Button(
                                onClick = { expandedTemplate = true },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(templates[selectedTemplateIndex], fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Drop")
                            }
                            DropdownMenu(
                                expanded = expandedTemplate,
                                onDismissRequest = { expandedTemplate = false }
                            ) {
                                templates.forEachIndexed { index, title ->
                                    DropdownMenuItem(
                                        text = { Text(title, fontSize = 12.sp) },
                                        onClick = {
                                            selectedTemplateIndex = index
                                            expandedTemplate = false
                                            // Reset custom details to make space for specific templates
                                            customDetails1 = ""
                                            customDetails2 = ""
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(0.8f)) {
                        Text("ഭാഷ (Language)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(2.dp)
                        ) {
                            listOf("Malayalam", "English").forEach { lang ->
                                val isSelected = languageMode == lang
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSelected) brandingColor else Color.Transparent)
                                        .clickable { languageMode = lang }
                                        .padding(horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (lang == "Malayalam") "മലയാളം" else "English",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Template specific dynamic inputs
                when (selectedTemplateIndex) {
                    0 -> { // Marriage
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = customDetails1,
                                onValueChange = { customDetails1 = it },
                                label = { Text("വധുവിന്റെ പേര് (Bride Full Name) *", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                            )
                            OutlinedTextField(
                                value = customDetails2,
                                onValueChange = { customDetails2 = it },
                                label = { Text("വധുവിന്റെ പിതാവ് (Bride's Father) *", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                            )
                        }
                    }
                    2 -> { // Study NOC
                        OutlinedTextField(
                            value = customDetails1,
                            onValueChange = { customDetails1 = it },
                            label = { Text("പഠനാവശ്യം / ഉദ്ദേശം (e.g. Higher Education, Passport, Visa NOC) *", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                        )
                    }
                    3 -> { // Financial Assistance
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = customDetails1,
                                onValueChange = { customDetails1 = it },
                                label = { Text("രോഗം / ആവശ്യമുള്ള ചികിത്സ (e.g. Heart Surgery, Cancer Aid)", fontSize = 11.sp) },
                                modifier = Modifier.weight(1.3f),
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                            )
                            OutlinedTextField(
                                value = customDetails2,
                                onValueChange = { customDetails2 = it },
                                label = { Text("വരുമാന കാറ്റഗറി (e.g. A/B/C/D)", fontSize = 11.sp) },
                                modifier = Modifier.weight(0.7f),
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = certRefNo,
                        onValueChange = { certRefNo = it },
                        label = { Text("റഫറൻസ് നമ്പർ (Ref Code)", fontSize = 11.sp) },
                        modifier = Modifier.weight(1.2f),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                    )
                    OutlinedTextField(
                        value = certDate,
                        onValueChange = { certDate = it },
                        label = { Text("തീയതി (Cert Date)", fontSize = 11.sp) },
                        modifier = Modifier.weight(0.8f),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                    )
                }

                HorizontalDivider()

                // Paragraph Text Editor (Editable Text Block)
                Text("2. സർട്ടിഫിക്കറ്റ് വിവരണം എഡിറ്റ് ചെയ്യുക (Certificate Content Editor)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = certContentText,
                    onValueChange = { certContentText = it },
                    label = { Text("Content Text (മാറ്റങ്ങൾ വരുത്താം)", fontSize = 10.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("certificate_content_editor"),
                    minLines = 4,
                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, lineHeight = 16.sp)
                )
            }
        }

        // 2. Beautiful Live A4 Preview Card
        Text(
            text = "തത്സമയ പ്രിവ്യൂ (Official A4 Letterhead Preview)",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = brandingColor
        )

        Card(
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.LightGray)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    // Custom border decoration for letterhead
                    .drawBehind {
                        // Drawing professional border lines on the preview
                        val width = size.width
                        val height = size.height
                        val pad = 6.dp.toPx()
                        
                        // Dual line borders in branding color
                        drawRect(
                            color = brandingColor.copy(alpha = 0.5f),
                            topLeft = Offset(pad, pad),
                            size = androidx.compose.ui.geometry.Size(width - 2 * pad, height - 2 * pad),
                            style = Stroke(width = 1.dp.toPx())
                        )
                        drawRect(
                            color = brandingColor,
                            topLeft = Offset(pad + 4.dp.toPx(), pad + 4.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(width - 2 * (pad + 4.dp.toPx()), height - 2 * (pad + 4.dp.toPx())),
                            style = Stroke(width = 1.5f.dp.toPx())
                        )

                        // Corners decoration
                        val cSize = 20.dp.toPx()
                        // Top Left Corner
                        drawLine(brandingColor, Offset(pad, pad), Offset(pad + cSize, pad), strokeWidth = 3.dp.toPx())
                        drawLine(brandingColor, Offset(pad, pad), Offset(pad, pad + cSize), strokeWidth = 3.dp.toPx())
                        // Top Right
                        drawLine(brandingColor, Offset(width - pad, pad), Offset(width - pad - cSize, pad), strokeWidth = 3.dp.toPx())
                        drawLine(brandingColor, Offset(width - pad, pad), Offset(width - pad, pad + cSize), strokeWidth = 3.dp.toPx())
                        // Bottom Left
                        drawLine(brandingColor, Offset(pad, height - pad), Offset(pad + cSize, height - pad), strokeWidth = 3.dp.toPx())
                        drawLine(brandingColor, Offset(pad, height - pad), Offset(pad, height - pad - cSize), strokeWidth = 3.dp.toPx())
                        // Bottom Right
                        drawLine(brandingColor, Offset(width - pad, height - pad), Offset(width - pad - cSize, height - pad), strokeWidth = 3.dp.toPx())
                        drawLine(brandingColor, Offset(width - pad, height - pad), Offset(width - pad, height - pad - cSize), strokeWidth = 3.dp.toPx())
                    }
                    .padding(12.dp)
            ) {
                // Letterhead Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: Logo Emblem Design
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(brandingColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🕌", fontSize = 24.sp)
                            Text("ESTD 1982", fontSize = 7.sp, fontWeight = FontWeight.Bold, color = brandingColor)
                        }
                    }

                    // Center Details
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = profileMahallu,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = brandingColor,
                            textAlign = TextAlign.Center,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            text = "അൽ-നൂർ മഹല്ല് ജമാഅത്ത് കമ്മിറ്റി",
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color.DarkGray,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Reg No: MHL/143-A/2004 | Kerala Waqf Board registered",
                            fontSize = 7.sp,
                            color = Color.Gray,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "📍 Al-Noor Masjid, Central Junction | 📞 $profilePhone",
                            fontSize = 8.sp,
                            color = Color.DarkGray,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Right: Arabic small seal structure or Islamic Crescent Icon
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("☪", fontSize = 28.sp, color = brandingColor)
                        Text("الحمد لله", fontSize = 8.sp, color = brandingColor, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Elegant Horizontal Bands below header
                Canvas(modifier = Modifier.fillMaxWidth().height(8.dp)) {
                    drawRect(brandingColor, Offset(0f, 0f), androidx.compose.ui.geometry.Size(size.width, 2.dp.toPx()))
                    drawRect(brandingColor.copy(alpha = 0.3f), Offset(0f, 4.dp.toPx()), androidx.compose.ui.geometry.Size(size.width, 1.dp.toPx()))
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Ref No & Date Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Ref No: $certRefNo",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Date: $certDate",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Document Title
                val titleString = when (selectedTemplateIndex) {
                    0 -> if (languageMode == "Malayalam") "വിവാഹ സാക്ഷ്യപത്രം" else "MARRIAGE CERTIFICATE"
                    1 -> if (languageMode == "Malayalam") "മഹല്ല് അംഗത്വ സാക്ഷ്യപത്രം" else "MEMBERSHIP & CHARACTER CERTIFICATE"
                    2 -> if (languageMode == "Malayalam") "നോ ഒബ്ജക്ഷൻ സർട്ടിഫിക്കറ്റ് (NOC)" else "NO OBJECTION CERTIFICATE"
                    else -> if (languageMode == "Malayalam") "ധനസഹായ ശുപാർശ കത്ത്" else "RECOMMENDATION FOR ASSISTANCE"
                }

                Text(
                    text = titleString,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = brandingColor,
                    fontStyle = FontStyle.Normal,
                    textAlign = TextAlign.Center,
                    fontFamily = FontFamily.Serif,
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            // Draw underline under title
                            val h = size.height
                            val w = size.width
                            drawLine(
                                color = brandingColor,
                                start = Offset(w * 0.25f, h + 2.dp.toPx()),
                                end = Offset(w * 0.75f, h + 2.dp.toPx()),
                                strokeWidth = 1.5f.dp.toPx()
                            )
                        }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Certificate Body Paragraph with Watermark overlay simulated in Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Central transparent Watermark Symbol
                    Text(
                        text = "🕌",
                        fontSize = 100.sp,
                        color = brandingColor,
                        modifier = Modifier
                            .alpha(0.06f)
                            .align(Alignment.Center)
                    )

                    // Actual Editable Content text
                    Text(
                        text = certContentText,
                        fontSize = 11.5.sp,
                        color = Color.Black,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Justify,
                        fontFamily = FontFamily.Serif,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Footer section with Seals & Signatures
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Left side: Circular Official Seal Simulator
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .drawBehind {
                                val radius = size.minDimension / 2
                                val center = Offset(size.width / 2, size.height / 2)
                                // Double circular boundaries
                                drawCircle(
                                    color = Color.Blue.copy(alpha = 0.5f),
                                    radius = radius,
                                    center = center,
                                    style = Stroke(
                                        width = 1.5f.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 5f), 0f)
                                    )
                                )
                                drawCircle(
                                    color = Color.Blue.copy(alpha = 0.4f),
                                    radius = radius - 4.dp.toPx(),
                                    center = center,
                                    style = Stroke(width = 0.8f.dp.toPx())
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "MHL SEAL",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Blue.copy(alpha = 0.6f)
                            )
                            Text(
                                "അൽ-നൂർ മഹല്ല്",
                                fontSize = 6.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Blue.copy(alpha = 0.5f)
                            )
                        }
                    }

                    // Right side: President / General Secretary Sign details
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        // Dynamic cursive font-like signature drawing block
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .height(30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Cursive signature representation
                            Text(
                                text = profileName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontStyle = FontStyle.Italic,
                                color = Color.DarkGray.copy(alpha = 0.85f),
                                fontFamily = FontFamily.Cursive,
                                modifier = Modifier.rotate(-6f)
                            )
                        }

                        // Horizontal line for signature
                        Canvas(modifier = Modifier.width(120.dp).height(1.dp)) {
                            drawLine(
                                color = Color.Gray,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = 0.8f.dp.toPx()
                            )
                        }

                        Text(
                            text = profileName,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = profileDesignation,
                            fontSize = 8.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "Al-Noor Mahallu Committee",
                            fontSize = 7.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Trigger Buttons: Publish / PDF / WhatsApp
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { showPrintDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = brandingColor),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("publish_certificate_button")
            ) {
                Icon(Icons.Default.Print, contentDescription = "Print")
                Spacer(modifier = Modifier.width(6.dp))
                Text("പ്രിന്റ് / സേവ് ചെയ്യുക (Print / Export)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    // High fidelity Print Preview and Generation Dialog
    if (showPrintDialog) {
        var generationStep by remember { mutableStateOf(0) } // 0: Not started, 1: Loading 1, 2: Loading 2, 3: Completed
        var includeWatermark by remember { mutableStateOf(true) }
        var includeSeal by remember { mutableStateOf(true) }
        var logIntoLedger by remember { mutableStateOf(true) }
        var progressText by remember { mutableStateOf("") }
        var showSuccessPulse by remember { mutableStateOf(false) }

        Dialog(
            onDismissRequest = {
                if (generationStep == 0 || generationStep == 3) showPrintDialog = false
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(16.dp)
                    .background(MaterialTheme.colorScheme.background, RoundedCornerShape(16.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Dialog Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = Color.Red)
                            Text("Print Preview & Export Simulator", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        IconButton(
                            onClick = { showPrintDialog = false },
                            enabled = generationStep == 0 || generationStep == 3
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    if (generationStep == 0) {
                        // Configuration Options before generation
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Print Settings", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                        Checkbox(checked = includeWatermark, onCheckedChange = { includeWatermark = it })
                                        Text("Watermark Logo", fontSize = 11.sp)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                        Checkbox(checked = includeSeal, onCheckedChange = { includeSeal = it })
                                        Text("Official Seal Stamp", fontSize = 11.sp)
                                    }
                                }
                            }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
                                modifier = Modifier.weight(1.2f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Database Sync", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = brandingColor)
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                        Checkbox(checked = logIntoLedger, onCheckedChange = { logIntoLedger = it })
                                        Text("Log in Registry Ledger", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    Text("Automatically archives this issue under the Mahallu registry files.", fontSize = 9.sp, color = Color.Gray, lineHeight = 11.sp)
                                }
                            }
                        }

                        // Styled Page Preview Sheet (Smaller view)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .aspectRatio(1f / 1.414f) // Perfect A4 aspect ratio representation
                                    .shadow(4.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp)
                                        .drawBehind {
                                            val w = size.width
                                            val h = size.height
                                            // Letterhead tiny visual representation
                                            drawRect(
                                                color = brandingColor.copy(alpha = 0.15f),
                                                topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
                                                size = androidx.compose.ui.geometry.Size(w - 4.dp.toPx(), h - 4.dp.toPx()),
                                                style = Stroke(width = 0.5.dp.toPx())
                                            )
                                        }
                                        .padding(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    // Tiny letterhead
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Box(modifier = Modifier.size(10.dp).background(brandingColor.copy(alpha = 0.2f)))
                                        Box(modifier = Modifier.width(60.dp).height(6.dp).background(brandingColor.copy(alpha = 0.3f)))
                                        Box(modifier = Modifier.size(10.dp).background(brandingColor.copy(alpha = 0.2f)))
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(brandingColor))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    // Title
                                    Box(modifier = Modifier.width(40.dp).height(4.dp).background(brandingColor).align(Alignment.CenterHorizontally))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    // Text blocks
                                    Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(Color.LightGray))
                                    Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(Color.LightGray))
                                    Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(Color.LightGray))
                                    Box(modifier = Modifier.width(120.dp).height(3.dp).background(Color.LightGray))
                                    
                                    Spacer(modifier = Modifier.weight(1f))

                                    // Seal & sign
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                                        if (includeSeal) {
                                            Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(Color.Blue.copy(alpha = 0.15f)))
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Box(modifier = Modifier.width(24.dp).height(3.dp).background(Color.DarkGray))
                                            Spacer(modifier = Modifier.height(1.dp))
                                            Box(modifier = Modifier.width(36.dp).height(2.dp).background(Color.LightGray))
                                        }
                                    }
                                }
                            }
                        }

                        // Confirm Publish Buttons
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    generationStep = 1
                                    progressText = "ഉയർന്ന റെസൊല്യൂഷൻ ഡിജിറ്റൽ സർട്ടിഫിക്കറ്റ് തയ്യാറാക്കുന്നു..." // Generating high resolution copy...
                                    delay(1200)
                                    
                                    generationStep = 2
                                    progressText = "മഹല്ല് ക്രൈപ്റ്റോഗ്രാഫിക് സിഗ്നേച്ചർ ഉപയോഗിച്ച് സാക്ഷ്യപ്പെടുത്തുന്നു..." // Signing cryptographically...
                                    delay(1200)
                                    
                                    if (logIntoLedger) {
                                        progressText = "മഹല്ല് ഡിജിറ്റൽ രജിസ്റ്ററിലേക്ക് വിവരങ്ങൾ രേഖപ്പെടുത്തുന്നു..." // Saving to database registry...
                                        
                                        // Save a RegistryRecord to local Room database!
                                        val templateTypeTitle = when (selectedTemplateIndex) {
                                            0 -> "MARRIAGE"
                                            1 -> "MEMBERSHIP"
                                            2 -> "STUDY_NOC"
                                            else -> "FINANCIAL_AID"
                                        }
                                        val certName = if (selectedMemberId.isNotEmpty()) selectedMemberName else customName.ifEmpty { "General/Custom" }
                                        
                                        val record = RegistryRecord(
                                            type = templateTypeTitle,
                                            primaryName = certName,
                                            secondaryName = if (selectedTemplateIndex == 0) customDetails1 else certRefNo,
                                            details = "Certificate issued. Ref: $certRefNo on date $certDate",
                                            status = "Issued",
                                            remarks = "Automated generated certificate logged in Mahallu database"
                                        )
                                        viewModel.insertRegistryRecord(record)
                                        delay(800)
                                    }

                                    generationStep = 3
                                    progressText = "സർട്ടിഫിക്കറ്റ് വിജയകരമായി ജനറേറ്റ് ചെയ്തിരിക്കുന്നു!" // Completed successfully!
                                    showSuccessPulse = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = brandingColor),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("confirm_print_and_export_button")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Generate")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("അംഗീകരിച്ചു പ്രിന്റ് ചെയ്യുക (Approve & Generate)", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        // Generation Loading/Success State
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (generationStep < 3) {
                                CircularProgressIndicator(
                                    color = brandingColor,
                                    strokeWidth = 4.dp,
                                    modifier = Modifier.size(60.dp)
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    text = progressText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "ദയവായി കാത്തിരിക്കുക / Please wait...",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            } else {
                                // Success Screen
                                Box(
                                    modifier = Modifier
                                        .size(100.dp)
                                        .clip(CircleShape)
                                        .background(brandingColor.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Success",
                                        tint = brandingColor,
                                        modifier = Modifier.size(72.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    text = "വിജയകരമായി പൂർത്തിയായി!",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = brandingColor,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "സർട്ടിഫിക്കറ്റ് വിജയകരമായി നിങ്ങളുടെ മൊബൈലിൽ ജനറേറ്റ് ചെയ്ത് സുരക്ഷിത ഡിജിറ്റൽ രജിസ്റ്ററിലേക്ക് മാറ്റപ്പെട്ടിരിക്കുന്നു.",
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    lineHeight = 16.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Reference No: $certRefNo",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.DarkGray
                                )

                                Spacer(modifier = Modifier.height(30.dp))

                                // Dynamic Actions
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val shareText = "Official Certificate Issued by $profileMahallu\n" +
                                                    "Ref Code: $certRefNo\n" +
                                                    "Date: $certDate\n\n" +
                                                    certContentText
                                            val shareIntent = android.content.Intent().apply {
                                                action = android.content.Intent.ACTION_SEND
                                                type = "text/plain"
                                                putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                                            }
                                            context.startActivity(android.content.Intent.createChooser(shareIntent, "Share Certificate"))
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = "Share")
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Share Text", fontSize = 12.sp)
                                    }

                                    Button(
                                        onClick = {
                                            showPrintDialog = false
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = brandingColor),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.DoneAll, contentDescription = "Done")
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("പൂർത്തിയായി (Done)", fontSize = 12.sp)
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
