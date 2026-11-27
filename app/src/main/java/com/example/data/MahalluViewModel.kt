package com.example.data

import android.app.Application
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class MahalluViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = MahalluDatabase.getDatabase(application).mahalluDao()

    // Moshi for JSON backup/restore
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    // Master flows
    val families: StateFlow<List<Family>> = dao.getAllFamilies()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val members: StateFlow<List<Member>> = dao.getAllMembers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val registryRecords: StateFlow<List<RegistryRecord>> = dao.getAllRegistryRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val financialTransactions: StateFlow<List<FinancialTransaction>> = dao.getAllFinancialTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val meetingRecords: StateFlow<List<MeetingRecord>> = dao.getAllMeetingRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Encryption States
    private val _encryptionPassword = MutableStateFlow("mahallu123")
    val encryptionPassword: StateFlow<String> = _encryptionPassword.asStateFlow()

    fun updateEncryptionPassword(password: String) {
        _encryptionPassword.value = password
    }

    // App Preferences (Theme, Color, Logo Settings, Profile, and Encryption)
    private val prefs = application.getSharedPreferences("mahallu_settings", android.content.Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(prefs.getString("theme_mode", "device") ?: "device")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _primaryColorHex = MutableStateFlow(prefs.getString("primary_color_hex", "#006644") ?: "#006644")
    val primaryColorHex: StateFlow<String> = _primaryColorHex.asStateFlow()

    private val _secondaryColorHex = MutableStateFlow(prefs.getString("secondary_color_hex", "#D4A373") ?: "#D4A373")
    val secondaryColorHex: StateFlow<String> = _secondaryColorHex.asStateFlow()

    private val _logoEmoji = MutableStateFlow(prefs.getString("logo_emoji", "🕌") ?: "🕌")
    val logoEmoji: StateFlow<String> = _logoEmoji.asStateFlow()

    private val _logoUri = MutableStateFlow(prefs.getString("logo_uri", "") ?: "")
    val logoUri: StateFlow<String> = _logoUri.asStateFlow()

    // Profile preferences
    private val _profileName = MutableStateFlow(prefs.getString("profile_name", "Saeed Rahman") ?: "Saeed Rahman")
    val profileName: StateFlow<String> = _profileName.asStateFlow()

    private val _profileEmail = MutableStateFlow(prefs.getString("profile_email", "saeed.anchangadi@gmail.com") ?: "saeed.anchangadi@gmail.com")
    val profileEmail: StateFlow<String> = _profileEmail.asStateFlow()

    private val _profileDesignation = MutableStateFlow(prefs.getString("profile_designation", "General Secretary") ?: "General Secretary")
    val profileDesignation: StateFlow<String> = _profileDesignation.asStateFlow()

    private val _profilePhone = MutableStateFlow(prefs.getString("profile_phone", "+91 9876543210") ?: "+91 9876543210")
    val profilePhone: StateFlow<String> = _profilePhone.asStateFlow()

    private val _profileMahallu = MutableStateFlow(prefs.getString("profile_mahallu", "Al-Noor Mahallu Jama'ath") ?: "Al-Noor Mahallu Jama'ath")
    val profileMahallu: StateFlow<String> = _profileMahallu.asStateFlow()

    // Encryption & Sign-In status preferences
    private val _isEncryptedMode = MutableStateFlow(prefs.getBoolean("is_encrypted_mode", false))
    val isEncryptedMode: StateFlow<Boolean> = _isEncryptedMode.asStateFlow()

    private val _isUserSignedInWithGoogle = MutableStateFlow(prefs.getBoolean("is_user_signed_in_with_google", false))
    val isUserSignedInWithGoogle: StateFlow<Boolean> = _isUserSignedInWithGoogle.asStateFlow()

    private val _googleUserEmail = MutableStateFlow(prefs.getString("google_user_email", "") ?: "")
    val googleUserEmail: StateFlow<String> = _googleUserEmail.asStateFlow()

    private val _googleUserName = MutableStateFlow(prefs.getString("google_user_name", "") ?: "")
    val googleUserName: StateFlow<String> = _googleUserName.asStateFlow()

    private val _isDataMigrated = MutableStateFlow(prefs.getBoolean("is_data_migrated", false))
    val isDataMigrated: StateFlow<Boolean> = _isDataMigrated.asStateFlow()

    private val _accountPassword = MutableStateFlow(prefs.getString("account_password", "mahallu123") ?: "mahallu123")
    val accountPassword: StateFlow<String> = _accountPassword.asStateFlow()

    private val _isBioAuthEnabled = MutableStateFlow(prefs.getBoolean("is_bio_auth_enabled", false))
    val isBioAuthEnabled: StateFlow<Boolean> = _isBioAuthEnabled.asStateFlow()

    private val _bioAuthType = MutableStateFlow(prefs.getString("bio_auth_type", "pin") ?: "pin")
    val bioAuthType: StateFlow<String> = _bioAuthType.asStateFlow()

    private val _backupEncryptionKey = MutableStateFlow(prefs.getString("backup_encryption_key", "SECURE-KEY-89FA37") ?: "SECURE-KEY-89FA37")
    val backupEncryptionKey: StateFlow<String> = _backupEncryptionKey.asStateFlow()

    // Guest Mode State
    private val _isGuestMode = MutableStateFlow(prefs.getBoolean("is_guest_mode", false))
    val isGuestMode: StateFlow<Boolean> = _isGuestMode.asStateFlow()

    // Live state flow for lock status (not persisted so user is queried when app launches in encrypted mode)
    private val _isAppLocked = MutableStateFlow(prefs.getBoolean("is_encrypted_mode", false))
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()

    fun updateGuestMode(enabled: Boolean) {
        prefs.edit().putBoolean("is_guest_mode", enabled).apply()
        _isGuestMode.value = enabled
        // If guest mode is turned on, seed sample data if the DB is empty so they have something to explore
        if (enabled && (families.value.isEmpty() || members.value.isEmpty())) {
            seedSampleData()
        }
    }

    fun updateThemeMode(mode: String) {
        prefs.edit().putString("theme_mode", mode).apply()
        _themeMode.value = mode
    }

    fun updatePrimaryColorHex(hex: String) {
        prefs.edit().putString("primary_color_hex", hex).apply()
        _primaryColorHex.value = hex
    }

    fun updateSecondaryColorHex(hex: String) {
        prefs.edit().putString("secondary_color_hex", hex).apply()
        _secondaryColorHex.value = hex
    }

    fun updateLogoEmoji(emoji: String) {
        prefs.edit().putString("logo_emoji", emoji).apply()
        _logoEmoji.value = emoji
        // Clear Logo URI if emoji is chosen
        prefs.edit().putString("logo_uri", "").apply()
        _logoUri.value = ""
    }

    fun updateLogoUri(uri: String) {
        prefs.edit().putString("logo_uri", uri).apply()
        _logoUri.value = uri
        // Clear Emoji if custom URI is chosen
        prefs.edit().putString("logo_emoji", "").apply()
        _logoEmoji.value = ""
    }

    // Profile updates
    fun updateProfile(name: String, email: String, designation: String, phone: String, mahallu: String) {
        prefs.edit()
            .putString("profile_name", name)
            .putString("profile_email", email)
            .putString("profile_designation", designation)
            .putString("profile_phone", phone)
            .putString("profile_mahallu", mahallu)
            .apply()
        _profileName.value = name
        _profileEmail.value = email
        _profileDesignation.value = designation
        _profilePhone.value = phone
        _profileMahallu.value = mahallu
    }

    // Encryption & auth updates
    fun setEncryptedMode(enabled: Boolean) {
        prefs.edit().putBoolean("is_encrypted_mode", enabled).apply()
        _isEncryptedMode.value = enabled
        if (enabled) {
            _isAppLocked.value = true
        } else {
            _isAppLocked.value = false
        }
    }

    fun setAppLocked(locked: Boolean) {
        _isAppLocked.value = locked
    }

    fun signInWithGoogle(email: String, name: String) {
        prefs.edit()
            .putBoolean("is_user_signed_in_with_google", true)
            .putString("google_user_email", email)
            .putString("google_user_name", name)
            .putBoolean("is_encrypted_mode", true) // Sign in automatically enables encrypted mode!
            .apply()
        _isUserSignedInWithGoogle.value = true
        _googleUserEmail.value = email
        _googleUserName.value = name
        _isEncryptedMode.value = true
        _isAppLocked.value = true
        
        // Also update the profile info to match Google info
        updateProfile(
            name = name,
            email = email,
            designation = _profileDesignation.value,
            phone = _profilePhone.value,
            mahallu = _profileMahallu.value
        )
    }

    fun signOutGoogle() {
        prefs.edit()
            .putBoolean("is_user_signed_in_with_google", false)
            .putString("google_user_email", "")
            .putString("google_user_name", "")
            .apply()
        _isUserSignedInWithGoogle.value = false
        _googleUserEmail.value = ""
        _googleUserName.value = ""
    }

    fun migrateOfflineData() {
        prefs.edit()
            .putBoolean("is_data_migrated", true)
            .putBoolean("is_encrypted_mode", true) // Migrating data automatically enables encrypted mode!
            .apply()
        _isDataMigrated.value = true
        _isEncryptedMode.value = true
        _isAppLocked.value = true
    }

    fun updateAccountPassword(password: String) {
        prefs.edit().putString("account_password", password).apply()
        _accountPassword.value = password
    }

    fun updateBioAuthSettings(enabled: Boolean, type: String) {
        prefs.edit()
            .putBoolean("is_bio_auth_enabled", enabled)
            .putString("bio_auth_type", type)
            .apply()
        _isBioAuthEnabled.value = enabled
        _bioAuthType.value = type
    }

    fun updateBackupEncryptionKey(key: String) {
        prefs.edit().putString("backup_encryption_key", key).apply()
        _backupEncryptionKey.value = key
    }

    // Database Actions
    fun insertFamily(family: Family) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertFamily(family)
        }
    }

    fun updateFamily(family: Family) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateFamily(family)
        }
    }

    fun deleteFamily(family: Family) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteFamily(family)
        }
    }

    fun insertMember(member: Member) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertMember(member)
        }
    }

    fun updateMember(member: Member) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateMember(member)
        }
    }

    fun deleteMember(member: Member) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteMember(member)
        }
    }

    fun insertRegistryRecord(record: RegistryRecord) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertRegistryRecord(record)
        }
    }

    fun updateRegistryRecord(record: RegistryRecord) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateRegistryRecord(record)
        }
    }

    fun deleteRegistryRecord(record: RegistryRecord) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteRegistryRecord(record)
        }
    }

    fun insertTransaction(transaction: FinancialTransaction) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertFinancialTransaction(transaction)
        }
    }

    fun updateTransaction(transaction: FinancialTransaction) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertFinancialTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: FinancialTransaction) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteFinancialTransaction(transaction)
        }
    }

    fun insertMeetingRecord(record: MeetingRecord) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertMeetingRecord(record)
        }
    }

    fun updateMeetingRecord(record: MeetingRecord) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateMeetingRecord(record)
        }
    }

    fun deleteMeetingRecord(record: MeetingRecord) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteMeetingRecord(record)
        }
    }

    // Backup & Decentralized Export (Encrypted JSON)
    suspend fun exportEncryptedBackup(password: String): String = withContext(Dispatchers.IO) {
        val rootObj = JSONObject()

        // Gather data
        val familiesList = families.value
        val membersList = members.value
        val registryList = registryRecords.value
        val transactionsList = financialTransactions.value
        val meetingsList = meetingRecords.value

        // Convert Lists to JSON arrays manually to make sure compatibility is robust
        val familiesArr = JSONArray()
        familiesList.forEach {
            familiesArr.put(JSONObject().apply {
                put("id", it.id)
                put("houseName", it.houseName)
                put("houseNo", it.houseNo)
                put("wardNo", it.wardNo)
                put("contactNo", it.contactNo)
                put("category", it.category)
                put("monthlyContribution", it.monthlyContribution)
                put("remarks", it.remarks)
            })
        }
        rootObj.put("families", familiesArr)

        val membersArr = JSONArray()
        membersList.forEach {
            membersArr.put(JSONObject().apply {
                put("id", it.id)
                put("familyId", it.familyId)
                put("name", it.name)
                put("age", it.age)
                put("gender", it.gender)
                put("relation", it.relation)
                put("education", it.education)
                put("employment", it.employment)
                put("financialCategory", it.financialCategory)
                put("healthStatus", it.healthStatus)
                put("maritalStatus", it.maritalStatus)
                put("isPravasi", it.isPravasi)
                put("bloodGroup", it.bloodGroup)
                put("isOrphan", it.isOrphan)
                put("phone", it.phone)
                put("remarks", it.remarks)
            })
        }
        rootObj.put("members", membersArr)

        val registryArr = JSONArray()
        registryList.forEach {
            registryArr.put(JSONObject().apply {
                put("id", it.id)
                put("type", it.type)
                put("date", it.date)
                put("primaryName", it.primaryName)
                put("secondaryName", it.secondaryName)
                put("details", it.details)
                put("amount", it.amount)
                put("status", it.status)
                put("remarks", it.remarks)
            })
        }
        rootObj.put("registries", registryArr)

        val transactionsArr = JSONArray()
        transactionsList.forEach {
            transactionsArr.put(JSONObject().apply {
                put("id", it.id)
                put("type", it.type)
                put("category", it.category)
                put("amount", it.amount)
                put("date", it.date)
                put("description", it.description)
                put("referenceId", it.referenceId)
                put("interestFreeStatus", it.interestFreeStatus)
            })
        }
        rootObj.put("transactions", transactionsArr)

        val meetingsArr = JSONArray()
        meetingsList.forEach {
            meetingsArr.put(JSONObject().apply {
                put("id", it.id)
                put("title", it.title)
                put("date", it.date)
                put("category", it.category)
                put("agenda", it.agenda)
                put("attendanceCount", it.attendanceCount)
                put("reportSummary", it.reportSummary)
                put("decisions", it.decisions)
            })
        }
        rootObj.put("meetings", meetingsArr)

        val jsonStr = rootObj.toString()
        EncryptionUtils.encrypt(jsonStr, password)
    }

    // Decentralized Import (Decrypted JSON)
    suspend fun importEncryptedBackup(encryptedStr: String, password: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val decryptedJson = EncryptionUtils.decrypt(encryptedStr.trim(), password)
            val rootObj = JSONObject(decryptedJson)

            // Import Families
            val familiesArr = rootObj.optJSONArray("families")
            if (familiesArr != null) {
                for (i in 0 until familiesArr.length()) {
                    val obj = familiesArr.getJSONObject(i)
                    val family = Family(
                        id = obj.getString("id"),
                        houseName = obj.getString("houseName"),
                        houseNo = obj.optString("houseNo", ""),
                        wardNo = obj.optString("wardNo", ""),
                        contactNo = obj.optString("contactNo", ""),
                        category = obj.optString("category", "B"),
                        monthlyContribution = obj.optDouble("monthlyContribution", 0.0),
                        remarks = obj.optString("remarks", "")
                    )
                    dao.insertFamily(family)
                }
            }

            // Import Members
            val membersArr = rootObj.optJSONArray("members")
            if (membersArr != null) {
                for (i in 0 until membersArr.length()) {
                    val obj = membersArr.getJSONObject(i)
                    val member = Member(
                        id = obj.getString("id"),
                        familyId = obj.getString("familyId"),
                        name = obj.getString("name"),
                        age = obj.getInt("age"),
                        gender = obj.getString("gender"),
                        relation = obj.getString("relation"),
                        education = obj.optString("education", ""),
                        employment = obj.optString("employment", ""),
                        financialCategory = obj.optString("financialCategory", "B"),
                        healthStatus = obj.optString("healthStatus", "Healthy"),
                        maritalStatus = obj.optString("maritalStatus", "Single"),
                        isPravasi = obj.optBoolean("isPravasi", false),
                        bloodGroup = obj.optString("bloodGroup", "O+"),
                        isOrphan = obj.optBoolean("isOrphan", false),
                        phone = obj.optString("phone", ""),
                        remarks = obj.optString("remarks", "")
                    )
                    dao.insertMember(member)
                }
            }

            // Import Registries
            val registryArr = rootObj.optJSONArray("registries")
            if (registryArr != null) {
                for (i in 0 until registryArr.length()) {
                    val obj = registryArr.getJSONObject(i)
                    val record = RegistryRecord(
                        id = obj.getString("id"),
                        type = obj.getString("type"),
                        date = obj.getLong("date"),
                        primaryName = obj.getString("primaryName"),
                        secondaryName = obj.optString("secondaryName", ""),
                        details = obj.getString("details"),
                        amount = obj.optDouble("amount", 0.0),
                        status = obj.optString("status", "Active"),
                        remarks = obj.optString("remarks", "")
                    )
                    dao.insertRegistryRecord(record)
                }
            }

            // Import Transactions
            val transactionsArr = rootObj.optJSONArray("transactions")
            if (transactionsArr != null) {
                for (i in 0 until transactionsArr.length()) {
                    val obj = transactionsArr.getJSONObject(i)
                    val trans = FinancialTransaction(
                        id = obj.getString("id"),
                        type = obj.getString("type"),
                        category = obj.getString("category"),
                        amount = obj.getDouble("amount"),
                        date = obj.getLong("date"),
                        description = obj.getString("description"),
                        referenceId = obj.optString("referenceId", ""),
                        interestFreeStatus = obj.optString("interestFreeStatus", "NONE")
                    )
                    dao.insertFinancialTransaction(trans)
                }
            }

            // Import Meetings
            val meetingsArr = rootObj.optJSONArray("meetings")
            if (meetingsArr != null) {
                for (i in 0 until meetingsArr.length()) {
                    val obj = meetingsArr.getJSONObject(i)
                    val meet = MeetingRecord(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        date = obj.getLong("date"),
                        category = obj.getString("category"),
                        agenda = obj.getString("agenda"),
                        attendanceCount = obj.optInt("attendanceCount", 0),
                        reportSummary = obj.getString("reportSummary"),
                        decisions = obj.optString("decisions", "")
                    )
                    dao.insertMeetingRecord(meet)
                }
            }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // Seed Dummy/Sample Data for easy initial use
    fun seedSampleData() {
        viewModelScope.launch(Dispatchers.IO) {
            // Families
            val f1 = Family(id = "fam_1", houseName = "Anchangadi House", houseNo = "12/45", wardNo = "Ward 4", contactNo = "+919876543210", category = "B", monthlyContribution = 250.0, remarks = "Pravasi Family")
            val f2 = Family(id = "fam_2", houseName = "Melethil House", houseNo = "12/48", wardNo = "Ward 4", contactNo = "+919988776655", category = "C", monthlyContribution = 100.0, remarks = "Needs Medical Support")
            val f3 = Family(id = "fam_3", houseName = "Valiyakath House", houseNo = "08/12", wardNo = "Ward 2", contactNo = "+919446001122", category = "A", monthlyContribution = 1000.0, remarks = "Generous Donor")
            val f4 = Family(id = "fam_4", houseName = "Karunakaran Parambil", houseNo = "12/99", wardNo = "Ward 4", contactNo = "+918882223334", category = "D", monthlyContribution = 0.0, remarks = "Yateem / Orphan home support")

            dao.insertFamily(f1)
            dao.insertFamily(f2)
            dao.insertFamily(f3)
            dao.insertFamily(f4)

            // Members
            dao.insertMember(Member(familyId = "fam_1", name = "Saeed Rahman", age = 34, gender = "Male", relation = "Head", education = "MCA", employment = "NRI/Pravasi", financialCategory = "B", healthStatus = "Healthy", maritalStatus = "Married", isPravasi = true, bloodGroup = "O+", isOrphan = false, phone = "9876543210"))
            dao.insertMember(Member(familyId = "fam_1", name = "Fathima Saeed", age = 29, gender = "Female", relation = "Wife", education = "BSc BEd", employment = "Unemployed", financialCategory = "B", healthStatus = "Healthy", maritalStatus = "Married", isPravasi = false, bloodGroup = "A+", isOrphan = false))
            dao.insertMember(Member(familyId = "fam_1", name = "Ayaan Saeed", age = 5, gender = "Male", relation = "Son", education = "Madrasa Class 1", employment = "Unemployed", financialCategory = "B", healthStatus = "Healthy", maritalStatus = "Single", isPravasi = false, bloodGroup = "O+"))

            dao.insertMember(Member(familyId = "fam_2", name = "Abdul Khader", age = 68, gender = "Male", relation = "Head", education = "SSLC", employment = "Coolie", financialCategory = "C", healthStatus = "Chronic Illness", maritalStatus = "Married", isPravasi = false, bloodGroup = "B+", isOrphan = false))
            dao.insertMember(Member(familyId = "fam_2", name = "Aisha", age = 62, gender = "Female", relation = "Wife", education = "Primary", employment = "Unemployed", financialCategory = "C", healthStatus = "Healthy", maritalStatus = "Married", isPravasi = false, bloodGroup = "B-"))

            dao.insertMember(Member(familyId = "fam_3", name = "Mohamed Valiyakath", age = 52, gender = "Male", relation = "Head", education = "Degree", employment = "Business", financialCategory = "A", healthStatus = "Healthy", maritalStatus = "Married", isPravasi = false, bloodGroup = "AB+", isOrphan = false, phone = "9446001122"))

            dao.insertMember(Member(familyId = "fam_4", name = "Yahiya (Yateem)", age = 12, gender = "Male", relation = "Son", education = "Madrasa Class 5", employment = "Unemployed", financialCategory = "D", healthStatus = "Healthy", maritalStatus = "Single", isPravasi = false, bloodGroup = "O+", isOrphan = true))

            // Registry records
            dao.insertRegistryRecord(RegistryRecord(type = "NIKAH", primaryName = "Faisal Ahmed", secondaryName = "Shaheen Razak", details = "Nikah completed on 2026-05-15. Mahal Marriage Registry No. 24/2026", amount = 500.0, status = "Completed"))
            dao.insertRegistryRecord(RegistryRecord(type = "DEATH", primaryName = "Kunhamina Umma", secondaryName = "Late Moideen", details = "Expired on 2026-06-01. Grave No. 142 reserved in North Ward Yard", status = "Completed"))
            dao.insertRegistryRecord(RegistryRecord(type = "GRAVE", primaryName = "Grave Row C - No 12", details = "Reserved for general emergency burial services", status = "Active"))
            dao.insertRegistryRecord(RegistryRecord(type = "WAQF", primaryName = "Masjid Shopping Block", details = "4 Rooms rented to local traders", amount = 12000.0, status = "Active"))
            dao.insertRegistryRecord(RegistryRecord(type = "RENT", primaryName = "Sufyan Traders (Room 2)", secondaryName = "Sufyan", details = "Rent agreement active. Monthly rent: ₹3000", amount = 3000.0, status = "Active"))
            dao.insertRegistryRecord(RegistryRecord(type = "MADRASA", primaryName = "Al-Noor Madrasa", details = "140 students enrolled. Classes 1 to 10. 5 Usthads.", status = "Active"))

            // Transactions
            dao.insertFinancialTransaction(FinancialTransaction(type = "INCOME", category = "Monthly Contribution", amount = 25000.0, description = "Collection from Ward 4 & Ward 2 families"))
            dao.insertFinancialTransaction(FinancialTransaction(type = "INCOME", category = "Donation", amount = 50000.0, description = "Special donation for Masjid renovation by Valiyakath House"))
            dao.insertFinancialTransaction(FinancialTransaction(type = "EXPENSE", category = "Salary", amount = 18000.0, description = "Salary paid to Madrasa Usthad & Imam"))
            dao.insertFinancialTransaction(FinancialTransaction(type = "EXPENSE", category = "Masjid Maintenance", amount = 5200.0, description = "Electricity bill and cleaning materials"))

            // Micro-Banking/Interest-free
            dao.insertFinancialTransaction(FinancialTransaction(type = "INCOME", category = "Interest-Free Deposit", amount = 10000.0, description = "Interest-free community help deposit by Saeed", interestFreeStatus = "DEPOSIT"))
            dao.insertFinancialTransaction(FinancialTransaction(type = "EXPENSE", category = "Interest-Free Loan", amount = 5000.0, description = "Medical aid loan issued to Abdul Khader", interestFreeStatus = "LOAN_ISSUED"))

            // Meetings
            dao.insertMeetingRecord(MeetingRecord(title = "General Committee Meeting", category = "Committee (കമ്മിറ്റി)", agenda = "1. Financial Audit Review\n2. Madrasa Admission planning\n3. Monsoon roof leakage repair", attendanceCount = 18, reportSummary = "Unanimously approved budget for repair. Appointed sub-committee of 3 members.", decisions = "1. Allocate ₹15,000 for roof leak repair.\n2. Admission start on June 5."))
        }
    }
}
