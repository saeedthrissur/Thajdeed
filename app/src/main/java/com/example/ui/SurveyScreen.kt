package com.example.ui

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurveyScreen(
    viewModel: MahalluViewModel,
    families: List<Family>,
    members: List<Member>
) {
    val context = LocalContext.current

    // State managers
    var searchQuery by remember { mutableStateOf("") }
    var selectedWardFilter by remember { mutableStateOf("All") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }

    // Dialog state
    var showAddFamilyDialog by remember { mutableStateOf(false) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var selectedFamilyForMember by remember { mutableStateOf<Family?>(null) }
    var expandedFamilyId by remember { mutableStateOf<String?>(null) }

    // Edit states
    var editingFamily by remember { mutableStateOf<Family?>(null) }
    var editingMember by remember { mutableStateOf<Member?>(null) }

    // Filtered lists
    val filteredFamilies = families.filter { family ->
        val matchesSearch = family.houseName.contains(searchQuery, ignoreCase = true) ||
                family.houseNo.contains(searchQuery, ignoreCase = true) ||
                family.contactNo.contains(searchQuery, ignoreCase = true)
        val matchesWard = selectedWardFilter == "All" || family.wardNo == selectedWardFilter
        val matchesCategory = selectedCategoryFilter == "All" || family.category == selectedCategoryFilter
        matchesSearch && matchesWard && matchesCategory
    }

    val wards = listOf("All") + families.map { it.wardNo }.distinct().filter { it.isNotEmpty() }
    val categories = listOf("All", "A", "B", "C", "D")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Upper Action Bar with Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "കുടുംബ വിവരങ്ങൾ & സർവ്വേ",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Family Directory & Survey Records",
                    fontSize = 11.sp,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Button(
                onClick = { showAddFamilyDialog = true },
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Family")
                Spacer(modifier = Modifier.width(6.dp))
                Text("പുതിയ കുടുംബം", fontSize = 13.sp)
            }
        }

        // Search Bar & Filter Options
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("കുടുംബപ്പേര് / ഫോൺ നമ്പർ തിരയുക...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        // Dropdowns for Filters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Ward Filter
            var wardMenuExpanded by remember { mutableStateOf(false) }
            Box(modifier = Modifier.weight(1f)) {
                Button(
                    onClick = { wardMenuExpanded = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("വാർഡ്: $selectedWardFilter", fontSize = 12.sp)
                }
                DropdownMenu(expanded = wardMenuExpanded, onDismissRequest = { wardMenuExpanded = false }) {
                    wards.forEach { ward ->
                        DropdownMenuItem(
                            text = { Text("Ward: $ward") },
                            onClick = {
                                selectedWardFilter = ward
                                wardMenuExpanded = false
                            }
                        )
                    }
                }
            }

            // Category Filter
            var categoryMenuExpanded by remember { mutableStateOf(false) }
            Box(modifier = Modifier.weight(1f)) {
                Button(
                    onClick = { categoryMenuExpanded = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    val catText = when (selectedCategoryFilter) {
                        "A" -> "A (സമ്പന്നർ)"
                        "B" -> "B (മധ്യവർഗം)"
                        "C" -> "C (അർഹർ)"
                        "D" -> "D (യതീം/സഹായം)"
                        else -> "ആകെ ഇനം"
                    }
                    Text("ഇനം: $catText", fontSize = 11.sp)
                }
                DropdownMenu(expanded = categoryMenuExpanded, onDismissRequest = { categoryMenuExpanded = false }) {
                    categories.forEach { cat ->
                        val label = when (cat) {
                            "A" -> "A (Wealthy / സമ്പന്നർ)"
                            "B" -> "B (Middle / മധ്യവർഗം)"
                            "C" -> "C (Poor / അർഹർ)"
                            "D" -> "D (Orphan Support / സഹായം)"
                            else -> "All (എല്ലാം)"
                        }
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                selectedCategoryFilter = cat
                                categoryMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Listing families
        if (filteredFamilies.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "യോജിച്ച ഫലങ്ങളൊന്നും കാണുന്നില്ല (No family records found)",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredFamilies) { family ->
                    val familyMembers = members.filter { it.familyId == family.id }
                    val isExpanded = expandedFamilyId == family.id

                    FamilyItemCard(
                        family = family,
                        members = familyMembers,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            expandedFamilyId = if (isExpanded) null else family.id
                        },
                        onAddMember = {
                            selectedFamilyForMember = family
                            showAddMemberDialog = true
                        },
                        onEditFamily = {
                            editingFamily = family
                        },
                        onDeleteFamily = {
                            viewModel.deleteFamily(family)
                        },
                        onEditMember = { member ->
                            editingMember = member
                        },
                        onDeleteMember = { member ->
                            viewModel.deleteMember(member)
                        }
                    )
                }
            }
        }
    }

    // Add / Edit Family Dialog
    if (showAddFamilyDialog || editingFamily != null) {
        val fam = editingFamily
        var houseName by remember { mutableStateOf(fam?.houseName ?: "") }
        var houseNo by remember { mutableStateOf(fam?.houseNo ?: "") }
        var wardNo by remember { mutableStateOf(fam?.wardNo ?: "") }
        var contactNo by remember { mutableStateOf(fam?.contactNo ?: "") }
        var category by remember { mutableStateOf(fam?.category ?: "B") }
        var monthlyContribution by remember { mutableStateOf(fam?.monthlyContribution?.toString() ?: "100") }
        var remarks by remember { mutableStateOf(fam?.remarks ?: "") }

        AlertDialog(
            onDismissRequest = {
                showAddFamilyDialog = false
                editingFamily = null
            },
            title = { Text(if (fam == null) "കുടുംബവിവരങ്ങൾ ചേർക്കുക" else "കുടുംബവിവരങ്ങൾ തിരുത്തുക") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        OutlinedTextField(
                            value = houseName,
                            onValueChange = { houseName = it },
                            label = { Text("കുടുംബപ്പേര് / വീട്ടുപേര് (House Name) *") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = houseNo,
                            onValueChange = { houseNo = it },
                            label = { Text("വീട്ടു നമ്പർ (House No)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = wardNo,
                            onValueChange = { wardNo = it },
                            label = { Text("വാർഡ് നമ്പർ (Ward No) *") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = contactNo,
                            onValueChange = { contactNo = it },
                            label = { Text("ഫോൺ നമ്പർ (Contact Phone) *") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Text("സാമ്പത്തിക സ്ഥിതി (Wealth category) *", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("A", "B", "C", "D").forEach { cat ->
                                FilterChip(
                                    selected = category == cat,
                                    onClick = { category = cat },
                                    label = {
                                        Text(
                                            when (cat) {
                                                "A" -> "A (Wealthy)"
                                                "B" -> "B (Middle)"
                                                "C" -> "C (Poor)"
                                                else -> "D (Yateem)"
                                            }
                                        )
                                    }
                                )
                            }
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = monthlyContribution,
                            onValueChange = { monthlyContribution = it },
                            label = { Text("മാസാന്ത വരിസംഖ്യ (Monthly Contribution - ₹)") },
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
                        if (houseName.isBlank() || wardNo.isBlank() || contactNo.isBlank()) {
                            // Show validation error
                            return@Button
                        }
                        val finalFam = Family(
                            id = fam?.id ?: java.util.UUID.randomUUID().toString(),
                            houseName = houseName,
                            houseNo = houseNo,
                            wardNo = wardNo,
                            contactNo = contactNo,
                            category = category,
                            monthlyContribution = monthlyContribution.toDoubleOrNull() ?: 0.0,
                            remarks = remarks
                        )
                        if (fam == null) viewModel.insertFamily(finalFam) else viewModel.updateFamily(finalFam)
                        showAddFamilyDialog = false
                        editingFamily = null
                    }
                ) {
                    Text("സമർപ്പിക്കുക (Submit)")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddFamilyDialog = false
                        editingFamily = null
                    }
                ) {
                    Text("റദ്ദാക്കുക")
                }
            }
        )
    }

    // Add / Edit Member Dialog
    if (showAddMemberDialog || editingMember != null) {
        val member = editingMember
        val targetFamily = selectedFamilyForMember ?: families.firstOrNull { it.id == member?.familyId }

        if (targetFamily != null) {
            var name by remember { mutableStateOf(member?.name ?: "") }
            var age by remember { mutableStateOf(member?.age?.toString() ?: "") }
            var gender by remember { mutableStateOf(member?.gender ?: "Male") }
            var relation by remember { mutableStateOf(member?.relation ?: "Son") }
            var education by remember { mutableStateOf(member?.education ?: "") }
            var employment by remember { mutableStateOf(member?.employment ?: "") }
            var healthStatus by remember { mutableStateOf(member?.healthStatus ?: "Healthy") }
            var maritalStatus by remember { mutableStateOf(member?.maritalStatus ?: "Single") }
            var isPravasi by remember { mutableStateOf(member?.isPravasi ?: false) }
            var bloodGroup by remember { mutableStateOf(member?.bloodGroup ?: "O+") }
            var isOrphan by remember { mutableStateOf(member?.isOrphan ?: false) }
            var phone by remember { mutableStateOf(member?.phone ?: "") }
            var remarks by remember { mutableStateOf(member?.remarks ?: "") }

            AlertDialog(
                onDismissRequest = {
                    showAddMemberDialog = false
                    editingMember = null
                    selectedFamilyForMember = null
                },
                title = { Text(if (member == null) "അംഗത്തിന്റെ വിവരങ്ങൾ ചേർക്കുക" else "അംഗത്തിന്റെ വിവരങ്ങൾ തിരുത്തുക") },
                text = {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Text("കുടുംബം: ${targetFamily.houseName}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        item {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("പേര് (Full Name) *") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = age,
                                    onValueChange = { age = it },
                                    label = { Text("പ്രായം (Age) *") },
                                    modifier = Modifier.weight(1f)
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    var genderMenuExpanded by remember { mutableStateOf(false) }
                                    OutlinedTextField(
                                        value = gender,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("ലിംഗം (Gender)") },
                                        trailingIcon = {
                                            IconButton(onClick = { genderMenuExpanded = true }) {
                                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Gender")
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    DropdownMenu(expanded = genderMenuExpanded, onDismissRequest = { genderMenuExpanded = false }) {
                                        listOf("Male", "Female").forEach { g ->
                                            DropdownMenuItem(text = { Text(g) }, onClick = { gender = g; genderMenuExpanded = false })
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(modifier = Modifier.weight(1f)) {
                                    var relationMenuExpanded by remember { mutableStateOf(false) }
                                    OutlinedTextField(
                                        value = relation,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("ബന്ധം (Relation)") },
                                        trailingIcon = {
                                            IconButton(onClick = { relationMenuExpanded = true }) {
                                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Relation")
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    DropdownMenu(expanded = relationMenuExpanded, onDismissRequest = { relationMenuExpanded = false }) {
                                        listOf("Head", "Wife", "Son", "Daughter", "Father", "Mother", "Relative").forEach { r ->
                                            DropdownMenuItem(text = { Text(r) }, onClick = { relation = r; relationMenuExpanded = false })
                                        }
                                    }
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    var bloodMenuExpanded by remember { mutableStateOf(false) }
                                    OutlinedTextField(
                                        value = bloodGroup,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("രക്തഗ്രൂപ്പ് (Blood)") },
                                        trailingIcon = {
                                            IconButton(onClick = { bloodMenuExpanded = true }) {
                                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Blood Group")
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    DropdownMenu(expanded = bloodMenuExpanded, onDismissRequest = { bloodMenuExpanded = false }) {
                                        listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-").forEach { b ->
                                            DropdownMenuItem(text = { Text(b) }, onClick = { bloodGroup = b; bloodMenuExpanded = false })
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            OutlinedTextField(
                                value = education,
                                onValueChange = { education = it },
                                label = { Text("വിദ്യാഭ്യാസം (Education - മത / ഭൗതിക)") },
                                placeholder = { Text("Adharas, SSLC, PG, Degree...") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            OutlinedTextField(
                                value = employment,
                                onValueChange = { employment = it },
                                label = { Text("തൊഴിൽ (Employment status)") },
                                placeholder = { Text("Business, Job, NRI, Coolie, Student...") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            OutlinedTextField(
                                value = healthStatus,
                                onValueChange = { healthStatus = it },
                                label = { Text("ആരോഗ്യനില (Health Status)") },
                                placeholder = { Text("Healthy, Chronic Illness, Disabled...") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("സ്വന്തം ഫോൺ നമ്പർ (Personal Phone)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = isPravasi, onCheckedChange = { isPravasi = it })
                                    Text("പ്രവാസി (Pravasi / NRI)", fontSize = 12.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = isOrphan, onCheckedChange = { isOrphan = it })
                                    Text("യതീം (Orphan)", fontSize = 12.sp)
                                }
                            }
                        }
                        item {
                            OutlinedTextField(
                                value = remarks,
                                onValueChange = { remarks = it },
                                label = { Text("മറ്റു വിവരങ്ങൾ (Remarks)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (name.isBlank() || age.toIntOrNull() == null) return@Button
                            val finalMember = Member(
                                id = member?.id ?: java.util.UUID.randomUUID().toString(),
                                familyId = targetFamily.id,
                                name = name,
                                age = age.toIntOrNull() ?: 0,
                                gender = gender,
                                relation = relation,
                                education = education,
                                employment = employment,
                                financialCategory = targetFamily.category,
                                healthStatus = healthStatus,
                                maritalStatus = maritalStatus,
                                isPravasi = isPravasi,
                                bloodGroup = bloodGroup,
                                isOrphan = isOrphan,
                                phone = phone,
                                remarks = remarks
                            )
                            if (member == null) viewModel.insertMember(finalMember) else viewModel.updateMember(finalMember)
                            showAddMemberDialog = false
                            editingMember = null
                            selectedFamilyForMember = null
                        }
                    ) {
                        Text("അംഗത്തെ ചേർക്കുക")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showAddMemberDialog = false
                            editingMember = null
                            selectedFamilyForMember = null
                        }
                    ) {
                        Text("റദ്ദാക്കുക")
                    }
                }
            )
        }
    }
}

@Composable
fun FamilyItemCard(
    family: Family,
    members: List<Member>,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onAddMember: () -> Unit,
    onEditFamily: () -> Unit,
    onDeleteFamily: () -> Unit,
    onEditMember: (Member) -> Unit,
    onDeleteMember: (Member) -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = family.houseName,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        // Category Badge
                        val badgeColor = when (family.category) {
                            "A" -> Color(0xFF2D6A4F) // Rich green
                            "B" -> Color(0xFF006644) // Normal
                            "C" -> Color(0xFFD4A373) // Sand Gold
                            else -> Color(0xFFBA1A1A) // Red for support
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(badgeColor.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Class ${family.category}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor
                            )
                        }
                    }
                    Text(
                        text = "House No: ${family.houseNo} | Ward: ${family.wardNo}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                Row {
                    IconButton(onClick = onEditFamily) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Family", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDeleteFamily) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Family", tint = MaterialTheme.colorScheme.error)
                    }
                    IconButton(onClick = onToggleExpand) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand Members"
                        )
                    }
                }
            }

            // Contact / Dues preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📞 ${family.contactNo}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
                Text(
                    text = "മാസ വരിസംഖ്യ: ₹${family.monthlyContribution}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (family.remarks.isNotEmpty()) {
                Text(
                    text = "Remarks: ${family.remarks}",
                    fontSize = 11.sp,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            // Expandable Member section
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "കുടുംബാംഗങ്ങൾ (${members.size} പേർ)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Button(
                            onClick = onAddMember,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("അംഗത്തെ ചേർക്കുക", fontSize = 11.sp)
                        }
                    }

                    if (members.isEmpty()) {
                        Text(
                            text = "ഈ കുടുംബത്തിൽ അംഗങ്ങളെ ചേർത്തിട്ടില്ല. ചേർത്താൽ മാത്രമേ സർവേ അപൂർണ്ണത ഒഴിവാകൂ.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    } else {
                        members.forEach { m ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(6.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = m.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "(${m.relation})",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        if (m.isPravasi) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color(0xFFD4A373).copy(alpha = 0.2f))
                                                    .padding(horizontal = 4.dp)
                                            ) {
                                                Text("NRI", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD4A373))
                                            }
                                        }
                                        if (m.isOrphan) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color.Red.copy(alpha = 0.1f))
                                                    .padding(horizontal = 4.dp)
                                            ) {
                                                Text("Yateem", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                                            }
                                        }
                                    }
                                    Text(
                                        text = "${m.gender} | Age: ${m.age} | Blood: ${m.bloodGroup}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                    if (m.education.isNotEmpty() || m.employment.isNotEmpty()) {
                                        Text(
                                            text = "Edu: ${m.education} | Work: ${m.employment}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                    }
                                }

                                Row {
                                    IconButton(onClick = { onEditMember(m) }, modifier = Modifier.size(24.dp)) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Member", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { onDeleteMember(m) }, modifier = Modifier.size(24.dp)) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Member", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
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
