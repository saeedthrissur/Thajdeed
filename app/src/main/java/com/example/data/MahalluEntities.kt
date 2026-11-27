package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "families")
data class Family(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val houseName: String,
    val houseNo: String,
    val wardNo: String,
    val contactNo: String,
    val category: String, // A (Wealthy), B (Middle), C (Poor), D (Orphan/Yateem Support)
    val monthlyContribution: Double = 0.0,
    val remarks: String = ""
)

@Entity(tableName = "members")
data class Member(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val familyId: String,
    val name: String,
    val age: Int,
    val gender: String, // Male, Female
    val relation: String, // Head, Wife, Son, Daughter, Father, Mother, Relative
    val education: String, // Religious (Madrasa/Daras), Academic (School, Degree, PG)
    val employment: String, // Unemployed, Business, Private Job, Govt, Coolie, NRI/Pravasi
    val financialCategory: String, // Same as family category, or customized
    val healthStatus: String, // Healthy, Chronic Illness, Disabled, Needs Help
    val maritalStatus: String, // Single, Married, Divorced, Widowed
    val isPravasi: Boolean = false,
    val bloodGroup: String, // A+, A-, B+, B-, AB+, AB-, O+, O-
    val isOrphan: Boolean = false,
    val phone: String = "",
    val remarks: String = ""
)

@Entity(tableName = "registry_records")
data class RegistryRecord(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val type: String, // NIKAH, DEATH, GRAVE, WAQF, ASSET, RENT, MADRASA, DARAS
    val date: Long = System.currentTimeMillis(),
    val primaryName: String, // Bride/Groom, Deceased, Tenant name, Student name, Asset name
    val secondaryName: String = "", // Parent/Guardian, Spouse
    val details: String, // Booking status, Asset description, Rent amount, Class level
    val amount: Double = 0.0,
    val status: String = "Active", // Completed, Cancelled, Vacant, Booked, Enrolled
    val remarks: String = ""
)

@Entity(tableName = "financial_transactions")
data class FinancialTransaction(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val type: String, // INCOME, EXPENSE
    val category: String, // Contribution, Donation, Waqf Rent, Madrasa Fee, Masjid Maintenance, Charity, Salary, Interest-Free Deposit, Interest-Free Loan, Program Exp
    val amount: Double,
    val date: Long = System.currentTimeMillis(),
    val description: String,
    val referenceId: String = "", // familyId for contributions, tenantId for rents
    val interestFreeStatus: String = "NONE" // NONE, DEPOSIT, LOAN_ISSUED, LOAN_REPAID
)

@Entity(tableName = "meeting_records")
data class MeetingRecord(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val date: Long = System.currentTimeMillis(),
    val category: String, // Committee (കമ്മിറ്റി), General Body (ജനറൽ ബോഡി), Public Program (പൊതു പരിപാടി)
    val agenda: String,
    val attendanceCount: Int,
    val reportSummary: String,
    val decisions: String = ""
)
