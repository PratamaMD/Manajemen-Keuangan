package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val database: AppDatabase = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "keuangan_glass_db"
    ).build()

    val repository: FinanceRepository = FinanceRepository(database.financeDao())

    // UI state flows
    val accounts: StateFlow<List<Account>> = repository.allAccounts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val categories: StateFlow<List<Category>> = repository.allCategories.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val transactions: StateFlow<List<Transaction>> = repository.allTransactions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val budgets: StateFlow<List<Budget>> = repository.allBudgets.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val savingGoals: StateFlow<List<SavingGoal>> = repository.allSavingGoals.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val debtReceivables: StateFlow<List<DebtReceivable>> = repository.allDebtReceivables.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val bills: StateFlow<List<Bill>> = repository.allBills.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Filter states
    val searchQuery = MutableStateFlow("")
    val selectedCategoryFilter = MutableStateFlow<Int?>(null)
    val selectedAccountFilter = MutableStateFlow<Int?>(null)

    // Security & App Pin
    val appPin = MutableStateFlow("") // Empty means no PIN protection
    val isAppLocked = MutableStateFlow(false)

    // Multi-currency selection: IDR (default), USD, EUR, SGD, MYR
    val currentCurrency = MutableStateFlow("IDR")
    val currencyRates = mapOf(
        "IDR" to 1.0,
        "USD" to 0.000064,
        "EUR" to 0.000059,
        "SGD" to 0.000086,
        "MYR" to 0.00028
    )
    val currencySymbols = mapOf(
        "IDR" to "Rp",
        "USD" to "$",
        "EUR" to "€",
        "SGD" to "S$",
        "MYR" to "RM"
    )

    // Notification banner alerts (Warning triggers)
    private val _alerts = MutableStateFlow<List<String>>(emptyList())
    val alerts: StateFlow<List<String>> = _alerts

    // Backup & Restore processing indicators
    val isBackingUp = MutableStateFlow(false)
    val isRestoring = MutableStateFlow(false)

    init {
        // Populate standard default categories & accounts if empty
        viewModelScope.launch {
            // Check & seed categories
            val currentCats = repository.getAllCategoriesDirect()
            if (currentCats.isEmpty()) {
                seedDefaultCategories()
            }
            
            // Check & seed accounts
            val currentAccs = repository.getAllAccountsDirect()
            if (currentAccs.isEmpty()) {
                seedDefaultAccounts()
            }

            // Process auto-recurring transactions and upcoming bills alerts
            processRecurringAndAlerts()
        }
    }

    private suspend fun seedDefaultCategories() {
        val defaults = listOf(
            // Income
            Category(name = "Gaji", type = "INCOME", iconName = "work", colorHex = "#2ECC71"),
            Category(name = "Usaha", type = "INCOME", iconName = "trending_up", colorHex = "#00E5FF"),
            Category(name = "Hadiah", type = "INCOME", iconName = "card_giftcard", colorHex = "#9B51E0"),
            Category(name = "Pengembalian", type = "INCOME", iconName = "attach_money", colorHex = "#F1C40F"),
            // Expense
            Category(name = "Makanan", type = "EXPENSE", iconName = "restaurant", colorHex = "#FF2D55"),
            Category(name = "Transportasi", type = "EXPENSE", iconName = "directions_car", colorHex = "#3498DB"),
            Category(name = "Tagihan Bulanan", type = "EXPENSE", iconName = "home", colorHex = "#E67E22"),
            Category(name = "Hiburan", type = "EXPENSE", iconName = "sports_esports", colorHex = "#9B51E0"),
            Category(name = "Kesehatan", type = "EXPENSE", iconName = "medical_services", colorHex = "#2ECC71"),
            Category(name = "Pendidikan", type = "EXPENSE", iconName = "school", colorHex = "#34495E"),
            Category(name = "Belanja", type = "EXPENSE", iconName = "shopping_bag", colorHex = "#F1C40F")
        )
        defaults.forEach { repository.insertCategory(it) }
    }

    private suspend fun seedDefaultAccounts() {
        val defaults = listOf(
            Account(name = "Dompet Tunai", type = "CASH", balance = 500000.0),
            Account(name = "Rekening Bank", type = "BANK", balance = 5000000.0),
            Account(name = "Dompet Digital", type = "EWALLET", balance = 250000.0),
            Account(name = "Kartu Kredit", type = "CREDIT_CARD", balance = -100000.0),
            Account(name = "Investasi", type = "INVESTMENT", balance = 1000000.0)
        )
        defaults.forEach { repository.insertAccount(it) }
    }

    fun processRecurringAndAlerts() {
        viewModelScope.launch {
            val txList = repository.getAllTransactionsDirect()
            val accList = repository.getAllAccountsDirect().associateBy { it.id }
            val now = System.currentTimeMillis()
            val newAlerts = mutableListOf<String>()

            // 1. Process recurring transactions if their scheduled date has passed
            txList.filter { it.isRecurring && it.recurrencePeriod != "NONE" && it.date < now }.forEach { tx ->
                // Calculate how many periods missed
                var nextDate = tx.date
                val calendar = Calendar.getInstance()
                calendar.timeInMillis = tx.date
                
                while (nextDate < now) {
                    when (tx.recurrencePeriod) {
                        "DAILY" -> calendar.add(Calendar.DAY_OF_YEAR, 1)
                        "WEEKLY" -> calendar.add(Calendar.WEEK_OF_YEAR, 1)
                        "MONTHLY" -> calendar.add(Calendar.MONTH, 1)
                        "YEARLY" -> calendar.add(Calendar.YEAR, 1)
                    }
                    nextDate = calendar.timeInMillis
                    
                    if (nextDate <= now) {
                        // Generate a copy
                        val newTx = tx.copy(id = 0, date = nextDate, isRecurring = false)
                        repository.insertTransaction(newTx)
                        
                        // Update account balance
                        accList[tx.accountId]?.let { acc ->
                            val updatedBalance = if (tx.type == "INCOME") {
                                acc.balance + tx.amount
                            } else {
                                acc.balance - tx.amount
                            }
                            repository.updateAccount(acc.copy(balance = updatedBalance))
                        }
                    }
                }
            }

            // 2. Check budgets and generate warnings
            val activeBudgets = budgets.value
            activeBudgets.forEach { budget ->
                // Recalculate spentAmount for this category
                val spent = txList.filter { 
                    it.type == "EXPENSE" && 
                    it.categoryId == budget.categoryId && 
                    it.date >= budget.startDate && 
                    it.date <= budget.endDate 
                }.sumOf { it.amount }

                if (spent >= budget.limitAmount) {
                    newAlerts.add("Anggaran Terlampaui! Kategori Anda telah melebihi batas pengeluaran.")
                } else if (spent >= budget.limitAmount * 0.85) {
                    newAlerts.add("Peringatan Anggaran: Pengeluaran sudah mendekati 85% batas maksimal.")
                }
            }

            _alerts.value = newAlerts
        }
    }

    // ================= ACTIONS =================

    fun addTransaction(
        amount: Double,
        type: String, // INCOME, EXPENSE, TRANSFER
        date: Long,
        categoryId: Int,
        notes: String,
        accountId: Int,
        toAccountId: Int = 0,
        isRecurring: Boolean = false,
        recurrencePeriod: String = "NONE",
        photoUri: String? = null
    ) {
        viewModelScope.launch {
            val tx = Transaction(
                amount = amount,
                type = type,
                date = date,
                categoryId = categoryId,
                notes = notes,
                accountId = accountId,
                toAccountId = toAccountId,
                isRecurring = isRecurring,
                recurrencePeriod = recurrencePeriod,
                photoUri = photoUri
            )
            repository.insertTransaction(tx)

            // Adjust balances
            val accs = repository.getAllAccountsDirect().associateBy { it.id }
            if (type == "TRANSFER") {
                accs[accountId]?.let { from ->
                    repository.updateAccount(from.copy(balance = from.balance - amount))
                }
                accs[toAccountId]?.let { to ->
                    repository.updateAccount(to.copy(balance = to.balance + amount))
                }
            } else {
                accs[accountId]?.let { acc ->
                    val newBalance = if (type == "INCOME") acc.balance + amount else acc.balance - amount
                    repository.updateAccount(acc.copy(balance = newBalance))
                }
            }

            // Refresh alerts
            processRecurringAndAlerts()
        }
    }

    fun deleteTransaction(tx: Transaction) {
        viewModelScope.launch {
            repository.deleteTransactionById(tx.id)
            
            // Revert account balance adjustment
            val accs = repository.getAllAccountsDirect().associateBy { it.id }
            if (tx.type == "TRANSFER") {
                accs[tx.accountId]?.let { from ->
                    repository.updateAccount(from.copy(balance = from.balance + tx.amount))
                }
                accs[tx.toAccountId]?.let { to ->
                    repository.updateAccount(to.copy(balance = to.balance - tx.amount))
                }
            } else {
                accs[tx.accountId]?.let { acc ->
                    val newBalance = if (tx.type == "INCOME") acc.balance - tx.amount else acc.balance + tx.amount
                    repository.updateAccount(acc.copy(balance = newBalance))
                }
            }
            processRecurringAndAlerts()
        }
    }

    // Custom Category Add/Delete
    fun addCategory(name: String, type: String, iconName: String, colorHex: String) {
        viewModelScope.launch {
            repository.insertCategory(Category(name = name, type = type, iconName = iconName, colorHex = colorHex, isCustom = true))
        }
    }

    fun deleteCategory(id: Int) {
        viewModelScope.launch {
            repository.deleteCategoryById(id)
        }
    }

    // Accounts management
    fun addAccount(name: String, type: String, initialBalance: Double) {
        viewModelScope.launch {
            repository.insertAccount(Account(name = name, type = type, balance = initialBalance))
        }
    }

    fun deleteAccount(id: Int) {
        viewModelScope.launch {
            repository.deleteAccountById(id)
        }
    }

    // Budgets management
    fun addBudget(categoryId: Int, limitAmount: Double, period: String = "MONTHLY") {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = now
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            val start = calendar.timeInMillis
            calendar.add(Calendar.MONTH, 1)
            val end = calendar.timeInMillis

            repository.insertBudget(
                Budget(
                    categoryId = categoryId,
                    limitAmount = limitAmount,
                    period = period,
                    startDate = start,
                    endDate = end
                )
            )
            processRecurringAndAlerts()
        }
    }

    fun deleteBudget(id: Int) {
        viewModelScope.launch {
            repository.deleteBudgetById(id)
            processRecurringAndAlerts()
        }
    }

    // Saving goals
    fun addSavingGoal(name: String, targetAmount: Double, targetDate: Long) {
        viewModelScope.launch {
            // Suggest advice
            val monthsRemaining = getMonthsDifference(System.currentTimeMillis(), targetDate).coerceAtLeast(1)
            val adviceStr = "Saran: Simpan ${formatCurrency(targetAmount / monthsRemaining)} per bulan"

            repository.insertSavingGoal(
                SavingGoal(
                    name = name,
                    targetAmount = targetAmount,
                    currentAmount = 0.0,
                    targetDate = targetDate,
                    periodAdvice = adviceStr
                )
            )
        }
    }

    fun addSavingsProgress(goal: SavingGoal, addAmount: Double, sourceAccountId: Int) {
        viewModelScope.launch {
            val updatedGoal = goal.copy(currentAmount = goal.currentAmount + addAmount)
            repository.updateSavingGoal(updatedGoal)

            // Subtract from source account
            val accs = repository.getAllAccountsDirect().associateBy { it.id }
            accs[sourceAccountId]?.let { from ->
                repository.updateAccount(from.copy(balance = from.balance - addAmount))
            }
            
            // Log as transaction expense for accuracy
            addTransaction(
                amount = addAmount,
                type = "EXPENSE",
                date = System.currentTimeMillis(),
                categoryId = -99, // Savings marker
                notes = "Tabungan: ${goal.name}",
                accountId = sourceAccountId
            )
        }
    }

    fun deleteSavingGoal(id: Int) {
        viewModelScope.launch {
            repository.deleteSavingGoalById(id)
        }
    }

    // Debt/Receivable management
    fun addDebtReceivable(type: String, name: String, amount: Double, dueDate: Long, notes: String) {
        viewModelScope.launch {
            repository.insertDebtReceivable(
                DebtReceivable(
                    type = type,
                    personName = name,
                    amount = amount,
                    dueDate = dueDate,
                    notes = notes
                )
            )
        }
    }

    fun markDebtReceivablePaid(item: DebtReceivable, accountId: Int) {
        viewModelScope.launch {
            repository.updateDebtReceivable(item.copy(isPaid = true))
            
            // Adjust balance: if it's DEBT, we pay out (- amount). If RECEIVABLE, we receive (+ amount)
            val accs = repository.getAllAccountsDirect().associateBy { it.id }
            accs[accountId]?.let { acc ->
                val adjustment = if (item.type == "DEBT") -item.amount else item.amount
                repository.updateAccount(acc.copy(balance = acc.balance + adjustment))

                // Log a transaction record
                addTransaction(
                    amount = item.amount,
                    type = if (item.type == "DEBT") "EXPENSE" else "INCOME",
                    date = System.currentTimeMillis(),
                    categoryId = -88, // Debt/Receivable marker
                    notes = "Pelunasan ${if (item.type == "DEBT") "Utang" else "Piutang"} (${item.personName})",
                    accountId = accountId
                )
            }
        }
    }

    fun deleteDebtReceivable(id: Int) {
        viewModelScope.launch {
            repository.deleteDebtReceivableById(id)
        }
    }

    // Bills
    fun addBill(name: String, amount: Double, dueDate: Long, period: String = "MONTHLY") {
        viewModelScope.launch {
            repository.insertBill(
                Bill(name = name, amount = amount, dueDate = dueDate, period = period)
            )
        }
    }

    fun payBill(bill: Bill, accountId: Int) {
        viewModelScope.launch {
            repository.updateBill(bill.copy(isPaid = true))

            // Deduct balance
            val accs = repository.getAllAccountsDirect().associateBy { it.id }
            accs[accountId]?.let { acc ->
                repository.updateAccount(acc.copy(balance = acc.balance - bill.amount))

                // Log transaction
                addTransaction(
                    amount = bill.amount,
                    type = "EXPENSE",
                    date = System.currentTimeMillis(),
                    categoryId = -77, // Bills marker
                    notes = "Bayar Tagihan: ${bill.name}",
                    accountId = accountId
                )
            }
        }
    }

    fun deleteBill(id: Int) {
        viewModelScope.launch {
            repository.deleteBillById(id)
        }
    }

    // Backup & Restore
    fun backupToCloud(onComplete: () -> Unit) {
        viewModelScope.launch {
            isBackingUp.value = true
            // Simulate networking
            kotlinx.coroutines.delay(2000)
            isBackingUp.value = false
            onComplete()
        }
    }

    fun restoreFromCloud(onComplete: () -> Unit) {
        viewModelScope.launch {
            isRestoring.value = true
            // Simulate networking and restore some demo objects
            kotlinx.coroutines.delay(2500)
            isRestoring.value = false
            onComplete()
        }
    }

    // Currency Formatting & Conversion Helper
    fun formatCurrency(amount: Double): String {
        val converted = amount * (currencyRates[currentCurrency.value] ?: 1.0)
        val symbol = currencySymbols[currentCurrency.value] ?: "Rp"
        return if (currentCurrency.value == "IDR") {
            String.format(Locale("id", "ID"), "%s %,.0f", symbol, converted)
        } else {
            String.format(Locale.US, "%s %,.2f", symbol, converted)
        }
    }

    private fun getMonthsDifference(start: Long, end: Long): Int {
        val startCal = Calendar.getInstance().apply { timeInMillis = start }
        val endCal = Calendar.getInstance().apply { timeInMillis = end }
        val diffYear = endCal.get(Calendar.YEAR) - startCal.get(Calendar.YEAR)
        val diffMonth = endCal.get(Calendar.MONTH) - startCal.get(Calendar.MONTH)
        return (diffYear * 12 + diffMonth).coerceAtLeast(1)
    }

    // ================= AUTHENTICATION SYSTEM =================
    val currentUser = MutableStateFlow<User?>(null)
    val authError = MutableStateFlow<String?>(null)
    val authSuccessMessage = MutableStateFlow<String?>(null)
    val isAuthLoading = MutableStateFlow(false)

    fun registerUser(
        username: String,
        name: String,
        email: String,
        phone: String,
        passwordPlain: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            authError.value = null
            authSuccessMessage.value = null
            isAuthLoading.value = true
            try {
                val trimmedUsername = username.trim()
                val trimmedName = name.trim()
                val trimmedEmail = email.trim()
                val trimmedPhone = phone.trim()
                val trimmedPassword = passwordPlain.trim()

                if (trimmedUsername.isBlank() || trimmedName.isBlank() || trimmedEmail.isBlank() || 
                    trimmedPhone.isBlank() || trimmedPassword.isBlank()) {
                    authError.value = "Semua bidang wajib diisi!"
                    return@launch
                }

                // Simple format validation
                if (!trimmedEmail.contains("@") || !trimmedEmail.contains(".")) {
                    authError.value = "Format email tidak valid!"
                    return@launch
                }

                if (trimmedPhone.length < 8) {
                    authError.value = "Nomor telepon minimal 8 digit!"
                    return@launch
                }

                if (trimmedPassword.length < 6) {
                    authError.value = "Password minimal 6 karakter!"
                    return@launch
                }

                val existing = repository.getUserByUsername(trimmedUsername)
                if (existing != null) {
                    authError.value = "Username sudah terdaftar!"
                    return@launch
                }

                val user = User(
                    username = trimmedUsername,
                    name = trimmedName,
                    email = trimmedEmail,
                    phone = trimmedPhone,
                    passwordHash = trimmedPassword
                )
                repository.insertUser(user)
                authSuccessMessage.value = "Pendaftaran berhasil! Silakan masuk."
                onSuccess()
            } catch (e: Exception) {
                authError.value = "Gagal mendaftar: ${e.localizedMessage ?: "Kesalahan tidak dikenal"}"
            } finally {
                isAuthLoading.value = false
            }
        }
    }

    fun loginUser(username: String, passwordPlain: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            authError.value = null
            authSuccessMessage.value = null
            isAuthLoading.value = true
            try {
                val trimmedUsername = username.trim()
                val trimmedPassword = passwordPlain.trim()

                if (trimmedUsername.isBlank() || trimmedPassword.isBlank()) {
                    authError.value = "Username dan password wajib diisi!"
                    return@launch
                }

                val user = repository.getUserByUsername(trimmedUsername)
                if (user == null || user.passwordHash != trimmedPassword) {
                    authError.value = "Username atau password salah!"
                } else {
                    currentUser.value = user
                    authSuccessMessage.value = "Selamat datang kembali, ${user.name}!"
                    onSuccess()
                }
            } catch (e: Exception) {
                authError.value = "Gagal masuk: ${e.localizedMessage ?: "Kesalahan tidak dikenal"}"
            } finally {
                isAuthLoading.value = false
            }
        }
    }

    fun logoutUser() {
        currentUser.value = null
        authSuccessMessage.value = "Anda telah keluar."
    }
}
