package com.example.ui.screens

import android.app.DatePickerDialog
import android.util.Log
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()

    // Security PIN Lock states
    val appPin by viewModel.appPin.collectAsState()
    val isAppLocked by viewModel.isAppLocked.collectAsState()
    var enteredPin by remember { mutableStateOf("") }
    var pinSetupOpen by remember { mutableStateOf(false) }
    var pinValueInput by remember { mutableStateOf("") }

    // Multi-currency selectors
    val currentCurrency by viewModel.currentCurrency.collectAsState()
    var currencySelectorOpen by remember { mutableStateOf(false) }

    // Fetch lists from ViewModel
    val accounts by viewModel.accounts.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val budgets by viewModel.budgets.collectAsState()
    val savingGoals by viewModel.savingGoals.collectAsState()
    val debtReceivables by viewModel.debtReceivables.collectAsState()
    val bills by viewModel.bills.collectAsState()
    val alerts by viewModel.alerts.collectAsState()

    // Backup & Restore states
    val isBackingUp by viewModel.isBackingUp.collectAsState()
    val isRestoring by viewModel.isRestoring.collectAsState()

    GlassBackground {
        if (isAppLocked && appPin.isNotEmpty()) {
            // ================= PIN LOCK SCREEN =================
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp)
                    .navigationBarsPadding()
                    .statusBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(32.dp)
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Lock",
                        tint = PinkNeon,
                        modifier = Modifier.size(64.dp).align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Akses Dikunci",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Masukkan PIN Akses Anda untuk melanjutkan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Simple PIN text display
                    Text(
                        text = "* ".repeat(enteredPin.length) + "_ ".repeat(4 - enteredPin.length),
                        style = MaterialTheme.typography.headlineLarge,
                        color = CyanNeon,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        letterSpacing = 4.sp
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Grid of numbers
                    val numbers = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("C", "0", "OK")
                    )
                    numbers.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            row.forEach { char ->
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                                        .clickable {
                                            when (char) {
                                                "C" -> if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1)
                                                "OK" -> {
                                                    if (enteredPin == appPin) {
                                                        viewModel.isAppLocked.value = false
                                                        enteredPin = ""
                                                    } else {
                                                        enteredPin = ""
                                                        // Vibrate or show visual error
                                                    }
                                                }
                                                else -> {
                                                    if (enteredPin.length < 4) {
                                                        enteredPin += char
                                                        if (enteredPin.length == 4 && enteredPin == appPin) {
                                                            viewModel.isAppLocked.value = false
                                                            enteredPin = ""
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = char,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (char == "OK") CyanNeon else if (char == "C") PinkNeon else TextWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        } else {
            // ================= MAIN APP VIEWPORT =================
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                topBar = {
                    // Glassmorphic TopBar
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.03f))
                            .statusBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Keuangan Glass",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Halo, ${currentUser?.name ?: "Pengguna"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyanNeon,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            
                            // Top Bar Action Buttons (Currency, Backup, PIN Lock, Logout)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                // Logout / Keluar Button
                                IconButton(
                                    onClick = { viewModel.logoutUser() },
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .testTag("logout_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ExitToApp,
                                        contentDescription = "Keluar",
                                        tint = DangerRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Backup/Restore
                                Box {
                                    IconButton(
                                        onClick = {
                                            viewModel.backupToCloud {
                                                Log.d("KeuanganGlass", "Backup berhasil.")
                                            }
                                        },
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .testTag("backup_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CloudUpload,
                                            contentDescription = "Backup",
                                            tint = CyanNeon,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                
                                // Currency selector
                                Box {
                                    IconButton(
                                        onClick = { currencySelectorOpen = !currencySelectorOpen },
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .testTag("currency_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Language,
                                            contentDescription = "Currency",
                                            tint = PurpleNeon,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    
                                    // Currency Dropdown menu
                                    DropdownMenu(
                                        expanded = currencySelectorOpen,
                                        onDismissRequest = { currencySelectorOpen = false },
                                        modifier = Modifier.background(Color(0xFF14172C))
                                    ) {
                                        val currs = listOf("IDR", "USD", "EUR", "SGD", "MYR")
                                        currs.forEach { curr ->
                                            DropdownMenuItem(
                                                text = { Text(curr, color = TextWhite) },
                                                onClick = {
                                                    viewModel.currentCurrency.value = curr
                                                    currencySelectorOpen = false
                                                }
                                            )
                                        }
                                    }
                                }

                                // PIN settings button
                                IconButton(
                                    onClick = { pinSetupOpen = true },
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .testTag("pin_setting_button")
                                ) {
                                    Icon(
                                        imageVector = if (appPin.isEmpty()) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                        contentDescription = "PIN",
                                        tint = if (appPin.isEmpty()) TextGray else PinkNeon,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Display active notifications if any
                        if (alerts.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PinkNeon.copy(alpha = 0.15f))
                                    .border(1.dp, PinkNeon.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = "Warning",
                                    tint = PinkNeon,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = alerts.first(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                },
                bottomBar = {
                    // Glassmorphic Custom Bottom Navigation Tab Bar (iOS 26 standard)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .height(68.dp)
                            .clip(RoundedCornerShape(34.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(34.dp))
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val tabs = listOf(
                            Triple("Dasbor", Icons.Filled.Dashboard, "tab_dashboard"),
                            Triple("Catat", Icons.Filled.AddCircle, "tab_add"),
                            Triple("Kategori", Icons.Filled.Category, "tab_categories"),
                            Triple("Anggaran", Icons.Filled.PieChart, "tab_budgets"),
                            Triple("Laporan", Icons.Filled.ReceiptLong, "tab_reports")
                        )
                        tabs.forEachIndexed { index, triple ->
                            val isSelected = selectedTab == index
                            
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null, // Disable default gray box
                                        onClick = { selectedTab = index }
                                    )
                                    .testTag(triple.third),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = triple.second,
                                        contentDescription = triple.first,
                                        tint = if (isSelected) CyanNeon else TextGray,
                                        modifier = Modifier.size(if (isSelected) 26.dp else 22.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = triple.first,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) TextWhite else TextGray,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    // Page Navigation Switcher
                    when (selectedTab) {
                        0 -> DashboardTab(viewModel, accounts, transactions, categories)
                        1 -> AddTransactionTab(viewModel, accounts, categories)
                        2 -> CategoriesAccountsTab(viewModel, categories, accounts)
                        3 -> BudgetsSavingsTab(viewModel, budgets, savingGoals, categories, accounts)
                        4 -> ReportsBillsDebtsTab(viewModel, bills, debtReceivables, transactions, accounts, categories)
                    }

                    // Loading overlay indicators for Backup / Restore
                    if (isBackingUp || isRestoring) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.75f)),
                            contentAlignment = Alignment.Center
                        ) {
                            GlassCard(
                                modifier = Modifier.width(280.dp),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = CyanNeon,
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = if (isBackingUp) "Mencadangkan data ke Cloud..." else "Memulihkan data dari Cloud...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextWhite,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }

        // ================= PIN LOCK SETUP DIALOG =================
        if (pinSetupOpen) {
            AlertDialog(
                onDismissRequest = { pinSetupOpen = false },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = CyanNeon),
                        onClick = {
                            viewModel.appPin.value = pinValueInput
                            pinValueInput = ""
                            pinSetupOpen = false
                        }
                    ) {
                        Text("Simpan PIN", color = GlassBackground)
                    }
                },
                dismissButton = {
                    if (appPin.isNotEmpty()) {
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = PinkNeon),
                            onClick = {
                                viewModel.appPin.value = ""
                                pinValueInput = ""
                                pinSetupOpen = false
                            }
                        ) {
                            Text("Matikan PIN")
                        }
                    }
                },
                containerColor = Color(0xFF161A30),
                title = { Text("Konfigurasi PIN Keamanan", color = TextWhite) },
                text = {
                    Column {
                        Text("Membatasi akses aplikasi menggunakan PIN 4-angka.", color = TextGray)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = pinValueInput,
                            onValueChange = { if (it.length <= 4) pinValueInput = it },
                            label = { Text("Masukkan PIN 4-Angka", color = TextGray) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextWhite),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            )
        }
    }
}

// ================= TAB 0: DASHBOARD =================

@Composable
fun DashboardTab(
    viewModel: FinanceViewModel,
    accounts: List<Account>,
    transactions: List<Transaction>,
    categories: List<Category>
) {
    val totalBalance = accounts.sumOf { it.balance }
    val searchQuery by viewModel.searchQuery.collectAsState()
    
    // Quick Category map for transaction listing
    val catMap = categories.associateBy { it.id }
    val accMap = accounts.associateBy { it.id }

    // Filter transactions based on search query
    val filteredTransactions = remember(transactions, searchQuery) {
        if (searchQuery.isBlank()) {
            transactions
        } else {
            transactions.filter {
                it.notes.contains(searchQuery, ignoreCase = true) ||
                        (catMap[it.categoryId]?.name?.contains(searchQuery, ignoreCase = true) ?: false)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Card Total Balance
        item {
            Spacer(modifier = Modifier.height(8.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(
                    text = "Total Saldo Gabungan",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = viewModel.formatCurrency(totalBalance),
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Mini horizontal details (Cash vs Bank assets list)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    accounts.take(3).forEach { acc ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = acc.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = viewModel.formatCurrency(acc.balance),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (acc.balance >= 0) SafeGreen else PinkNeon,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Search bar
        item {
            GlassTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchQuery.value = it },
                label = "Cari transaksi, kategori, atau jumlah...",
                leadingIcon = { Icon(Icons.Filled.Search, "Search", tint = TextGray) },
                testTag = "search_input"
            )
        }

        // Transaction List Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Riwayat Transaksi Harian",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold
                )
                if (searchQuery.isNotEmpty()) {
                    Text(
                        text = "Clear Filter",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyanNeon,
                        modifier = Modifier.clickable { viewModel.searchQuery.value = "" }
                    )
                }
            }
        }

        // Transactions list items
        if (filteredTransactions.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Receipt,
                        contentDescription = "Empty",
                        tint = TextGray.copy(alpha = 0.4f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Belum ada catatan transaksi",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGray
                    )
                }
            }
        } else {
            items(filteredTransactions, key = { it.id }) { tx ->
                val category = catMap[tx.categoryId]
                val account = accMap[tx.accountId]
                val toAccount = accMap[tx.toAccountId]
                
                val dateStr = remember(tx.date) {
                    SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date(tx.date))
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    onClick = {
                        // Dialog to display receipt photo mock
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Category Icon representation
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    Color(
                                        android.graphics.Color.parseColor(
                                            category?.colorHex ?: "#9B51E0"
                                        )
                                    ).copy(alpha = 0.15f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (tx.type == "TRANSFER") {
                                Icon(Icons.Filled.CompareArrows, "Transfer", tint = CyanNeon)
                            } else {
                                getCategoryIcon(
                                    name = category?.iconName ?: "category",
                                    color = Color(
                                        android.graphics.Color.parseColor(
                                            category?.colorHex ?: "#FFFFFF"
                                        )
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (tx.type == "TRANSFER") "Transfer Dana" else category?.name ?: "Tanpa Kategori",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${account?.name ?: ""}${if (tx.type == "TRANSFER") " ke " + (toAccount?.name ?: "") else ""} • $dateStr",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextGray
                            )
                            if (tx.notes.isNotBlank()) {
                                Text(
                                    text = tx.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            val prefix = if (tx.type == "INCOME") "+" else if (tx.type == "EXPENSE") "-" else ""
                            val textColor = if (tx.type == "INCOME") SafeGreen else if (tx.type == "EXPENSE") PinkNeon else TextWhite

                            Text(
                                text = "$prefix${viewModel.formatCurrency(tx.amount)}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = textColor,
                                fontWeight = FontWeight.Bold
                            )
                            
                            // Delete button
                            IconButton(
                                onClick = { viewModel.deleteTransaction(tx) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Hapus",
                                    tint = PinkNeon.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

// ================= TAB 1: ADD TRANSACTION =================

@Composable
fun AddTransactionTab(
    viewModel: FinanceViewModel,
    accounts: List<Account>,
    categories: List<Category>
) {
    var amountStr by remember { mutableStateOf("") }
    var typeIndex by remember { mutableStateOf(0) } // 0: EXPENSE, 1: INCOME, 2: TRANSFER
    var selectedCategoryId by remember { mutableStateOf(0) }
    var notes by remember { mutableStateOf("") }
    var selectedAccountId by remember { mutableStateOf(0) }
    var selectedToAccountId by remember { mutableStateOf(0) }
    
    // Date configuration
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    val context = LocalContext.current
    val dateString = remember(selectedDate) {
        SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).format(Date(selectedDate))
    }

    // Auto recurring option
    var isRecurring by remember { mutableStateOf(false) }
    var recurrencePeriod by remember { mutableStateOf("NONE") } // DAILY, WEEKLY, MONTHLY, YEARLY

    // Image receipt simulator
    var receiptAttached by remember { mutableStateOf(false) }

    // Seed defaults in selection if lists are populated
    LaunchedEffect(categories, accounts) {
        if (categories.isNotEmpty() && selectedCategoryId == 0) {
            selectedCategoryId = categories.firstOrNull { it.type == "EXPENSE" }?.id ?: categories.first().id
        }
        if (accounts.isNotEmpty() && selectedAccountId == 0) {
            selectedAccountId = accounts.first().id
            selectedToAccountId = accounts.getOrNull(1)?.id ?: accounts.first().id
        }
    }

    // Filter categories based on transaction type selection
    val activeCategories = remember(categories, typeIndex) {
        val typeStr = if (typeIndex == 0) "EXPENSE" else "INCOME"
        categories.filter { it.type == typeStr }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Catat Transaksi Baru",
            style = MaterialTheme.typography.titleLarge,
            color = TextWhite,
            fontWeight = FontWeight.Bold
        )

        // Type selector segment
        GlassSegmentedControl(
            items = listOf("Pengeluaran", "Pemasukan", "Transfer"),
            selectedIndex = typeIndex,
            onSegmentSelected = {
                typeIndex = it
                // Reset category selection safely
                val typeStr = if (it == 0) "EXPENSE" else "INCOME"
                selectedCategoryId = categories.firstOrNull { c -> c.type == typeStr }?.id ?: 0
            }
        )

        // Glass Card Form container
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            // Amount Input
            GlassTextField(
                value = amountStr,
                onValueChange = { amountStr = it },
                label = "Jumlah Uang (${viewModel.currentCurrency.value})",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                testTag = "amount_input"
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            // Source Account Selector
            Text("Pilih Akun Sumber", color = TextGray, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                accounts.forEach { acc ->
                    val isSelected = acc.id == selectedAccountId
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) CyanNeon.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.05f))
                            .border(1.dp, if (isSelected) CyanNeon else Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .clickable { selectedAccountId = acc.id }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(acc.name, color = if (isSelected) TextWhite else TextGray, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (typeIndex == 2) {
                // To Account Selector (for Transfers)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Pilih Akun Tujuan", color = TextGray, style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    accounts.forEach { acc ->
                        val isSelected = acc.id == selectedToAccountId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) PurpleNeon.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.05f))
                                .border(1.dp, if (isSelected) PurpleNeon else Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .clickable { selectedToAccountId = acc.id }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(acc.name, color = if (isSelected) TextWhite else TextGray, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            } else {
                // Category Selector
                Spacer(modifier = Modifier.height(16.dp))
                Text("Pilih Kategori", color = TextGray, style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeCategories.forEach { cat ->
                        val isSelected = cat.id == selectedCategoryId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) Color(android.graphics.Color.parseColor(cat.colorHex)).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.05f))
                                .border(1.dp, if (isSelected) Color(android.graphics.Color.parseColor(cat.colorHex)) else Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .clickable { selectedCategoryId = cat.id }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                getCategoryIcon(name = cat.iconName, modifier = Modifier.size(16.dp), color = Color(android.graphics.Color.parseColor(cat.colorHex)))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(cat.name, color = if (isSelected) TextWhite else TextGray, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Date Picker trigger
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                    .clickable {
                        val calendar = Calendar.getInstance()
                        DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->
                                val cal = Calendar.getInstance()
                                cal.set(year, month, dayOfMonth)
                                selectedDate = cal.timeInMillis
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarMonth, "Date", tint = CyanNeon)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Tanggal Transaksi", color = TextGray, style = MaterialTheme.typography.bodySmall)
                        Text(dateString, color = TextWhite, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    }
                }
                Icon(Icons.Filled.ArrowDropDown, "Select", tint = TextWhite)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Note Description Input
            GlassTextField(
                value = notes,
                onValueChange = { notes = it },
                label = "Keterangan tambahan (catatan)...",
                testTag = "notes_input"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Recurring transaction switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Transaksi Berulang Otomatis", color = TextWhite, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Text("Catat transaksi secara rutin di masa depan", color = TextGray, style = MaterialTheme.typography.bodySmall)
                }
                Switch(
                    checked = isRecurring,
                    onCheckedChange = { isRecurring = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = CyanNeon, checkedTrackColor = CyanNeon.copy(alpha = 0.3f))
                )
            }

            if (isRecurring) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val periods = listOf("DAILY" to "Harian", "WEEKLY" to "Mingguan", "MONTHLY" to "Bulanan", "YEARLY" to "Tahunan")
                    periods.forEach { (key, label) ->
                        val isSelected = recurrencePeriod == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) PurpleNeon.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.05f))
                                .border(1.dp, if (isSelected) PurpleNeon else Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                                .clickable { recurrencePeriod = key }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = if (isSelected) TextWhite else TextGray, style = MaterialTheme.typography.bodySmall, fontSize = 11.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Receipt Attach simulator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                    .clickable { receiptAttached = !receiptAttached }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PhotoCamera, "Receipt", tint = PurpleNeon)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Foto Bukti Transaksi / Struk", color = TextGray, style = MaterialTheme.typography.bodySmall)
                        Text(if (receiptAttached) "Struk Terlampir (Simulasi)" else "Ketuk untuk lampirkan foto struk", color = if (receiptAttached) SafeGreen else TextGray, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    }
                }
                if (receiptAttached) {
                    Icon(Icons.Filled.Check, "Checked", tint = SafeGreen)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Submit Button
            GlassButton(
                text = "Simpan Transaksi",
                onClick = {
                    val amount = amountStr.toDoubleOrNull() ?: 0.0
                    if (amount > 0) {
                        viewModel.addTransaction(
                            amount = amount,
                            type = if (typeIndex == 0) "EXPENSE" else if (typeIndex == 1) "INCOME" else "TRANSFER",
                            date = selectedDate,
                            categoryId = if (typeIndex == 2) 0 else selectedCategoryId,
                            notes = notes,
                            accountId = selectedAccountId,
                            toAccountId = if (typeIndex == 2) selectedToAccountId else 0,
                            isRecurring = isRecurring,
                            recurrencePeriod = recurrencePeriod,
                            photoUri = if (receiptAttached) "mock_receipt_uri" else null
                        )
                        // Reset form
                        amountStr = ""
                        notes = ""
                        receiptAttached = false
                        isRecurring = false
                        recurrencePeriod = "NONE"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_transaction_button"
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

// ================= TAB 2: CATEGORIES & ACCOUNTS =================

@Composable
fun CategoriesAccountsTab(
    viewModel: FinanceViewModel,
    categories: List<Category>,
    accounts: List<Account>
) {
    var newCategoryName by remember { mutableStateOf("") }
    var newCategoryType by remember { mutableStateOf("EXPENSE") } // INCOME, EXPENSE
    var newCategoryColor by remember { mutableStateOf("#FF2D55") }
    var newCategoryIcon by remember { mutableStateOf("shopping_bag") }

    var newAccountName by remember { mutableStateOf("") }
    var newAccountType by remember { mutableStateOf("CASH") } // CASH, BANK, EWALLET
    var newAccountBalance by remember { mutableStateOf("") }

    val presetColors = listOf("#FF2D55", "#00E5FF", "#9B51E0", "#2ECC71", "#F1C40F", "#3498DB", "#E67E22")
    val presetIcons = listOf("shopping_bag", "restaurant", "directions_car", "home", "school", "medical_services", "sports_esports", "work", "trending_up")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // ACCOUNTS CONTAINER
        Text("Daftar Akun Keuangan", style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)
        
        // Horizontal Account Cards listing
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            accounts.forEach { acc ->
                GlassCard(
                    modifier = Modifier.width(180.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(acc.name, style = MaterialTheme.typography.bodyMedium, color = TextWhite, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        IconButton(
                            onClick = { viewModel.deleteAccount(acc.id) },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(Icons.Filled.Close, "Delete", tint = PinkNeon, modifier = Modifier.size(14.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(acc.type, style = MaterialTheme.typography.bodySmall, color = TextGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(viewModel.formatCurrency(acc.balance), style = MaterialTheme.typography.titleMedium, color = CyanNeon, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Add Account Expandable Card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Tambah Akun Keuangan", style = MaterialTheme.typography.bodyMedium, color = TextWhite, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            GlassTextField(value = newAccountName, onValueChange = { newAccountName = it }, label = "Nama Rekening / Dompet", testTag = "account_name_input")
            Spacer(modifier = Modifier.height(12.dp))
            GlassTextField(value = newAccountBalance, onValueChange = { newAccountBalance = it }, label = "Saldo Awal", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), testTag = "account_balance_input")
            Spacer(modifier = Modifier.height(12.dp))
            
            // Account Type selectors
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val accTypes = listOf("CASH" to "Tunai", "BANK" to "Bank", "EWALLET" to "Dompet Digital", "INVESTMENT" to "Investasi")
                accTypes.forEach { (type, label) ->
                    val isSelected = newAccountType == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) CyanNeon.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f))
                            .border(1.dp, if (isSelected) CyanNeon else Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                            .clickable { newAccountType = type }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = if (isSelected) TextWhite else TextGray, style = MaterialTheme.typography.bodySmall, fontSize = 10.sp, maxLines = 1)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            GlassButton(
                text = "Tambah Akun",
                onClick = {
                    val bal = newAccountBalance.toDoubleOrNull() ?: 0.0
                    if (newAccountName.isNotBlank()) {
                        viewModel.addAccount(newAccountName, newAccountType, bal)
                        newAccountName = ""
                        newAccountBalance = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "add_account_submit"
            )
        }

        // CATEGORIES LIST CONTAINER
        Text("Daftar Kategori Transaksi", style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)
        
        // Horizontal list of categories
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            categories.forEach { cat ->
                val catColor = Color(android.graphics.Color.parseColor(cat.colorHex))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, catColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            getCategoryIcon(name = cat.iconName, modifier = Modifier.size(18.dp), color = catColor)
                            Text(cat.name, style = MaterialTheme.typography.bodyMedium, color = TextWhite, fontWeight = FontWeight.Bold)
                            if (cat.isCustom) {
                                Icon(
                                    Icons.Filled.Close,
                                    "Delete",
                                    tint = PinkNeon,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { viewModel.deleteCategory(cat.id) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(if (cat.type == "INCOME") "Pemasukan" else "Pengeluaran", style = MaterialTheme.typography.bodySmall, color = TextGray, fontSize = 10.sp)
                    }
                }
            }
        }

        // Create Custom Category Card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Tambah Kategori Kustom", style = MaterialTheme.typography.bodyMedium, color = TextWhite, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            
            GlassTextField(value = newCategoryName, onValueChange = { newCategoryName = it }, label = "Nama Kategori", testTag = "category_name_input")
            
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("EXPENSE" to "Pengeluaran", "INCOME" to "Pemasukan").forEach { (type, label) ->
                    val isSelected = newCategoryType == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) PurpleNeon.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f))
                            .border(1.dp, if (isSelected) PurpleNeon else Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .clickable { newCategoryType = type }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = if (isSelected) TextWhite else TextGray, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("Pilih Warna", color = TextGray, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                presetColors.forEach { hex ->
                    val isSelected = newCategoryColor == hex
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(android.graphics.Color.parseColor(hex)))
                            .border(
                                width = if (isSelected) 2.dp else 0.dp,
                                color = if (isSelected) TextWhite else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { newCategoryColor = hex }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("Pilih Ikon", color = TextGray, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presetIcons.forEach { iconName ->
                    val isSelected = newCategoryIcon == iconName
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) CyanNeon.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.05f))
                            .border(1.dp, if (isSelected) CyanNeon else Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .clickable { newCategoryIcon = iconName }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        getCategoryIcon(name = iconName, modifier = Modifier.size(20.dp), color = if (isSelected) CyanNeon else TextWhite)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            GlassButton(
                text = "Simpan Kategori",
                onClick = {
                    if (newCategoryName.isNotBlank()) {
                        viewModel.addCategory(newCategoryName, newCategoryType, newCategoryIcon, newCategoryColor)
                        newCategoryName = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "category_save_submit"
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

// ================= TAB 3: BUDGETS & SAVINGS =================

@Composable
fun BudgetsSavingsTab(
    viewModel: FinanceViewModel,
    budgets: List<Budget>,
    savingGoals: List<SavingGoal>,
    categories: List<Category>,
    accounts: List<Account>
) {
    var newBudgetLimit by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf(0) }

    var newGoalName by remember { mutableStateOf("") }
    var newGoalTarget by remember { mutableStateOf("") }
    var newGoalDeadline by remember { mutableStateOf(System.currentTimeMillis()) }

    var selectedGoalForProgress by remember { mutableStateOf<SavingGoal?>(null) }
    var addProgressAmount by remember { mutableStateOf("") }
    var selectedProgressAccountId by remember { mutableStateOf(0) }

    val catMap = remember(categories) { categories.associateBy { it.id } }
    val expenseCategories = remember(categories) { categories.filter { it.type == "EXPENSE" } }
    val context = LocalContext.current

    LaunchedEffect(expenseCategories) {
        if (expenseCategories.isNotEmpty() && selectedCategoryId == 0) {
            selectedCategoryId = expenseCategories.first().id
        }
    }

    LaunchedEffect(accounts) {
        if (accounts.isNotEmpty() && selectedProgressAccountId == 0) {
            selectedProgressAccountId = accounts.first().id
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // 1. BUDGETS MODULE
        Text("Rencana Anggaran Pengeluaran", style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)

        if (budgets.isEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Belum ada anggaran bulanan yang direncanakan.", color = TextGray, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        } else {
            budgets.forEach { budget ->
                val cat = catMap[budget.categoryId]
                val percent = if (budget.limitAmount > 0) (budget.spentAmount / budget.limitAmount).coerceIn(0.0, 1.0) else 0.0
                val isLimitBreached = budget.spentAmount >= budget.limitAmount
                val cardBorderColor = if (isLimitBreached) PinkNeon else Color.Transparent

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    borderWidth = if (isLimitBreached) 1.5.dp else 1.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            getCategoryIcon(name = cat?.iconName ?: "category", color = Color(android.graphics.Color.parseColor(cat?.colorHex ?: "#FFFFFF")))
                            Text(cat?.name ?: "Semua Pengeluaran", style = MaterialTheme.typography.bodyMedium, color = TextWhite, fontWeight = FontWeight.Bold)
                        }
                        IconButton(
                            onClick = { viewModel.deleteBudget(budget.id) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Filled.Delete, "Delete", tint = PinkNeon)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Simple progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(percent.toFloat())
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = if (isLimitBreached) listOf(PinkNeon, DangerRed) else listOf(CyanNeon, PurpleNeon)
                                    )
                                )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Terpakai: ${viewModel.formatCurrency(budget.spentAmount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isLimitBreached) PinkNeon else TextGray
                        )
                        Text(
                            text = "Batas: ${viewModel.formatCurrency(budget.limitAmount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Add Budget Box
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Tambah Anggaran Baru", style = MaterialTheme.typography.bodyMedium, color = TextWhite, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            GlassTextField(value = newBudgetLimit, onValueChange = { newBudgetLimit = it }, label = "Batas Nominal Pengeluaran", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), testTag = "budget_limit_input")
            Spacer(modifier = Modifier.height(12.dp))
            
            // Category scroll
            Text("Pilih Kategori Anggaran", color = TextGray, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                expenseCategories.forEach { cat ->
                    val isSelected = cat.id == selectedCategoryId
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color(android.graphics.Color.parseColor(cat.colorHex)).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.05f))
                            .border(1.dp, if (isSelected) Color(android.graphics.Color.parseColor(cat.colorHex)) else Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .clickable { selectedCategoryId = cat.id }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(cat.name, color = if (isSelected) TextWhite else TextGray, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            GlassButton(
                text = "Atur Anggaran",
                onClick = {
                    val limit = newBudgetLimit.toDoubleOrNull() ?: 0.0
                    if (limit > 0) {
                        viewModel.addBudget(selectedCategoryId, limit)
                        newBudgetLimit = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "budget_save_submit"
            )
        }

        // 2. SAVINGS GOALS MODULE
        Text("Pelacakan Tabungan & Tujuan", style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)

        if (savingGoals.isEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Belum ada target tabungan yang ditambahkan.", color = TextGray, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        } else {
            savingGoals.forEach { goal ->
                val progressPercent = if (goal.targetAmount > 0) (goal.currentAmount / goal.targetAmount).coerceIn(0.0, 1.0) else 0.0
                val dlString = remember(goal.targetDate) {
                    SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date(goal.targetDate))
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Interactive dynamic ring progress
                        GlassRingChart(
                            data = listOf("Savings" to goal.currentAmount),
                            colors = listOf(CyanNeon),
                            modifier = Modifier.size(80.dp),
                            centerLabel = "Tercapai",
                            centerValue = "${(progressPercent * 100).toInt()}%"
                        )
                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(goal.name, style = MaterialTheme.typography.bodyLarge, color = TextWhite, fontWeight = FontWeight.Bold)
                            Text("Hingga: $dlString", style = MaterialTheme.typography.bodySmall, color = TextGray)
                            Text(
                                text = "Dana: ${viewModel.formatCurrency(goal.currentAmount)} / ${viewModel.formatCurrency(goal.targetAmount)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyanNeon,
                                fontWeight = FontWeight.Bold
                            )
                            if (goal.periodAdvice != null) {
                                Text(goal.periodAdvice, style = MaterialTheme.typography.bodySmall, color = SafeGreen, fontWeight = FontWeight.Medium)
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            IconButton(
                                onClick = { viewModel.deleteSavingGoal(goal.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Filled.Delete, "Delete", tint = PinkNeon)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            // Simpan (Add Savings Progress button)
                            Button(
                                colors = ButtonDefaults.buttonColors(containerColor = CyanNeon.copy(alpha = 0.2f)),
                                border = BorderStroke(1.dp, CyanNeon),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                onClick = { selectedGoalForProgress = goal },
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Simpan", color = CyanNeon, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Add Saving Goal Box
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Tambah Target Tabungan Baru", style = MaterialTheme.typography.bodyMedium, color = TextWhite, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            GlassTextField(value = newGoalName, onValueChange = { newGoalName = it }, label = "Nama Impian (e.g. Beli Motor)", testTag = "goal_name_input")
            Spacer(modifier = Modifier.height(12.dp))
            GlassTextField(value = newGoalTarget, onValueChange = { newGoalTarget = it }, label = "Target Nominal", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), testTag = "goal_target_input")
            Spacer(modifier = Modifier.height(12.dp))

            // Deadline selector
            val dlString = remember(newGoalDeadline) {
                SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).format(Date(newGoalDeadline))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                    .clickable {
                        val calendar = Calendar.getInstance()
                        DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->
                                val cal = Calendar.getInstance()
                                cal.set(year, month, dayOfMonth)
                                newGoalDeadline = cal.timeInMillis
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarMonth, "Deadline", tint = PurpleNeon)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Batas Waktu: $dlString", color = TextWhite, style = MaterialTheme.typography.bodyMedium)
                }
                Icon(Icons.Filled.ArrowDropDown, "Select", tint = TextWhite)
            }

            Spacer(modifier = Modifier.height(16.dp))
            GlassButton(
                text = "Tambahkan Impian",
                onClick = {
                    val tgt = newGoalTarget.toDoubleOrNull() ?: 0.0
                    if (newGoalName.isNotBlank() && tgt > 0) {
                        viewModel.addSavingGoal(newGoalName, tgt, newGoalDeadline)
                        newGoalName = ""
                        newGoalTarget = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "goal_save_submit"
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // Interactive add savings progress dialogue
    if (selectedGoalForProgress != null) {
        val goal = selectedGoalForProgress!!
        AlertDialog(
            onDismissRequest = { selectedGoalForProgress = null },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = CyanNeon),
                    onClick = {
                        val add = addProgressAmount.toDoubleOrNull() ?: 0.0
                        if (add > 0) {
                            viewModel.addSavingsProgress(goal, add, selectedProgressAccountId)
                            addProgressAmount = ""
                            selectedGoalForProgress = null
                        }
                    }
                ) {
                    Text("Masukkan Tabungan", color = GlassBackground)
                }
            },
            dismissButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f)),
                    onClick = { selectedGoalForProgress = null }
                ) {
                    Text("Batal", color = TextWhite)
                }
            },
            containerColor = Color(0xFF161A30),
            title = { Text("Setor Tabungan: ${goal.name}", color = TextWhite) },
            text = {
                Column {
                    Text("Sumbang nominal tabungan dari Akun Keuangan Anda.", color = TextGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    OutlinedTextField(
                        value = addProgressAmount,
                        onValueChange = { addProgressAmount = it },
                        label = { Text("Jumlah Uang Setoran", color = TextGray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextWhite),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Pilih Akun Sumber", color = TextGray, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        accounts.forEach { acc ->
                            val isSelected = acc.id == selectedProgressAccountId
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) CyanNeon.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f))
                                    .border(1.dp, if (isSelected) CyanNeon else Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                                    .clickable { selectedProgressAccountId = acc.id }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(acc.name, color = if (isSelected) TextWhite else TextGray, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        )
    }
}

// ================= TAB 4: REPORTS, BILLS & DEBTS =================

@Composable
fun ReportsBillsDebtsTab(
    viewModel: FinanceViewModel,
    bills: List<Bill>,
    debts: List<DebtReceivable>,
    transactions: List<Transaction>,
    accounts: List<Account>,
    categories: List<Category>
) {
    var reportPeriodIndex by remember { mutableStateOf(0) } // 0: Makanan/Top, 1: Tren Bulanan

    // Bill forms
    var newBillName by remember { mutableStateOf("") }
    var newBillAmount by remember { mutableStateOf("") }
    var newBillDueDate by remember { mutableStateOf(System.currentTimeMillis()) }

    // Debt forms
    var newDebtType by remember { mutableStateOf("DEBT") } // DEBT, RECEIVABLE
    var newDebtName by remember { mutableStateOf("") }
    var newDebtAmount by remember { mutableStateOf("") }
    var newDebtDueDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var newDebtNotes by remember { mutableStateOf("") }

    // Settlers dialogue state
    var itemToPayBill by remember { mutableStateOf<Bill?>(null) }
    var itemToSettleDebt by remember { mutableStateOf<DebtReceivable?>(null) }
    var selectedSettlementAccountId by remember { mutableStateOf(0) }

    val catMap = remember(categories) { categories.associateBy { it.id } }
    val context = LocalContext.current

    LaunchedEffect(accounts) {
        if (accounts.isNotEmpty() && selectedSettlementAccountId == 0) {
            selectedSettlementAccountId = accounts.first().id
        }
    }

    // Analytics computation
    val expenseTxs = remember(transactions) { transactions.filter { it.type == "EXPENSE" } }
    val totalExpenseSum = expenseTxs.sumOf { it.amount }

    val topExpenseCategories = remember(expenseTxs, categories) {
        expenseTxs.groupBy { it.categoryId }
            .map { (catId, list) ->
                val cat = catMap[catId]
                cat?.name.orEmpty() to list.sumOf { it.amount }
            }
            .sortedByDescending { it.second }
            .take(4)
    }

    val presetColors = listOf(PinkNeon, CyanNeon, PurpleNeon, WarningYellow)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // 1. REPORTS & FINANCIAL ANALYSIS
        Text("Laporan & Analisis Keuangan", style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)

        GlassSegmentedControl(
            items = listOf("Pengeluaran Terbesar", "Tren Ringkasan"),
            selectedIndex = reportPeriodIndex,
            onSegmentSelected = { reportPeriodIndex = it }
        )

        if (reportPeriodIndex == 0) {
            // Circle/Ring chart of Top Expense categories
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Pos Pengeluaran Terbesar", style = MaterialTheme.typography.bodyMedium, color = TextWhite, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))

                if (topExpenseCategories.isEmpty()) {
                    Text("Belum ada data pengeluaran untuk dianalisis.", color = TextGray, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Dynamic Ring visual representation
                        GlassRingChart(
                            data = topExpenseCategories,
                            colors = presetColors,
                            modifier = Modifier.size(110.dp),
                            centerLabel = "Total",
                            centerValue = viewModel.formatCurrency(totalExpenseSum)
                        )
                        Spacer(modifier = Modifier.width(16.dp))

                        // Category Legends
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            topExpenseCategories.forEachIndexed { idx, pair ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(presetColors.getOrElse(idx) { Color.Gray })
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${pair.first}: ${((pair.second / totalExpenseSum) * 100).toInt()}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Trend bar chart simulation
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Tren Finansial Bulanan (IDR)", style = MaterialTheme.typography.bodyMedium, color = TextWhite, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))

                GlassBarChart(
                    labels = listOf("Apr", "Mei", "Jun", "Jul"),
                    values = listOf(2400f, 3200f, 1800f, 4100f), // mockup representing months
                    modifier = Modifier.fillMaxWidth(),
                    barColor = CyanNeon
                )
            }
        }

        // 2. BILL REMINDERS SECTION
        Text("Pengingat Pembayaran Tagihan", style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)

        if (bills.isEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Belum ada tagihan terdaftar.", color = TextGray, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        } else {
            bills.forEach { bill ->
                val dlStr = remember(bill.dueDate) {
                    SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date(bill.dueDate))
                }
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (bill.isPaid) Icons.Filled.CheckCircle else Icons.Filled.AccessTime,
                            contentDescription = "Status",
                            tint = if (bill.isPaid) SafeGreen else WarningYellow,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(bill.name, style = MaterialTheme.typography.bodyLarge, color = TextWhite, fontWeight = FontWeight.Bold)
                            Text("Batas Tempo: $dlStr", style = MaterialTheme.typography.bodySmall, color = TextGray)
                            Text(viewModel.formatCurrency(bill.amount), style = MaterialTheme.typography.titleSmall, color = if (bill.isPaid) SafeGreen else PinkNeon, fontWeight = FontWeight.Bold)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            IconButton(
                                onClick = { viewModel.deleteBill(bill.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Filled.Delete, "Delete", tint = PinkNeon)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            if (!bill.isPaid) {
                                Button(
                                    colors = ButtonDefaults.buttonColors(containerColor = CyanNeon),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                    onClick = { itemToPayBill = bill },
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text("Bayar", color = GlassBackground, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Bill Form
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Tambah Tagihan Rutin", style = MaterialTheme.typography.bodyMedium, color = TextWhite, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            GlassTextField(value = newBillName, onValueChange = { newBillName = it }, label = "Nama Tagihan (e.g. Listrik)", testTag = "bill_name_input")
            Spacer(modifier = Modifier.height(12.dp))
            GlassTextField(value = newBillAmount, onValueChange = { newBillAmount = it }, label = "Nominal Tagihan", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), testTag = "bill_amount_input")
            Spacer(modifier = Modifier.height(12.dp))

            // Due Date
            val dlStr = remember(newBillDueDate) {
                SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).format(Date(newBillDueDate))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                    .clickable {
                        val calendar = Calendar.getInstance()
                        DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->
                                val cal = Calendar.getInstance()
                                cal.set(year, month, dayOfMonth)
                                newBillDueDate = cal.timeInMillis
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Batas Bayar: $dlStr", color = TextWhite, style = MaterialTheme.typography.bodyMedium)
                Icon(Icons.Filled.ArrowDropDown, "Select", tint = TextWhite)
            }

            Spacer(modifier = Modifier.height(16.dp))
            GlassButton(
                text = "Simpan Tagihan",
                onClick = {
                    val amt = newBillAmount.toDoubleOrNull() ?: 0.0
                    if (newBillName.isNotBlank() && amt > 0) {
                        viewModel.addBill(newBillName, amt, newBillDueDate)
                        newBillName = ""
                        newBillAmount = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "bill_save_submit"
            )
        }

        // 3. DEBTS & RECEIVABLES MODULE
        Text("Daftar Utang & Piutang", style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)

        if (debts.isEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Belum ada pencatatan utang/piutang.", color = TextGray, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        } else {
            debts.forEach { item ->
                val dlStr = remember(item.dueDate) {
                    SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date(item.dueDate))
                }
                val label = if (item.type == "DEBT") "Utang Ke" else "Piutang Dari"
                val tint = if (item.type == "DEBT") PinkNeon else CyanNeon

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (item.isPaid) Icons.Filled.CheckCircle else Icons.Filled.People,
                            contentDescription = "People",
                            tint = if (item.isPaid) SafeGreen else tint,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text("$label: ${item.personName}", style = MaterialTheme.typography.bodyLarge, color = TextWhite, fontWeight = FontWeight.Bold)
                            Text("Jatuh Tempo: $dlStr", style = MaterialTheme.typography.bodySmall, color = TextGray)
                            if (item.notes.isNotBlank()) {
                                Text(item.notes, style = MaterialTheme.typography.bodySmall, color = TextGray)
                            }
                            Text(viewModel.formatCurrency(item.amount), style = MaterialTheme.typography.titleSmall, color = tint, fontWeight = FontWeight.Bold)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            IconButton(
                                onClick = { viewModel.deleteDebtReceivable(item.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Filled.Delete, "Delete", tint = PinkNeon)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            if (!item.isPaid) {
                                Button(
                                    colors = ButtonDefaults.buttonColors(containerColor = tint),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                    onClick = { itemToSettleDebt = item },
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text("Lunas", color = GlassBackground, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Debt/Receivable Form
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Tambah Utang / Piutang", style = MaterialTheme.typography.bodyMedium, color = TextWhite, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            // Type selector
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("DEBT" to "Utang (Saya Pinjam)", "RECEIVABLE" to "Piutang (Orang Pinjam)").forEach { (type, label) ->
                    val isSelected = newDebtType == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) PurpleNeon.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f))
                            .border(1.dp, if (isSelected) PurpleNeon else Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .clickable { newDebtType = type }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = if (isSelected) TextWhite else TextGray, style = MaterialTheme.typography.bodySmall, fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            GlassTextField(value = newDebtName, onValueChange = { newDebtName = it }, label = "Nama Pihak Lain", testTag = "debt_name_input")
            Spacer(modifier = Modifier.height(12.dp))
            GlassTextField(value = newDebtAmount, onValueChange = { newDebtAmount = it }, label = "Nominal", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), testTag = "debt_amount_input")
            Spacer(modifier = Modifier.height(12.dp))
            GlassTextField(value = newDebtNotes, onValueChange = { newDebtNotes = it }, label = "Catatan tambahan", testTag = "debt_notes_input")
            Spacer(modifier = Modifier.height(12.dp))

            // Due Date selector
            val dlStr = remember(newDebtDueDate) {
                SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).format(Date(newDebtDueDate))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                    .clickable {
                        val calendar = Calendar.getInstance()
                        DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->
                                val cal = Calendar.getInstance()
                                cal.set(year, month, dayOfMonth)
                                newDebtDueDate = cal.timeInMillis
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Jatuh Tempo: $dlStr", color = TextWhite, style = MaterialTheme.typography.bodyMedium)
                Icon(Icons.Filled.ArrowDropDown, "Select", tint = TextWhite)
            }

            Spacer(modifier = Modifier.height(16.dp))
            GlassButton(
                text = "Simpan Data",
                onClick = {
                    val amt = newDebtAmount.toDoubleOrNull() ?: 0.0
                    if (newDebtName.isNotBlank() && amt > 0) {
                        viewModel.addDebtReceivable(newDebtType, newDebtName, amt, newDebtDueDate, newDebtNotes)
                        newDebtName = ""
                        newDebtAmount = ""
                        newDebtNotes = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "debt_save_submit"
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // Settlement dialogues for paying bills or resolving debts
    if (itemToPayBill != null) {
        val bill = itemToPayBill!!
        AlertDialog(
            onDismissRequest = { itemToPayBill = null },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = CyanNeon),
                    onClick = {
                        viewModel.payBill(bill, selectedSettlementAccountId)
                        itemToPayBill = null
                    }
                ) {
                    Text("Bayar Sekarang", color = GlassBackground)
                }
            },
            dismissButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f)),
                    onClick = { itemToPayBill = null }
                ) {
                    Text("Batal", color = TextWhite)
                }
            },
            containerColor = Color(0xFF161A30),
            title = { Text("Lunasi Tagihan: ${bill.name}", color = TextWhite) },
            text = {
                Column {
                    Text("Tentukan akun keuangan sumber dana pembayaran.", color = TextGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Pilih Akun Sumber", color = TextGray, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        accounts.forEach { acc ->
                            val isSelected = acc.id == selectedSettlementAccountId
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) CyanNeon.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f))
                                    .border(1.dp, if (isSelected) CyanNeon else Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                                    .clickable { selectedSettlementAccountId = acc.id }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(acc.name, color = if (isSelected) TextWhite else TextGray, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        )
    }

    if (itemToSettleDebt != null) {
        val debt = itemToSettleDebt!!
        val actionText = if (debt.type == "DEBT") "Lunasi Utang" else "Terima Piutang"
        AlertDialog(
            onDismissRequest = { itemToSettleDebt = null },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = CyanNeon),
                    onClick = {
                        viewModel.markDebtReceivablePaid(debt, selectedSettlementAccountId)
                        itemToSettleDebt = null
                    }
                ) {
                    Text("Selesaikan", color = GlassBackground)
                }
            },
            dismissButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f)),
                    onClick = { itemToSettleDebt = null }
                ) {
                    Text("Batal", color = TextWhite)
                }
            },
            containerColor = Color(0xFF161A30),
            title = { Text("$actionText: ${debt.personName}", color = TextWhite) },
            text = {
                Column {
                    Text("Tentukan akun keuangan terkait penyelesaian transaksi ini.", color = TextGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Pilih Akun Terkait", color = TextGray, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        accounts.forEach { acc ->
                            val isSelected = acc.id == selectedSettlementAccountId
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) CyanNeon.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f))
                                    .border(1.dp, if (isSelected) CyanNeon else Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                                    .clickable { selectedSettlementAccountId = acc.id }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(acc.name, color = if (isSelected) TextWhite else TextGray, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        )
    }
}
