package com.audit.rcgenerator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.audit.rcgenerator.data.repository.AuditRepository
import com.audit.rcgenerator.domain.model.AppLanguage
import com.audit.rcgenerator.ui.screens.*
import com.audit.rcgenerator.ui.theme.CooperativePrimary
import com.audit.rcgenerator.ui.theme.RCGeneratorTheme
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val repository by lazy { AuditRepository(applicationContext) }
    private val viewModel by viewModels<AuditViewModel> { AuditViewModel.Factory(repository) }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            RCGeneratorTheme {
                val navController = rememberNavController()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                val snackbarHostState = remember { SnackbarHostState() }

                val projectData by viewModel.projectData.collectAsState()
                val societiesList by viewModel.societiesList.collectAsState()
                val appLanguage by viewModel.appLanguage.collectAsState()
                val uiMessage by viewModel.uiMessage.collectAsState()

                var showSocietyMenu by remember { mutableStateOf(false) }
                var showAddSocietyDialog by remember { mutableStateOf(false) }

                LaunchedEffect(uiMessage) {
                    uiMessage?.let {
                        snackbarHostState.showSnackbar(it)
                        viewModel.clearMessage()
                    }
                }

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: "dashboard"

                val isEn = appLanguage == AppLanguage.ENGLISH
                val drawerScrollState = rememberScrollState()

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet(
                            modifier = Modifier
                                .fillMaxHeight()
                                .verticalScroll(drawerScrollState)
                        ) {
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "R&C Generator",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = CooperativePrimary,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                            Text(
                                text = if (isEn) "Milk Society Audit Report Generator" else "வரவு செலவு தணிக்கை அறிக்கை",
                                fontSize = 12.sp,
                                fontFamily = if (isEn) null else TamilFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 2.dp)
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                            // Society Switcher Header in Drawer
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isEn) "ACTIVE SOCIETY:" else "நடப்பு சங்கம்:",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "${societiesList.size} ${if (isEn) "Societies" else "சங்கங்கள்"}",
                                    fontSize = 10.sp,
                                    color = CooperativePrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.AccountBalance, contentDescription = null, tint = CooperativePrimary)
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = projectData.profile.societyCode,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp
                                        )
                                        Text(
                                            text = if (isEn) projectData.profile.societyNameEn else projectData.profile.societyNameTa,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            fontFamily = if (isEn) null else TamilFontFamily
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                            val navItems = listOf(
                                Triple("dashboard", if (isEn) "Dashboard" else "முகப்பு (Dashboard)", Icons.Default.Dashboard),
                                Triple("society_setup", if (isEn) "Society Setup" else "சங்க விவரங்கள் (Setup)", Icons.Default.AccountBalance),
                                Triple("previous_year", if (isEn) "Previous Year Data" else "கடந்த ஆண்டு (Prev Year)", Icons.Default.History),
                                Triple("milk_data", if (isEn) "Milk Purchase & Sales" else "பால் வரவு/செலவு (Milk)", Icons.Default.LocalDrink),
                                Triple("day_book_credit", if (isEn) "Day Book Part 1 (Credit)" else "நாள் குறிப்பேடு வரவு (Credit)", Icons.Default.AddCircleOutline),
                                Triple("day_book_debit", if (isEn) "Day Book Part 2 (Debit)" else "நாள் குறிப்பேடு செலவு (Debit)", Icons.Default.RemoveCircleOutline),
                                Triple("union_account", if (isEn) "Union Account & Deductions" else "ஒன்றியக் கணக்கு (Union)", Icons.Default.Business),
                                Triple("bank_tie_out", if (isEn) "Bank & Cash Tie-out" else "வங்கி & ரொக்கம் (Bank)", Icons.Default.AccountBalanceWallet),
                                Triple("rc_statement", if (isEn) "Full R&C Statement" else "R&C முழு அறிக்கை (Statement)", Icons.Default.Description),
                                Triple("schedules", if (isEn) "Supporting Schedules" else "துணை அட்டவணைகள் (Schedules)", Icons.AutoMirrored.Filled.ViewList),
                                Triple("audit_checks", if (isEn) "Audit Verification Checks" else "தணிக்கை சோதனைகள் (Checks)", Icons.Default.Verified),
                                Triple("posting_rules", if (isEn) "Posting Rules Table" else "விதிகள் மேலாண்மை (Rules)", Icons.Default.Settings)
                            )

                            navItems.forEach { (route, label, icon) ->
                                NavigationDrawerItem(
                                    icon = { Icon(icon, contentDescription = null) },
                                    label = { Text(label, fontFamily = if (isEn) null else TamilFontFamily, fontSize = 12.5.sp) },
                                    selected = currentRoute == route,
                                    onClick = {
                                        navController.navigate(route) {
                                            popUpTo("dashboard") { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                            }
                            Spacer(Modifier.height(24.dp))
                        }
                    }
                ) {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            TopAppBar(
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showSocietyMenu = true }
                                    ) {
                                        Column(modifier = Modifier.weight(1f, fill = false)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = projectData.profile.societyCode.ifBlank { "SELECT SOCIETY" },
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Icon(
                                                    Icons.Default.ArrowDropDown,
                                                    contentDescription = "Switch Society",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Text(
                                                text = getScreenTitle(currentRoute, isEn),
                                                fontSize = 11.sp,
                                                color = Color.White.copy(alpha = 0.9f),
                                                fontFamily = if (isEn) null else TamilFontFamily,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        // Society Selector Dropdown Menu
                                        DropdownMenu(
                                            expanded = showSocietyMenu,
                                            onDismissRequest = { showSocietyMenu = false }
                                        ) {
                                            Text(
                                                text = if (isEn) "SWITCH SOCIETY" else "சங்கத்தை தேர்ந்தெடுக்கவும்",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Gray,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                            )
                                            societiesList.forEach { soc ->
                                                val isSelected = soc.profile.id == projectData.profile.id
                                                DropdownMenuItem(
                                                    text = {
                                                        Column {
                                                            Text(
                                                                text = soc.profile.societyCode,
                                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                                color = if (isSelected) CooperativePrimary else Color.Black
                                                            )
                                                            Text(
                                                                text = if (isEn) soc.profile.societyNameEn else soc.profile.societyNameTa,
                                                                fontSize = 11.sp,
                                                                color = Color.DarkGray,
                                                                fontFamily = if (isEn) null else TamilFontFamily
                                                            )
                                                        }
                                                    },
                                                    leadingIcon = {
                                                        if (isSelected) {
                                                            Icon(Icons.Default.Check, contentDescription = null, tint = CooperativePrimary)
                                                        } else {
                                                            Icon(Icons.Default.AccountBalance, contentDescription = null, tint = Color.LightGray)
                                                        }
                                                    },
                                                    onClick = {
                                                        viewModel.switchSociety(soc.profile.id)
                                                        showSocietyMenu = false
                                                    }
                                                )
                                            }
                                            HorizontalDivider()
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = if (isEn) "+ Add New Society" else "+ புதிய சங்கம் சேர்க்க",
                                                        fontWeight = FontWeight.Bold,
                                                        color = CooperativePrimary,
                                                        fontFamily = if (isEn) null else TamilFontFamily
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(Icons.Default.Add, contentDescription = null, tint = CooperativePrimary)
                                                },
                                                onClick = {
                                                    showSocietyMenu = false
                                                    showAddSocietyDialog = true
                                                }
                                            )
                                        }
                                    }
                                },
                                navigationIcon = {
                                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onPrimary)
                                    }
                                },
                                actions = {
                                    // Language Toggle Button: English / தமிழ் (Compact)
                                    FilledTonalButton(
                                        onClick = { viewModel.toggleLanguage() },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = Color.White.copy(alpha = 0.2f),
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text(
                                            text = if (isEn) "தமிழ்" else "ENG",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    IconButton(onClick = { viewModel.exportAndSharePdf(this@MainActivity) }) {
                                        Icon(Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.onPrimary)
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = CooperativePrimary,
                                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        },
                        bottomBar = {
                            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                                    label = { Text(if (isEn) "Dashboard" else "முகப்பு", fontFamily = if (isEn) null else TamilFontFamily, fontSize = 10.sp) },
                                    selected = currentRoute == "dashboard",
                                    onClick = { navController.navigate("dashboard") }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Description, contentDescription = null) },
                                    label = { Text("R&C", fontSize = 10.sp) },
                                    selected = currentRoute == "rc_statement",
                                    onClick = { navController.navigate("rc_statement") }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.AutoMirrored.Filled.ViewList, contentDescription = null) },
                                    label = { Text(if (isEn) "Schedules" else "அட்டவணை", fontFamily = if (isEn) null else TamilFontFamily, fontSize = 10.sp) },
                                    selected = currentRoute == "schedules",
                                    onClick = { navController.navigate("schedules") }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Verified, contentDescription = null) },
                                    label = { Text(if (isEn) "Checks" else "சோதனை", fontFamily = if (isEn) null else TamilFontFamily, fontSize = 10.sp) },
                                    selected = currentRoute == "audit_checks",
                                    onClick = { navController.navigate("audit_checks") }
                                )
                            }
                        }
                    ) { paddingValues ->
                        NavHost(
                            navController = navController,
                            startDestination = "dashboard",
                            modifier = Modifier.padding(paddingValues)
                        ) {
                            composable("dashboard") {
                                DashboardScreen(viewModel = viewModel, onNavigateTo = { navController.navigate(it) })
                            }
                            composable("society_setup") {
                                SocietySetupScreen(viewModel = viewModel)
                            }
                            composable("previous_year") {
                                PreviousYearScreen(viewModel = viewModel)
                            }
                            composable("milk_data") {
                                MilkDataScreen(viewModel = viewModel)
                            }
                            composable("day_book_credit") {
                                DayBookCreditScreen(viewModel = viewModel)
                            }
                            composable("day_book_debit") {
                                DayBookDebitScreen(viewModel = viewModel)
                            }
                            composable("union_account") {
                                UnionAccountScreen(viewModel = viewModel)
                            }
                            composable("bank_tie_out") {
                                BankTieOutScreen(viewModel = viewModel)
                            }
                            composable("rc_statement") {
                                RCStatementScreen(viewModel = viewModel)
                            }
                            composable("schedules") {
                                SchedulesScreen(viewModel = viewModel)
                            }
                            composable("audit_checks") {
                                AuditChecksScreen(viewModel = viewModel)
                            }
                            composable("posting_rules") {
                                PostingRulesScreen(viewModel = viewModel)
                            }
                        }
                    }
                }

                // Add New Society Dialog
                if (showAddSocietyDialog) {
                    var newCode by remember { mutableStateOf("") }
                    var newNameEn by remember { mutableStateOf("") }
                    var newNameTa by remember { mutableStateOf("") }
                    var newVillage by remember { mutableStateOf("") }
                    var newUnion by remember { mutableStateOf("") }
                    var newFy by remember { mutableStateOf("2024-2025") }

                    AlertDialog(
                        onDismissRequest = { showAddSocietyDialog = false },
                        title = {
                            Text(
                                text = if (isEn) "Add New Milk Cooperative Society" else "புதிய கூட்டுறவு சங்கம் சேர்க்க",
                                fontFamily = if (isEn) null else TamilFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Column(
                                modifier = Modifier.verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = newCode,
                                    onValueChange = { newCode = it },
                                    label = { Text(if (isEn) "Society Code (e.g. TPD 728)" else "சங்க குறியீடு (e.g. TPD 728)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = newNameEn,
                                    onValueChange = { newNameEn = it },
                                    label = { Text("Society Name (English)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = newNameTa,
                                    onValueChange = { newNameTa = it },
                                    label = { Text("சங்கத்தின் பெயர் (தமிழ்)", fontFamily = TamilFontFamily) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = newVillage,
                                    onValueChange = { newVillage = it },
                                    label = { Text(if (isEn) "Village / Town" else "கிராமம் / ஊர்") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = newUnion,
                                    onValueChange = { newUnion = it },
                                    label = { Text(if (isEn) "District Milk Union" else "மாவட்ட பால் ஒன்றியம்") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = newFy,
                                    onValueChange = { newFy = it },
                                    label = { Text(if (isEn) "Financial Year" else "நிதி ஆண்டு (e.g. 2024-2025)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    if (newCode.isNotBlank()) {
                                        viewModel.addNewSociety(
                                            code = newCode.trim(),
                                            nameEn = newNameEn.ifBlank { "Primary Milk Producers Cooperative Society" },
                                            nameTa = newNameTa.ifBlank { "தொடக்க பால் உற்பத்தியாளர்கள் கூட்டுறவு சங்கம்" },
                                            villageEn = newVillage,
                                            villageTa = newVillage,
                                            unionEn = newUnion,
                                            unionTa = newUnion,
                                            financialYear = newFy
                                        )
                                        showAddSocietyDialog = false
                                    }
                                }
                            ) {
                                Text(if (isEn) "Create Society" else "சங்கம் உருவாக்கு", fontFamily = if (isEn) null else TamilFontFamily)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showAddSocietyDialog = false }) {
                                Text(if (isEn) "Cancel" else "ரத்து")
                            }
                        }
                    )
                }
            }
        }
    }

    private fun getScreenTitle(route: String, isEn: Boolean): String {
        return when (route) {
            "dashboard" -> if (isEn) "Dashboard" else "முகப்பு"
            "society_setup" -> if (isEn) "Society Setup" else "சங்க விவரங்கள்"
            "previous_year" -> if (isEn) "Previous Year Data" else "கடந்த ஆண்டு ஒப்பீடு"
            "milk_data" -> if (isEn) "Milk Purchase & Sales" else "பால் வரவு செலவு"
            "day_book_credit" -> if (isEn) "Day Book Credit (Part 1)" else "நாள் குறிப்பேடு வரவு"
            "day_book_debit" -> if (isEn) "Day Book Debit (Part 2)" else "நாள் குறிப்பேடு செலவு"
            "union_account" -> if (isEn) "Union Account" else "ஒன்றியக் கணக்கு"
            "bank_tie_out" -> if (isEn) "Bank & Cash" else "வங்கி & ரொக்கம்"
            "rc_statement" -> if (isEn) "R&C Full Statement" else "R&C முழு அறிக்கை"
            "schedules" -> if (isEn) "Supporting Schedules" else "துணை அட்டவணைகள்"
            "audit_checks" -> if (isEn) "Audit Verification Checks" else "தணிக்கை சோதனைகள்"
            "posting_rules" -> if (isEn) "Posting Rules Table" else "விதிகள் மேலாண்மை"
            else -> "R&C Generator"
        }
    }
}
