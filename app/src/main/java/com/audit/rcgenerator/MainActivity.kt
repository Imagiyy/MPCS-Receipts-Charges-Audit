package com.audit.rcgenerator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import com.audit.rcgenerator.domain.model.AuditStrings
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
                var showExportDialog by remember { mutableStateOf(false) }

                val pdfSaveLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("application/pdf")
                ) { uri ->
                    uri?.let { viewModel.writePdfToUri(this@MainActivity, it) }
                }

                val excelSaveLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("application/vnd.ms-excel")
                ) { uri ->
                    uri?.let { viewModel.writeExcelToUri(this@MainActivity, it) }
                }

                LaunchedEffect(uiMessage) {
                    uiMessage?.let {
                        snackbarHostState.showSnackbar(it)
                        viewModel.clearMessage()
                    }
                }

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: "dashboard"

                val isEn = appLanguage == AppLanguage.ENGLISH
                val s = AuditStrings.get(appLanguage)
                val langFontFamily = if (appLanguage == AppLanguage.TAMIL) TamilFontFamily else null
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
                                text = s.appTitle,
                                fontSize = 12.sp,
                                fontFamily = langFontFamily,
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
                                    text = when (appLanguage) {
                                        AppLanguage.ENGLISH -> "ACTIVE SOCIETY:"
                                        AppLanguage.TAMIL -> "நடப்பு சங்கம்:"
                                        AppLanguage.HINDI -> "सक्रिय समिति:"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "${societiesList.size} ${when (appLanguage) {
                                        AppLanguage.ENGLISH -> "Societies"
                                        AppLanguage.TAMIL -> "சங்கங்கள்"
                                        AppLanguage.HINDI -> "समितियां"
                                    }}",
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
                                            text = projectData.profile.societyName(appLanguage),
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            fontFamily = langFontFamily
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                            val navItems = listOf(
                                Triple("dashboard", s.dashboard, Icons.Default.Dashboard),
                                Triple("society_setup", s.societySetup, Icons.Default.AccountBalance),
                                Triple("previous_year", s.previousYear, Icons.Default.History),
                                Triple("milk_data", s.milkData, Icons.Default.LocalDrink),
                                Triple("day_book_credit", s.dayBookPart1, Icons.Default.AddCircleOutline),
                                Triple("day_book_debit", s.dayBookPart2, Icons.Default.RemoveCircleOutline),
                                Triple("union_account", s.unionAccount, Icons.Default.Business),
                                Triple("bank_tie_out", s.bankAndCash, Icons.Default.AccountBalanceWallet),
                                Triple("rc_statement", s.rcStatement, Icons.Default.Description),
                                Triple("schedules", s.schedules, Icons.AutoMirrored.Filled.ViewList),
                                Triple("audit_checks", s.auditChecks, Icons.Default.Verified),
                                Triple("posting_rules", s.postingRules, Icons.Default.Settings)
                            )

                            navItems.forEach { (route, label, icon) ->
                                NavigationDrawerItem(
                                    icon = { Icon(icon, contentDescription = null) },
                                    label = { Text(label, fontFamily = langFontFamily, fontSize = 12.5.sp) },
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
                                                text = getScreenTitle(currentRoute, appLanguage),
                                                fontSize = 11.sp,
                                                color = Color.White.copy(alpha = 0.9f),
                                                fontFamily = langFontFamily,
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
                                                text = s.switchSociety.uppercase(),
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
                                                                text = soc.profile.societyName(appLanguage),
                                                                fontSize = 11.sp,
                                                                color = Color.DarkGray,
                                                                fontFamily = langFontFamily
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
                                                        text = "+ ${s.addNew}",
                                                        fontWeight = FontWeight.Bold,
                                                        color = CooperativePrimary,
                                                        fontFamily = langFontFamily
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
                                    // Language Toggle Button: 3-language cycle (தமிழ் -> English -> हिन्दी)
                                    FilledTonalButton(
                                        onClick = { viewModel.toggleLanguage() },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = Color.White.copy(alpha = 0.25f),
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text(
                                            text = when (appLanguage) {
                                                AppLanguage.TAMIL -> "தமிழ்"
                                                AppLanguage.ENGLISH -> "ENG"
                                                AppLanguage.HINDI -> "हिन्दी"
                                            },
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    IconButton(onClick = { showExportDialog = true }) {
                                        Icon(Icons.Default.Share, contentDescription = "Export / Share", tint = MaterialTheme.colorScheme.onPrimary)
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

                if (showExportDialog) {
                    val codeClean = projectData.profile.societyCode.replace(" ", "_")
                    val fyClean = projectData.profile.financialYear.replace("-", "_")
                    AlertDialog(
                        onDismissRequest = { showExportDialog = false },
                        title = {
                            Text(
                                text = s.exportReport,
                                fontWeight = FontWeight.Bold,
                                fontFamily = langFontFamily
                            )
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = when (appLanguage) {
                                        AppLanguage.ENGLISH -> "Choose how you want to save or share the official audit statement:"
                                        AppLanguage.TAMIL -> "தணிக்கை அறிக்கையை சாதனத்தில் சேமிக்க அல்லது செயலிகளுக்கு பகிர விருப்பத்தைத் தேர்ந்தெடுக்கவும்:"
                                        AppLanguage.HINDI -> "आधिकारिक लेखा परीक्षा विवरण को सहेजने अथवा साझा करने का विकल्प चुनें:"
                                    },
                                    fontSize = 12.5.sp,
                                    fontFamily = langFontFamily
                                )
                                HorizontalDivider()

                                // Option 1: Save PDF to Device / Google Drive (SAF location picker)
                                OutlinedButton(
                                    onClick = {
                                        showExportDialog = false
                                        pdfSaveLauncher.launch("RC_Statement_${codeClean}_${fyClean}.pdf")
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = s.savePdfToDevice,
                                        fontFamily = langFontFamily,
                                        fontSize = 12.5.sp
                                    )
                                }

                                // Option 2: Save Excel (.xls) to Device / Google Drive
                                OutlinedButton(
                                    onClick = {
                                        showExportDialog = false
                                        excelSaveLauncher.launch("RC_Statement_${codeClean}_${fyClean}.xls")
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = s.saveExcelToDevice,
                                        fontFamily = langFontFamily,
                                        fontSize = 12.5.sp
                                    )
                                }

                                // Option 3: Share PDF with other apps (WhatsApp, Gmail, etc.)
                                Button(
                                    onClick = {
                                        showExportDialog = false
                                        viewModel.exportAndSharePdf(this@MainActivity)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = when (appLanguage) {
                                            AppLanguage.ENGLISH -> "Share PDF to Apps (WhatsApp, Gmail...)"
                                            AppLanguage.TAMIL -> "செயலிகளுக்கு PDF பகிர் (Share PDF)"
                                            AppLanguage.HINDI -> "ऐप्स में PDF साझा करें (WhatsApp, Gmail...)"
                                        },
                                        fontFamily = langFontFamily,
                                        fontSize = 12.5.sp
                                    )
                                }

                                // Option 4: Share Excel with other apps
                                TextButton(
                                    onClick = {
                                        showExportDialog = false
                                        viewModel.exportAndShareExcel(this@MainActivity)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = when (appLanguage) {
                                            AppLanguage.ENGLISH -> "Share Excel (.xls) to Apps"
                                            AppLanguage.TAMIL -> "செயலிகளுக்கு Excel பகிர் (Share Excel)"
                                            AppLanguage.HINDI -> "ऐप्स में एक्सेल साझा करें"
                                        },
                                        fontFamily = langFontFamily,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        },
                        confirmButton = {},
                        dismissButton = {
                            TextButton(onClick = { showExportDialog = false }) {
                                Text(s.cancel, fontFamily = langFontFamily)
                            }
                        }
                    )
                }
            }
        }
    }

    private fun getScreenTitle(route: String, lang: AppLanguage): String {
        val s = AuditStrings.get(lang)
        return when (route) {
            "dashboard" -> s.dashboard
            "society_setup" -> s.societySetup
            "previous_year" -> s.previousYear
            "milk_data" -> s.milkData
            "day_book_credit" -> s.dayBookPart1
            "day_book_debit" -> s.dayBookPart2
            "union_account" -> s.unionAccount
            "bank_tie_out" -> s.bankAndCash
            "rc_statement" -> s.rcStatement
            "schedules" -> s.schedules
            "audit_checks" -> s.auditChecks
            "posting_rules" -> s.postingRules
            else -> s.rAndCGenerator
        }
    }
}
