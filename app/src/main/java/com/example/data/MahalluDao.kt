package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MahalluDao {

    // Families
    @Query("SELECT * FROM families ORDER BY houseName ASC")
    fun getAllFamilies(): Flow<List<Family>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFamily(family: Family)

    @Update
    suspend fun updateFamily(family: Family)

    @Delete
    suspend fun deleteFamily(family: Family)

    // Members
    @Query("SELECT * FROM members ORDER BY name ASC")
    fun getAllMembers(): Flow<List<Member>>

    @Query("SELECT * FROM members WHERE familyId = :familyId")
    fun getMembersByFamily(familyId: String): Flow<List<Member>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: Member)

    @Update
    suspend fun updateMember(member: Member)

    @Delete
    suspend fun deleteMember(member: Member)

    // Registry Records (Nikah, Death, Waqf, Madrasa, Rent, Grave, etc.)
    @Query("SELECT * FROM registry_records ORDER BY date DESC")
    fun getAllRegistryRecords(): Flow<List<RegistryRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegistryRecord(record: RegistryRecord)

    @Update
    suspend fun updateRegistryRecord(record: RegistryRecord)

    @Delete
    suspend fun deleteRegistryRecord(record: RegistryRecord)

    // Financial Transactions
    @Query("SELECT * FROM financial_transactions ORDER BY date DESC")
    fun getAllFinancialTransactions(): Flow<List<FinancialTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinancialTransaction(transaction: FinancialTransaction)

    @Update
    suspend fun updateFinancialTransaction(transaction: FinancialTransaction)

    @Delete
    suspend fun deleteFinancialTransaction(transaction: FinancialTransaction)

    // Meeting Records
    @Query("SELECT * FROM meeting_records ORDER BY date DESC")
    fun getAllMeetingRecords(): Flow<List<MeetingRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeetingRecord(record: MeetingRecord)

    @Update
    suspend fun updateMeetingRecord(record: MeetingRecord)

    @Delete
    suspend fun deleteMeetingRecord(record: MeetingRecord)
}
