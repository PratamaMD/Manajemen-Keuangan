package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ================= ENTITIES =================

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String, // CASH, BANK, EWALLET, CREDIT_CARD, INVESTMENT
    val balance: Double
)

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String, // INCOME, EXPENSE
    val iconName: String, // e.g. "shopping_bag", "restaurant", "directions_car"
    val colorHex: String,
    val isCustom: Boolean = false
)

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    val type: String, // INCOME, EXPENSE, TRANSFER
    val date: Long, // timestamp
    val categoryId: Int, // references Category.id, or 0 for Transfer
    val notes: String,
    val accountId: Int, // references Account.id (source)
    val toAccountId: Int = 0, // references Account.id (destination, for transfers)
    val isRecurring: Boolean = false,
    val recurrencePeriod: String = "NONE", // DAILY, WEEKLY, MONTHLY, YEARLY
    val photoUri: String? = null // receipt attachment path
)

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val categoryId: Int, // ID of Category (or -1 for overall)
    val limitAmount: Double,
    val spentAmount: Double = 0.0,
    val period: String = "MONTHLY",
    val startDate: Long,
    val endDate: Long
)

@Entity(tableName = "saving_goals")
data class SavingGoal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double = 0.0,
    val targetDate: Long,
    val periodAdvice: String? = null
)

@Entity(tableName = "debt_receivables")
data class DebtReceivable(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // DEBT, RECEIVABLE
    val personName: String,
    val amount: Double,
    val dueDate: Long,
    val notes: String,
    val isPaid: Boolean = false
)

@Entity(tableName = "bills")
data class Bill(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val amount: Double,
    val dueDate: Long,
    val period: String = "MONTHLY",
    val isPaid: Boolean = false
)

@Entity(tableName = "users")
data class User(
    @PrimaryKey val username: String,
    val name: String,
    val email: String,
    val phone: String,
    val passwordHash: String
)

// ================= DAOS =================

@Dao
interface FinanceDao {
    // Accounts
    @Query("SELECT * FROM accounts ORDER BY name ASC")
    fun getAllAccountsFlow(): Flow<List<Account>>

    @Query("SELECT * FROM accounts")
    suspend fun getAllAccountsDirect(): List<Account>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: Account): Long

    @Update
    suspend fun updateAccount(account: Account)

    @Query("DELETE FROM accounts WHERE id = :id")
    suspend fun deleteAccountById(id: Int)

    // Categories
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun getAllCategoriesFlow(): Flow<List<Category>>

    @Query("SELECT * FROM categories")
    suspend fun getAllCategoriesDirect(): List<Category>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category): Long

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteCategoryById(id: Int)

    // Transactions
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactionsFlow(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions")
    suspend fun getAllTransactionsDirect(): List<Transaction>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Int)

    // Budgets
    @Query("SELECT * FROM budgets")
    fun getAllBudgetsFlow(): Flow<List<Budget>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: Budget): Long

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun deleteBudgetById(id: Int)

    // Saving Goals
    @Query("SELECT * FROM saving_goals ORDER BY targetDate ASC")
    fun getAllSavingGoalsFlow(): Flow<List<SavingGoal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingGoal(goal: SavingGoal): Long

    @Update
    suspend fun updateSavingGoal(goal: SavingGoal)

    @Query("DELETE FROM saving_goals WHERE id = :id")
    suspend fun deleteSavingGoalById(id: Int)

    // Debts & Receivables
    @Query("SELECT * FROM debt_receivables ORDER BY dueDate ASC")
    fun getAllDebtReceivablesFlow(): Flow<List<DebtReceivable>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebtReceivable(item: DebtReceivable): Long

    @Update
    suspend fun updateDebtReceivable(item: DebtReceivable)

    @Query("DELETE FROM debt_receivables WHERE id = :id")
    suspend fun deleteDebtReceivableById(id: Int)

    // Bills
    @Query("SELECT * FROM bills ORDER BY dueDate ASC")
    fun getAllBillsFlow(): Flow<List<Bill>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: Bill): Long

    @Update
    suspend fun updateBill(bill: Bill)

    @Query("DELETE FROM bills WHERE id = :id")
    suspend fun deleteBillById(id: Int)

    // Users
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: User)
}

// ================= DATABASE =================

@Database(
    entities = [
        Account::class,
        Category::class,
        Transaction::class,
        Budget::class,
        SavingGoal::class,
        DebtReceivable::class,
        Bill::class,
        User::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun financeDao(): FinanceDao
}
