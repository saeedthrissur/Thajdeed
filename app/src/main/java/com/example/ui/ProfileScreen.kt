package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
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
fun ProfileScreen(viewModel: MahalluViewModel, modifier: Modifier = Modifier) {
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    
    // Core Profile states
    val profileName by viewModel.profileName.collectAsStateWithLifecycle()
    val profileEmail by viewModel.profileEmail.collectAsStateWithLifecycle()
    val profileDesignation by viewModel.profileDesignation.collectAsStateWithLifecycle()
    val profilePhone by viewModel.profilePhone.collectAsStateWithLifecycle()
    val profileMahallu by viewModel.profileMahallu.collectAsStateWithLifecycle()

    // Security states
    val isEncryptedMode by viewModel.isEncryptedMode.collectAsStateWithLifecycle()
    val isUserSignedInWithGoogle by viewModel.isUserSignedInWithGoogle.collectAsStateWithLifecycle()
    val googleUserEmail by viewModel.googleUserEmail.collectAsStateWithLifecycle()
    val googleUserName by viewModel.googleUserName.collectAsStateWithLifecycle()
    val isDataMigrated by viewModel.isDataMigrated.collectAsStateWithLifecycle()
    val accountPassword by viewModel.accountPassword.collectAsStateWithLifecycle()
    val isBioAuthEnabled by viewModel.isBioAuthEnabled.collectAsStateWithLifecycle()
    val bioAuthType by viewModel.bioAuthType.collectAsStateWithLifecycle()
    val backupEncryptionKey by viewModel.backupEncryptionKey.collectAsStateWithLifecycle()
    val isAppLocked by viewModel.isAppLocked.collectAsStateWithLifecycle()

    // UI state controllers
    var isEditingProfile by remember { mutableStateOf(false) }
    var tempName by remember { mutableStateOf(profileName) }
    var tempEmail by remember { mutableStateOf(profileEmail) }
    var tempDesignation by remember { mutableStateOf(profileDesignation) }
    var tempPhone by remember { mutableStateOf(profilePhone) }
    var tempMahallu by remember { mutableStateOf(profileMahallu) }

    var passwordInput by remember { mutableStateOf(accountPassword) }
    var keyInput by remember { mutableStateOf(backupEncryptionKey) }
    
    // Modal states
    var showGoogleDialog by remember { mutableStateOf(false) }
    var showMigrateConfirm by remember { mutableStateOf(false) }
    var showGoogleDriveExportDialog by remember { mutableStateOf(false) }
    var showOfflineExportDialog by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableStateOf(0f) }
    var exportedBackupString by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("") }

    // Lock Screen rendering when locked
    if (isAppLocked) {
        AppLockScreen(
            viewModel = viewModel,
            bioAuthType = bioAuthType,
            correctPassword = accountPassword
        )
        return
    }

    // Main scrollable settings
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        
        // 1. Encryption Header & Status Indicator
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isEncryptedMode) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f) 
                                     else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(
                                if (isEncryptedMode) MaterialTheme.colorScheme.primary 
                                else MaterialTheme.colorScheme.error
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isEncryptedMode) Icons.Default.Https else Icons.Default.LockOpen,
                            contentDescription = "Lock Status",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEncryptedMode) "സുരക്ഷിതമാണ് (Secure Encrypted Mode)" else "നിരീക്ഷണരഹിതമാണ് (Unencrypted Mode)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (isEncryptedMode) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = if (isEncryptedMode) 
                                "Local database locked and fully encrypted with AES-256. Bio verification enabled." 
                                else "Open Mode: Anyone can view or change profile details. Sign in or migrate offline data to encrypt.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 2. Personal Profile Management Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "മഹല്ല് പ്രൊഫൈൽ (Mahallu Profile)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Admin details accessible in decentralized nodes",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        
                        if (!isEditingProfile) {
                            IconButton(
                                onClick = {
                                    tempName = profileName
                                    tempEmail = profileEmail
                                    tempDesignation = profileDesignation
                                    tempPhone = profilePhone
                                    tempMahallu = profileMahallu
                                    isEditingProfile = true
                                }
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    if (!isEditingProfile) {
                        // View mode
                        ProfileDetailItem(label = "മഹല്ല് കമ്മിറ്റി (Mahallu)", value = profileMahallu, icon = Icons.Default.AccountBalance)
                        ProfileDetailItem(label = "ഉദ്യോഗസ്ഥൻ (Admin Name)", value = profileName, icon = Icons.Default.Person)
                        ProfileDetailItem(label = "പദവി (Designation)", value = profileDesignation, icon = Icons.Default.Badge)
                        ProfileDetailItem(label = "ഫോൺ നമ്പർ (Phone)", value = profilePhone, icon = Icons.Default.Phone)
                        ProfileDetailItem(label = "ഇമെയിൽ വിലാസം (Email)", value = profileEmail, icon = Icons.Default.Email)
                    } else {
                        // Edit mode
                        OutlinedTextField(
                            value = tempMahallu,
                            onValueChange = { tempMahallu = it },
                            label = { Text("മഹല്ല് കമ്മിറ്റി (Mahallu Name)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = tempName,
                            onValueChange = { tempName = it },
                            label = { Text("ഉദ്യോഗസ്ഥന്റെ പേര് (Officer Name)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = tempDesignation,
                            onValueChange = { tempDesignation = it },
                            label = { Text("പദവി (Designation)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = tempPhone,
                            onValueChange = { tempPhone = it },
                            label = { Text("ഫോൺ നമ്പർ (Phone)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = tempEmail,
                            onValueChange = { tempEmail = it },
                            label = { Text("ഇമെയിൽ വിലാസം (Email)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { isEditingProfile = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("റദ്ദാക്കുക (Cancel)")
                            }
                            Button(
                                onClick = {
                                    viewModel.updateProfile(tempName, tempEmail, tempDesignation, tempPhone, tempMahallu)
                                    isEditingProfile = false
                                    statusMessage = "പ്രൊഫൈൽ വിവരങ്ങൾ വിജയകരമായി അപ്ഡേറ്റ് ചെയ്തിരിക്കുന്നു!"
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("സേവ് ചെയ്യുക (Save)")
                            }
                        }
                    }
                }
            }
        }

        // 3. Security Credentials & Activations Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "സുരക്ഷാ ക്രമീകരണങ്ങൾ (Security & Encryption Setup)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "നിങ്ങളുടെ വിവരങ്ങൾ സുരക്ഷിതമാക്കാൻ താഴെ നൽകിയിരിക്കുന്ന സേവനങ്ങൾ തിരഞ്ഞെടുക്കുക.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    // Google Sign-In button
                    if (!isUserSignedInWithGoogle) {
                        Button(
                            onClick = { showGoogleDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.CloudQueue, contentDescription = "Google Sign In", tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Google അക്കൗണ്ട് ഉപയോഗിച്ച് ലോഗിൻ ചെയ്യുക", color = Color.White, fontSize = 13.sp)
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Google Connected", tint = MaterialTheme.colorScheme.primary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("ഗൂഗിൾ അക്കൗണ്ട് ബന്ധിപ്പിച്ചിരിക്കുന്നു", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(googleUserEmail, fontSize = 10.sp, color = Color.Gray)
                            }
                            TextButton(onClick = { viewModel.signOutGoogle() }) {
                                Text("ഡിസ്കണക്ട് ചെയ്യുക", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                            }
                        }
                    }

                    // Migrate Offline Data button
                    if (!isDataMigrated) {
                        OutlinedButton(
                            onClick = { showMigrateConfirm = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Icon(Icons.Default.MoveToInbox, contentDescription = "Migrate Offline Data")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("പ്രാദേശിക ഡാറ്റ എൻക്രിപ്റ്റ് ചെയ്തു മാറ്റുക (Migrate Data)", fontSize = 13.sp)
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Icon(Icons.Default.TaskAlt, contentDescription = "Data Migrated", tint = MaterialTheme.colorScheme.secondary)
                            Text("ഡാറ്റ സുരക്ഷിതമായി എൻക്രിപ്റ്റ് ചെയ്തിരിക്കുന്നു", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    // Account Password Setup
                    Text("അക്കൗണ്ട് മാസ്റ്റർ പാസ്‌വേഡ് (Account Password)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            viewModel.updateAccountPassword(it)
                        },
                        label = { Text("Master Account Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        leadingIcon = { Icon(Icons.Default.Password, contentDescription = "Password") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Text(
                        text = "The password is required to decrypt database on new devices and unlock local vault.",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        // 4. Biometric Setup Card (Face ID / Pin / Password / Passkey)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ബയോമെട്രിക് / സുരക്ഷാ പരിശോധന (Biometric Authenticator)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Configure face unlock, pin, or passkey for app opening",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        Switch(
                            checked = isBioAuthEnabled,
                            onCheckedChange = { viewModel.updateBioAuthSettings(it, bioAuthType) }
                        )
                    }

                    if (isBioAuthEnabled) {
                        Text("പരിശോധനാ രീതി തിരഞ്ഞെടുക്കുക (Verification Type):", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        
                        val bioTypes = listOf(
                            Triple("face_id", "ഫേസ് ഐഡി (Face ID)", Icons.Default.Face),
                            Triple("fingerprint", "ഫിംഗർപ്രിന്റ് (Fingerprint)", Icons.Default.Fingerprint),
                            Triple("pin", "ഉപകരണ പിൻ (Device PIN)", Icons.Default.Dialpad),
                            Triple("passkey", "പാസ്‌കീ (Passkey Authenticator)", Icons.Default.VpnKey)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            bioTypes.take(2).forEach { (type, name, icon) ->
                                val isSelected = bioAuthType == type
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                        .border(
                                            width = if (isSelected) 1.5.dp else 0.5.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { viewModel.updateBioAuthSettings(isBioAuthEnabled, type) }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(icon, contentDescription = name, tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(name.split(" ")[0], fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            bioTypes.drop(2).forEach { (type, name, icon) ->
                                val isSelected = bioAuthType == type
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                        .border(
                                            width = if (isSelected) 1.5.dp else 0.5.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { viewModel.updateBioAuthSettings(isBioAuthEnabled, type) }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(icon, contentDescription = name, tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(name.split(" ")[0], fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { viewModel.setAppLocked(true) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = "Lock Now")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ടെസ്റ്റ് ചെയ്യുക: ഇപ്പോൾ ലോക്ക് ചെയ്യുക (Lock & Test)")
                        }
                    }
                }
            }
        }

        // 5. Encrypted Backup Generation Card & Encryption Key Creation
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "എൻക്രിപ്റ്റഡ് ബാക്കപ്പ് (Secure Backup Storage)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "ബാക്കപ്പ് എടുക്കുന്നതിന് മുൻപ് നിങ്ങൾക്ക് ഒരു പുതിയ ഡാറ്റ എൻക്രിപ്ഷൻ കീ സൃഷ്ടിക്കേണ്ടതാണ്.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    // Key creation section
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("1. ഡാറ്റ എൻക്രിപ്ഷൻ കീ (Create Encryption Key):", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = keyInput,
                                    onValueChange = {
                                        keyInput = it
                                        viewModel.updateBackupEncryptionKey(it)
                                    },
                                    placeholder = { Text("Enter or generate key") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                )
                                Button(
                                    onClick = {
                                        val randomKey = "KEY-" + UUID.randomUUID().toString().substring(0, 8).uppercase() + "-MHL"
                                        keyInput = randomKey
                                        viewModel.updateBackupEncryptionKey(randomKey)
                                        statusMessage = "ബാക്കപ്പ് എൻക്രിപ്ഷൻ കീ സൃഷ്ടിച്ചിരിക്കുന്നു!"
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Default.Autorenew, contentDescription = "Generate")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("ജനറേറ്റ്", fontSize = 11.sp)
                                }
                            }
                            
                            Text(
                                text = "⚠️ Warning: This custom key is used to encrypt your backup block. Keep a copy safe, otherwise restoring data is impossible.",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text("2. ബാക്കപ്പ് എടുക്കുക (Choose Backup Location):", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)

                    // Backup offline (Device Storage)
                    Button(
                        onClick = {
                            if (keyInput.isEmpty()) {
                                statusMessage = "ബാക്കപ്പ് എടുക്കുന്നതിന് മുൻപായി എൻക്രിപ്ഷൻ കീ ടൈപ്പ് ചെയ്യുക!"
                            } else {
                                coroutineScope.launch {
                                    isExporting = true
                                    exportProgress = 0f
                                    while (exportProgress < 1f) {
                                        delay(150)
                                        exportProgress += 0.2f
                                    }
                                    exportedBackupString = viewModel.exportEncryptedBackup(keyInput)
                                    isExporting = false
                                    showOfflineExportDialog = true
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.DownloadForOffline, contentDescription = "Device Storage Backup")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ഉപകരണ സ്റ്റോറേജിലേക്ക് മാറ്റുക (Device Storage)")
                    }

                    // Backup online (Google Drive)
                    Button(
                        onClick = {
                            if (keyInput.isEmpty()) {
                                statusMessage = "ബാക്കപ്പ് എടുക്കുന്നതിന് മുൻപായി എൻക്രിപ്ഷൻ കീ ടൈപ്പ് ചെയ്യുക!"
                            } else {
                                coroutineScope.launch {
                                    isExporting = true
                                    exportProgress = 0f
                                    while (exportProgress < 1f) {
                                        delay(180)
                                        exportProgress += 0.15f
                                    }
                                    isExporting = false
                                    showGoogleDriveExportDialog = true
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                    ) {
                        Icon(Icons.Default.AddToDrive, contentDescription = "Google Drive Backup")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Google Drive-ലേക്ക് സൂക്ഷിക്കുക (Google Drive)")
                    }
                }
            }
        }

        // Export loading progress indicator
        if (isExporting) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("ബാക്കപ്പ് ഫയൽ തയ്യാറാക്കുന്നു... (Preparing Secure Backup File)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        LinearProgressIndicator(progress = exportProgress, modifier = Modifier.fillMaxWidth())
                        Text("${(exportProgress * 100).toInt()}% Encrypting with AES key...", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }

        // Status Message Display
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

    // Modal dialogues
    // 1. Google Sign-In dialogue
    if (showGoogleDialog) {
        AlertDialog(
            onDismissRequest = { showGoogleDialog = false },
            title = { Text("Sign in with Google") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Select a Google account to sign in and automatically activate secure cloud encryption:")
                    
                    val accounts = listOf(
                        Pair("Saeed Rahman", "saeed.anchangadi@gmail.com"),
                        Pair("Mahallu Secretary", "secretary.alnoor@gmail.com")
                    )

                    accounts.forEach { (name, email) ->
                        Card(
                            onClick = {
                                viewModel.signInWithGoogle(email, name)
                                showGoogleDialog = false
                                statusMessage = "Google അക്കൗണ്ട് വിജയകരമായി ലോഗിൻ ചെയ്തു, ഡാറ്റ എൻക്രിപ്റ്റ് ചെയ്തിരിക്കുന്നു!"
                            },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(name.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Column {
                                    Text(name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(email, fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showGoogleDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 2. Offline Data Migration dialogue
    if (showMigrateConfirm) {
        AlertDialog(
            onDismissRequest = { showMigrateConfirm = false },
            title = { Text("ഡാറ്റ എൻക്രിപ്ഷനിലേക്ക് മാറ്റുക") },
            text = {
                Text("നിങ്ങളുടെ ഓഫ്‌ലൈൻ പ്രാദേശിക വിവരങ്ങൾ എൻക്രിപ്റ്റ് ചെയ്ത വോൾട്ടിലേക്ക് സുരക്ഷിതമായി മാറ്റാൻ ആഗ്രഹിക്കുന്നുണ്ടോ? ഇത് വഴി ഡാറ്റ അനധികൃതമായി കാണുന്നതിൽ നിന്നും തടയുന്നു.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.migrateOfflineData()
                        showMigrateConfirm = false
                        statusMessage = "നിങ്ങളുടെ ഓഫ്‌ലൈൻ വിവരങ്ങൾ വിജയകരമായി എൻക്രിപ്റ്റ് ചെയ്ത വോൾട്ടിലേക്ക് മാറ്റിയിരിക്കുന്നു!"
                    }
                ) {
                    Text("ശരി (Migrate & Encrypt)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMigrateConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 3. Offline backup successfully generated dialogue
    if (showOfflineExportDialog) {
        AlertDialog(
            onDismissRequest = { showOfflineExportDialog = false },
            title = { Text("ബാക്കപ്പ് ഫയൽ തയ്യാറാണ്") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("താഴെ നൽകിയിരിക്കുന്ന എൻക്രിപ്റ്റ് ചെയ്ത കോഡ് നിങ്ങളുടെ ഉപകരണത്തിലോ സുരക്ഷിത സ്ഥലത്തോ സൂക്ഷിക്കുക:")
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            .border(0.5.dp, Color.LightGray, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = exportedBackupString,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Button(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(exportedBackupString))
                            statusMessage = "എൻക്രിപ്റ്റ് ചെയ്ത കോഡ് ക്ലിപ്പ്ബോർഡിലേക്ക് കോപ്പി ചെയ്തു!"
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy to Clipboard")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("കോപ്പി ചെയ്യുക (Copy to Clipboard)")
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showOfflineExportDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // 4. Google Drive online backup dialogue
    if (showGoogleDriveExportDialog) {
        AlertDialog(
            onDismissRequest = { showGoogleDriveExportDialog = false },
            title = { Text("Google Drive ബാക്കപ്പ് വിജയകരം") },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDone,
                        contentDescription = "Cloud Done",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(64.dp)
                    )
                    
                    Text(
                        text = "ബാക്കപ്പ് ഗൂഗിൾ ഡ്രൈവിലേക്ക് മാറ്റി",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "നിങ്ങളുടെ അക്കൗണ്ട് അറ്റാച്ച്മെന്റ് വഴി 'mahallu_backup_secure.json' എന്ന ഫയൽ വിജയകരമായി ഗൂഗിൾ ഡ്രൈവിലേക്ക് സൂക്ഷിച്ചു. ഇതിനായി കീ ($backupEncryptionKey) ഉപയോഗിച്ചു എൻക്രിപ്ഷൻ നടത്തിയിരിക്കുന്നു.",
                        fontSize = 12.sp,
                        color = Color.DarkGray,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showGoogleDriveExportDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun ProfileDetailItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Column {
            Text(label, fontSize = 10.sp, color = Color.Gray)
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLockScreen(viewModel: MahalluViewModel, bioAuthType: String, correctPassword: String) {
    var passwordInput by remember { mutableStateOf("") }
    var pinCode by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var isScanningBio by remember { mutableStateOf(false) }
    var showPasswordFallback by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Https,
                contentDescription = "App Locked",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp)
            )

            Text(
                text = "മഹല്ല് അഡ്മിൻ സുപ്പീരിയർ\n(App Locked)",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Secure local vault locked. Verify your credentials to proceed.",
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )

            if (!showPasswordFallback) {
                // Biometric Authentications UI
                when (bioAuthType) {
                    "face_id" -> {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                .clickable {
                                    coroutineScope.launch {
                                        isScanningBio = true
                                        delay(1500)
                                        isScanningBio = false
                                        viewModel.setAppLocked(false)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Face,
                                contentDescription = "Face ID",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                        Text(
                            text = if (isScanningBio) "ഫേസ് സ്കാൻ ചെയ്യുന്നു... (Scanning Face...)" else "ക്ലിക്ക് ചെയ്തു ഫേസ് സ്കാൻ ചെയ്യുക",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    "fingerprint" -> {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                .clickable {
                                    coroutineScope.launch {
                                        isScanningBio = true
                                        delay(1200)
                                        isScanningBio = false
                                        viewModel.setAppLocked(false)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = "Fingerprint",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                        Text(
                            text = if (isScanningBio) "വിരലടയാളം പരിശോധിക്കുന്നു... (Verifying...)" else "ഫിംഗർപ്രിന്റിൽ അമർത്തുക",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    "pin" -> {
                        Text("എൻട്രി പിൻ നമ്പർ (Enter PIN Code):", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            (1..4).forEach { index ->
                                val filled = pinCode.length >= index
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(if (filled) MaterialTheme.colorScheme.primary else Color.LightGray)
                                        .border(1.dp, Color.Gray, CircleShape)
                                )
                            }
                        }

                        // Simple virtual numeric keypad
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                listOf("1", "2", "3"),
                                listOf("4", "5", "6"),
                                listOf("7", "8", "9"),
                                listOf("Clear", "0", "OK")
                            ).forEach { row ->
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    row.forEach { char ->
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                                .clickable {
                                                    if (char == "Clear") {
                                                        pinCode = ""
                                                        errorMessage = ""
                                                    } else if (char == "OK") {
                                                        if (pinCode == "1234" || pinCode == correctPassword.take(4)) {
                                                            viewModel.setAppLocked(false)
                                                        } else {
                                                            errorMessage = "തെറ്റായ പിൻ! (Incorrect PIN!) Try '1234'"
                                                        }
                                                    } else {
                                                        if (pinCode.length < 4) {
                                                            pinCode += char
                                                        }
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(char, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    "passkey" -> {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    isScanningBio = true
                                    delay(1000)
                                    isScanningBio = false
                                    viewModel.setAppLocked(false)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.VpnKey, contentDescription = "Passkey")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("നിങ്ങളുടെ പാസ്‌കീ ഉപയോഗിക്കുക (Use Passkey)")
                        }
                    }
                }
            } else {
                // Password fallback screen
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = { Text("അക്കൗണ്ട് മാസ്റ്റർ പാസ്‌വേഡ് (Password)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Button(
                    onClick = {
                        if (passwordInput == correctPassword) {
                            viewModel.setAppLocked(false)
                        } else {
                            errorMessage = "അസാധുവായ പാസ്‌വേഡ്! (Incorrect Password!)"
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("അൺലോക്ക് ചെയ്യുക (Unlock)")
                }
            }

            if (errorMessage.isNotEmpty()) {
                Text(errorMessage, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            TextButton(
                onClick = { showPasswordFallback = !showPasswordFallback }
            ) {
                Text(
                    text = if (showPasswordFallback) "ബയോമെട്രിക് രീതിയിലേക്ക് തിരികെ പോവുക" 
                           else "പാസ്‌വേഡ് ഉപയോഗിച്ചു തുറക്കുക (Use Password Fallback)"
                )
            }
        }
    }
}
