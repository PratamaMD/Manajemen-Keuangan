package com.example.data

import kotlinx.coroutines.flow.Flow

class FinanceRepository(private val dao: FinanceDao) {
    // Accounts
    val allAccounts: Flow<List<Account>> = dao.getAllAccountsFlow()
    suspend fun getAllAccountsDirect(): List<Account> = dao.getAllAccountsDirect()
    suspend fun insertAccount(account: Account) = dao.insertAccount(account)
    suspend fun updateAccount(account: Account) = dao.updateAccount(account)
    suspend fun deleteAccountById(id: Int) = dao.deleteAccountById(id)

    // Categories
    val allCategories: Flow<List<Category>> = dao.getAllCategoriesFlow()
    suspend fun getAllCategoriesDirect(): List<Category> = dao.getAllCategoriesDirect()
    suspend fun insertCategory(category: Category) = dao.insertCategory(category)
    suspend fun deleteCategoryById(id: Int) = dao.deleteCategoryById(id)

    // Transactions
    val allTransactions: Flow<List<Transaction>> = dao.getAllTransactionsFlow()
    suspend fun getAllTransactionsDirect(): List<Transaction> = dao.getAllTransactionsDirect()
    suspend fun insertTransaction(transaction: Transaction) = dao.insertTransaction(transaction)
    suspend fun deleteTransactionById(id: Int) = dao.deleteTransactionById(id)

    // Budgets
    val allBudgets: Flow<List<Budget>> = dao.getAllBudgetsFlow()
    suspend fun insertBudget(budget: Budget) = dao.insertBudget(budget)
    suspend fun deleteBudgetById(id: Int) = dao.deleteBudgetById(id)

    // Saving Goals
    val allSavingGoals: Flow<List<SavingGoal>> = dao.getAllSavingGoalsFlow()
    suspend fun insertSavingGoal(goal: SavingGoal) = dao.insertSavingGoal(goal)
    suspend fun updateSavingGoal(goal: SavingGoal) = dao.updateSavingGoal(goal)
    suspend fun deleteSavingGoalById(id: Int) = dao.deleteSavingGoalById(id)

    // Debts & Receivables
    val allDebtReceivables: Flow<List<DebtReceivable>> = dao.getAllDebtReceivablesFlow()
    suspend fun insertDebtReceivable(item: DebtReceivable) = dao.insertDebtReceivable(item)
    suspend fun updateDebtReceivable(item: DebtReceivable) = dao.updateDebtReceivable(item)
    suspend fun deleteDebtReceivableById(id: Int) = dao.deleteDebtReceivableById(id)

    // Bills
    val allBills: Flow<List<Bill>> = dao.getAllBillsFlow()
    suspend fun insertBill(bill: Bill) = dao.insertBill(bill)
    suspend fun updateBill(bill: Bill) = dao.updateBill(bill)
    suspend fun deleteBillById(id: Int) = dao.deleteBillById(id)

    // Users
    suspend fun getUserByUsername(username: String): User? = dao.getUserByUsername(username)
    suspend fun insertUser(user: User) = dao.insertUser(user)
}
