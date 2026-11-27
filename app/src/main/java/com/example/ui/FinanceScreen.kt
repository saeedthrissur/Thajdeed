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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
    viewModel: MahalluViewModel,
    transactions: List<FinancialTransaction>,
    families: List<Family>
) {
    var selectedFinanceTab by remember { mutableStateOf(0) } // 0: Cash Book/Ledger, 1: Interest-free Banking, 2: Balance Sheet & Trial

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Tab Row for Finance modules
        TabRow(
            selectedTabIndex = selectedFinanceTab,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(selected = selectedFinanceTab == 0, onClick = { selectedFinanceTab = 0 }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp)) {
                    Text("വരവ് - ചിലവ്", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Cash Book", fontSize = 9.sp)
                }
            }
            Tab(selected = selectedFinanceTab == 1, onClick = { selectedFinanceTab = 1 }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp)) {
                    Text("പലിശ രഹിതം", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Welfare Bank", fontSize = 9.sp)
                }
            }
            Tab(selected = selectedFinanceTab == 2, onClick = { selectedFinanceTab = 2 }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp)) {
                    Text("ധനകാര്യ റിപ്പോർട്ട്", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Balance Sheet", fontSize = 9.sp)
                }
            }
        }

        when (selectedFinanceTab) {
            0 -> LedgerTab(viewModel, transactions, families)
            1 -> MicroBankingTab(viewModel, transactions, families)
            2 -> ReportsTab(transactions, families)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedgerTab(viewModel: MahalluViewModel, transactions: List<FinancialTransaction>, families: List<Family>) {
    var showAddTxDialog by remember { mutableStateOf(false) }

    // Computations
    val totalIncome = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val balance = totalIncome - totalExpense

    val rupeeFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("ദൈനംദിന കണക്ക് ബുക്ക്", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("General Ledger & Monthly Contribution", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }

        Button(onClick = { showAddTxDialog = true }, shape = RoundedCornerShape(8.dp)) {
            Icon(Icons.Default.Add, contentDescription = "Add Tx")
            Spacer(modifier = Modifier.width(4.dp))
            Text("കണക്ക് ചേർക്കുക")
        }
    }

    // Brief Stats Card
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("ആകെ വരവ് (Income)", fontSize = 11.sp)
                Text(rupeeFormat.format(totalIncome), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D6A4F))
            }
            Column {
                Text("ആകെ ചിലവ് (Expense)", fontSize = 11.sp)
                Text(rupeeFormat.format(totalExpense), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBA1A1A))
            }
            Column {
                Text("ബാക്കി നീക്കിയിരിപ്പ്", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(rupeeFormat.format(balance), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
    }

    if (transactions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("വരവ്-ചിലവ് വിവരങ്ങളൊന്നും ലഭ്യമല്ല", color = Color.Gray)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(transactions) { tx ->
                TransactionItemRow(tx, onDelete = { viewModel.deleteTransaction(tx) })
            }
        }
    }

    // Add Transaction Dialog
    if (showAddTxDialog) {
        var txType by remember { mutableStateOf("INCOME") } // INCOME, EXPENSE
        var category by remember { mutableStateOf("Monthly Contribution") }
        var amountStr by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var selectedFamilyId by remember { mutableStateOf("") }

        val categoriesList = if (txType == "INCOME") {
            listOf("Monthly Contribution", "Donation", "Waqf Rent", "Madrasa Fee", "Masjid Maintenance", "Interest-Free Deposit", "Other")
        } else {
            listOf("Salary", "Masjid Maintenance", "Electricity Bill", "Charity / Medical aid", "Interest-Free Loan", "Program Exp", "Other")
        }

        AlertDialog(
            onDismissRequest = { showAddTxDialog = false },
            title = { Text("പുതിയ വരവ്/ചിലവ് രേഖപ്പെടുത്തുക") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text("ഇനം (Type) *", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            FilterChip(
                                selected = txType == "INCOME",
                                onClick = { txType = "INCOME"; category = "Monthly Contribution" },
                                label = { Text("വരവ് (INCOME)") }
                            )
                            FilterChip(
                                selected = txType == "EXPENSE",
                                onClick = { txType = "EXPENSE"; category = "Salary" },
                                label = { Text("ചിലവ് (EXPENSE)") }
                            )
                        }
                    }

                    item {
                        Text("വിഭാഗം (Category) *", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        var catExpanded by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = { catExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                                Text(category)
                            }
                            DropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                                categoriesList.forEach { cat ->
                                    DropdownMenuItem(text = { Text(cat) }, onClick = { category = cat; catExpanded = false })
                                }
                            }
                        }
                    }

                    if (category == "Monthly Contribution") {
                        item {
                            Text("കുടുംബം തിരഞ്ഞെടുക്കുക (Select Family)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            var famExpanded by remember { mutableStateOf(false) }
                            Box(modifier = Modifier.fillMaxWidth()) {
                                val currentFam = families.firstOrNull { it.id == selectedFamilyId }
                                OutlinedButton(onClick = { famExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text(currentFam?.houseName ?: "തിരഞ്ഞെടുക്കുക")
                                }
                                DropdownMenu(expanded = famExpanded, onDismissRequest = { famExpanded = false }) {
                                    families.forEach { f ->
                                        DropdownMenuItem(
                                            text = { Text("${f.houseName} (Ward: ${f.wardNo})") },
                                            onClick = {
                                                selectedFamilyId = f.id
                                                amountStr = f.monthlyContribution.toString()
                                                description = "Monthly subscription of ${f.houseName}"
                                                famExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = amountStr,
                            onValueChange = { amountStr = it },
                            label = { Text("തുക (Amount - ₹) *") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("വിവരണം (Description) *") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountStr.toDoubleOrNull() ?: return@Button
                        if (description.isBlank()) return@Button
                        val finalTx = FinancialTransaction(
                            type = txType,
                            category = category,
                            amount = amt,
                            description = description,
                            referenceId = selectedFamilyId,
                            interestFreeStatus = "NONE"
                        )
                        viewModel.insertTransaction(finalTx)
                        showAddTxDialog = false
                    }
                ) {
                    Text("രേഖപ്പെടുത്തുക")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTxDialog = false }) {
                    Text("റദ്ദാക്കുക")
                }
            }
        )
    }
}

@Composable
fun TransactionItemRow(tx: FinancialTransaction, onDelete: () -> Unit) {
    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(tx.date))
    val isIncome = tx.type == "INCOME"

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isIncome) Color(0xFF2D6A4F).copy(alpha = 0.15f) else Color(0xFFBA1A1A).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isIncome) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                    contentDescription = tx.type,
                    tint = if (isIncome) Color(0xFF2D6A4F) else Color(0xFFBA1A1A)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(text = tx.description, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(text = tx.category, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Text(text = dateStr, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
            }

            Text(
                text = if (isIncome) "+ ₹${tx.amount}" else "- ₹${tx.amount}",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (isIncome) Color(0xFF2D6A4F) else Color(0xFFBA1A1A)
            )

            IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MicroBankingTab(viewModel: MahalluViewModel, transactions: List<FinancialTransaction>, families: List<Family>) {
    var showBankingDialog by remember { mutableStateOf(false) }

    // Banking computations
    val totalDeposits = transactions.filter { it.interestFreeStatus == "DEPOSIT" }.sumOf { it.amount }
    val totalLoansIssued = transactions.filter { it.interestFreeStatus == "LOAN_ISSUED" }.sumOf { it.amount }
    val totalLoansRepaid = transactions.filter { it.interestFreeStatus == "LOAN_REPAID" }.sumOf { it.amount }
    val availableReserve = totalDeposits - totalLoansIssued + totalLoansRepaid

    val rupeeFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("പലിശരഹിത ബാങ്കിങ് (നിധി)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Interest-Free Micro-Welfare Community Fund", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }

        Button(onClick = { showBankingDialog = true }, shape = RoundedCornerShape(8.dp)) {
            Icon(Icons.Default.VolunteerActivism, contentDescription = "Welfare")
            Spacer(modifier = Modifier.width(4.dp))
            Text("നിധിയിലേക്ക് ചേർക്കുക")
        }
    }

    // Micro Banking reserves panel
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("പലിശരഹിത അയൽക്കൂട്ട നിധി നിലവാരം (Welfare Bank Ledger)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("ആകെ നിക്ഷേപം (Deposits)", fontSize = 11.sp)
                    Text(rupeeFormat.format(totalDeposits), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("വിതരണം ചെയ്ത വായ്പ (Loans)", fontSize = 11.sp)
                    Text(rupeeFormat.format(totalLoansIssued), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("തിരിച്ചടവ് (Repaid)", fontSize = 11.sp)
                    Text(rupeeFormat.format(totalLoansRepaid), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("നിലവിലെ നീക്കിയിരിപ്പ് ഫണ്ട് (Available Fund)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(rupeeFormat.format(availableReserve), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
            }
        }
    }

    val bankingTransactions = transactions.filter { it.interestFreeStatus != "NONE" }

    if (bankingTransactions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("നിധിയിലെ ഇടപാടുകൾ ശൂന്യമാണ്", color = Color.Gray)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(bankingTransactions) { tx ->
                Card(
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val color = when (tx.interestFreeStatus) {
                            "DEPOSIT" -> Color(0xFF2D6A4F)
                            "LOAN_ISSUED" -> Color(0xFFBA1A1A)
                            else -> Color(0xFFD4A373)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(color.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(tx.interestFreeStatus, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.description, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(tx.date)),
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }

                        Text(
                            text = "₹${tx.amount}",
                            fontWeight = FontWeight.Bold,
                            color = if (tx.interestFreeStatus == "LOAN_ISSUED") Color(0xFFBA1A1A) else Color(0xFF2D6A4F)
                        )

                        IconButton(onClick = { viewModel.deleteTransaction(tx) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.LightGray)
                        }
                    }
                }
            }
        }
    }

    // Add Welfare Bank Dialog
    if (showBankingDialog) {
        var mode by remember { mutableStateOf("DEPOSIT") } // DEPOSIT, LOAN_ISSUED, LOAN_REPAID
        var amountStr by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var selectedFamilyId by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showBankingDialog = false },
            title = { Text("പലിശരഹിത ഫണ്ട് ഇടപാട്") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text("ഇടപാട് തരം തിരഞ്ഞെടുക്കുക (Welfare Transaction Type) *", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(selected = mode == "DEPOSIT", onClick = { mode = "DEPOSIT" }, label = { Text("നിക്ഷേപം", fontSize = 10.sp) })
                            FilterChip(selected = mode == "LOAN_ISSUED", onClick = { mode = "LOAN_ISSUED" }, label = { Text("വായ്പ നൽകൽ", fontSize = 10.sp) })
                            FilterChip(selected = mode == "LOAN_REPAID", onClick = { mode = "LOAN_REPAID" }, label = { Text("തിരിച്ചടവ്", fontSize = 10.sp) })
                        }
                    }

                    item {
                        Text("ബന്ധപ്പെട്ട കുടുംബം (Associated Family) *", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        var famExpanded by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            val currentFam = families.firstOrNull { it.id == selectedFamilyId }
                            OutlinedButton(onClick = { famExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                                Text(currentFam?.houseName ?: "കുടുംബത്തെ തിരഞ്ഞെടുക്കുക")
                            }
                            DropdownMenu(expanded = famExpanded, onDismissRequest = { famExpanded = false }) {
                                families.forEach { f ->
                                        DropdownMenuItem(
                                            text = { Text(f.houseName) },
                                            onClick = {
                                                selectedFamilyId = f.id
                                                description = when (mode) {
                                                    "DEPOSIT" -> "Interest-free security deposit by ${f.houseName}"
                                                    "LOAN_ISSUED" -> "Interest-free medical/education loan issued to ${f.houseName}"
                                                    else -> "Loan recovery/repayment from ${f.houseName}"
                                                }
                                                famExpanded = false
                                            }
                                        )
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = amountStr,
                            onValueChange = { amountStr = it },
                            label = { Text("തുക (Amount - ₹) *") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("വിവരണം (Description) *") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountStr.toDoubleOrNull() ?: return@Button
                        if (description.isBlank()) return@Button
                        val isExp = mode == "LOAN_ISSUED"
                        val tx = FinancialTransaction(
                            type = if (isExp) "EXPENSE" else "INCOME",
                            category = when (mode) {
                                "DEPOSIT" -> "Interest-Free Deposit"
                                "LOAN_ISSUED" -> "Interest-Free Loan"
                                else -> "Interest-Free Loan Repayment"
                            },
                            amount = amt,
                            description = description,
                            referenceId = selectedFamilyId,
                            interestFreeStatus = mode
                        )
                        viewModel.insertTransaction(tx)
                        showBankingDialog = false
                    }
                ) {
                    Text("രേഖപ്പെടുത്തുക")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBankingDialog = false }) {
                    Text("റദ്ദാക്കുക")
                }
            }
        )
    }
}

@Composable
fun ReportsTab(transactions: List<FinancialTransaction>, families: List<Family>) {
    val rupeeFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    // Calculations by categories
    val categoryTotals = transactions.groupBy { it.category }.mapValues { entry ->
        val total = entry.value.sumOf { it.amount }
        total
    }

    val totalIncome = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val cashOnHand = totalIncome - totalExpense

    // Micro banking summary for Balance Sheet
    val activeLoans = transactions.filter { it.interestFreeStatus == "LOAN_ISSUED" }.sumOf { it.amount } -
            transactions.filter { it.interestFreeStatus == "LOAN_REPAID" }.sumOf { it.amount }
    val activeDeposits = transactions.filter { it.interestFreeStatus == "DEPOSIT" }.sumOf { it.amount }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text(
                text = "ധനകാര്യ സ്റ്റേറ്റ്മെന്റുകൾ (Bilingual Reports)",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // 1. Trial Balance (ട്രയൽ ബാലൻസ്)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1. ട്രയൽ ബാലൻസ് (Trial Balance)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    HorizontalDivider()

                    // Categories table
                    listOf(
                        "Monthly Contribution" to "മാസ വരിസംഖ്യ",
                        "Donation" to "സംഭാവനകൾ",
                        "Waqf Rent" to "വഖഫ് വാടക",
                        "Madrasa Fee" to "മദ്രസ ഫീസ്",
                        "Salary" to "ശമ്പള ചിലവുകൾ",
                        "Masjid Maintenance" to "പള്ളി പരിപാലനം",
                        "Charity / Medical aid" to "ചാരിറ്റി സഹായം",
                        "Interest-Free Deposit" to "പലിശരഹിത നിക്ഷേപം",
                        "Interest-Free Loan" to "പലിശരഹിത വായ്പ"
                    ).forEach { (catKey, malName) ->
                        val amt = categoryTotals[catKey] ?: 0.0
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(catKey, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(malName, fontSize = 10.sp, color = Color.Gray)
                            }
                            Text(rupeeFormat.format(amt), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }

        // 2. Balance Sheet (മസ്ജിദ് അസറ്റ് & ബാലൻസ് ഷീറ്റ്)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("2. മസ്ജിദ് ബാലൻസ് ഷീറ്റ് (Masjid Balance Sheet)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
                    HorizontalDivider()

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Assets (സ്വത്തുക്കൾ)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("അസറ്റുകൾ (Assets)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF2D6A4F))
                            HorizontalDivider()

                            // Cash on Hand
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("കൈവശമുള്ള പണം (Cash)", fontSize = 11.sp)
                            }
                            Text(rupeeFormat.format(cashOnHand), fontSize = 13.sp, fontWeight = FontWeight.Bold)

                            // Active micro loans (receivable asset)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("പലിശരഹിത വായ്പ കുടിശ്ശിക", fontSize = 11.sp)
                            }
                            Text(rupeeFormat.format(activeLoans), fontSize = 13.sp, fontWeight = FontWeight.Bold)

                            // Waqf assets estimate representation
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("വഖഫ് ഷോപ്പിംഗ് ബ്ലോക്ക്", fontSize = 11.sp)
                            }
                            Text("₹12,00,000 (വഖഫ്)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        }

                        // Liabilities (ബാധ്യതകൾ)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("ബാധ്യതകൾ (Liabilities)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFBA1A1A))
                            HorizontalDivider()

                            // Micro deposits
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("തിരിച്ചു നൽകാനുള്ള നിക്ഷേപങ്ങൾ", fontSize = 11.sp)
                            }
                            Text(rupeeFormat.format(activeDeposits), fontSize = 13.sp, fontWeight = FontWeight.Bold)

                            // General Reserve
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("പൊതു റിസർവ് (Reserve)", fontSize = 11.sp)
                            }
                            Text(rupeeFormat.format(cashOnHand - activeDeposits), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
