package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.io.File

class MahalluRepository(private val dao: MahalluDao) {

    val allFamilies: Flow<List<Family>> = dao.getAllFamilies()
    val allMembers: Flow<List<Member>> = dao.getAllMembers()
    val allRegistryRecords: Flow<List<RegistryRecord>> = dao.getAllRegistryRecords()
    val allFinancialTransactions: Flow<List<FinancialTransaction>> = dao.getAllFinancialTransactions()
    val allMeetingRecords: Flow<List<MeetingRecord>> = dao.getAllMeetingRecords()

    fun getMembersByFamily(familyId: String): Flow<List<Member>> = dao.getMembersByFamily(familyId)

    // Inserts/Updates
    suspend fun insertFamily(family: Family) = dao.insertFamily(family)
    suspend fun updateFamily(family: Family) = dao.updateFamily(family)
    suspend fun deleteFamily(family: Family) = dao.deleteFamily(family)

    suspend fun insertMember(member: Member) = dao.insertMember(member)
    suspend fun updateMember(member: Member) = dao.updateMember(member)
    suspend fun deleteMember(member: Member) = dao.deleteMember(member)

    suspend fun insertRegistryRecord(record: RegistryRecord) = dao.insertRegistryRecord(record)
    suspend fun updateRegistryRecord(record: RegistryRecord) = dao.updateRegistryRecord(record)
    suspend fun deleteRegistryRecord(record: RegistryRecord) = dao.deleteRegistryRecord(record)

    suspend fun insertFinancialTransaction(transaction: FinancialTransaction) = dao.insertFinancialTransaction(transaction)
    suspend fun updateFinancialTransaction(transaction: FinancialTransaction) = dao.updateFinancialTransaction(transaction)
    suspend fun deleteFinancialTransaction(transaction: FinancialTransaction) = dao.deleteFinancialTransaction(transaction)

    suspend fun insertMeetingRecord(record: MeetingRecord) = dao.insertMeetingRecord(record)
    suspend fun updateMeetingRecord(record: MeetingRecord) = dao.updateMeetingRecord(record)
    suspend fun deleteMeetingRecord(record: MeetingRecord) = dao.deleteMeetingRecord(record)

    // Backups / Decenteralized Data Portability (Encrypted JSON)
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    data class BackupData(
        val families: List<Family> = emptyList(),
        val members: List<Member> = emptyList(),
        val registryRecords: List<RegistryRecord> = emptyList(),
        val financialTransactions: List<FinancialTransaction> = emptyList(),
        val meetingRecords: List<MeetingRecord> = emptyList()
    )

    suspend fun exportEncryptedBackup(context: Context, password: String): File {
        val backup = BackupData(
            families = allFamilies.first(),
            members = allMembers.first(),
            registryRecords = allRegistryRecords.first(),
            financialTransactions = allFinancialTransactions.first(),
            meetingRecords = allMeetingRecords.first()
        )
        val adapter = moshi.adapter(BackupData::class.java)
        val jsonString = adapter.toJson(backup)
        val encryptedData = EncryptionUtils.encrypt(jsonString, password)
        
        val backupFile = File(context.cacheDir, "mahallu_backup_encrypted.bin")
        backupFile.writeText(encryptedData)
        return backupFile
    }

    suspend fun importEncryptedBackup(context: Context, fileContent: String, password: String): Boolean {
        return try {
            val decryptedJson = EncryptionUtils.decrypt(fileContent, password)
            val adapter = moshi.adapter(BackupData::class.java)
            val backup = adapter.fromJson(decryptedJson) ?: return false

            // Restore data
            backup.families.forEach { dao.insertFamily(it) }
            backup.members.forEach { dao.insertMember(it) }
            backup.registryRecords.forEach { dao.insertRegistryRecord(it) }
            backup.financialTransactions.forEach { dao.insertFinancialTransaction(it) }
            backup.meetingRecords.forEach { dao.insertMeetingRecord(it) }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
