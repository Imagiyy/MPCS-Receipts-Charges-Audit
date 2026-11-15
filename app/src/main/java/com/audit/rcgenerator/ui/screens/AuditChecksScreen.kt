package com.audit.rcgenerator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audit.rcgenerator.domain.model.AppLanguage
import com.audit.rcgenerator.domain.model.AuditObservation
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.components.StatusBadge
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.theme.WarningAmber
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun AuditChecksScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val validation by viewModel.validationSummary.collectAsState()
    val projectData by viewModel.projectData.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val isEn = appLanguage == AppLanguage.ENGLISH
    val observations = projectData.observations

    var showAddObsDialog by remember { mutableStateOf(false) }
    var newObsTa by remember { mutableStateOf("") }
    var newObsEn by remember { mutableStateOf("") }
    var newRemarkTa by remember { mutableStateOf("") }
    var newRemarkEn by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            titleTa = "தானியங்கி தணிக்கை சோதனைகள் (Audit Check Report)",
            titleEn = "Automated verification against Rules 1 to 10 and YoY variance threshold",
            isEn = isEn
        )

        // Rules 1 to 10
        val results = validation?.results ?: emptyList()
        results.forEach { check ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Rule ${check.ruleNumber}: ${check.ruleName(appLanguage)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = if (appLanguage == AppLanguage.TAMIL) TamilFontFamily else null,
                            modifier = Modifier.weight(1f)
                        )
                        StatusBadge(status = check.status)
                    }
                    Text(
                        text = if (appLanguage == AppLanguage.TAMIL) check.ruleNameEn else check.ruleNameTa,
                        fontSize = 10.sp,
                        color = Color.Gray,
                        fontFamily = if (appLanguage == AppLanguage.TAMIL) null else TamilFontFamily,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Text(
                        text = check.details(appLanguage),
                        fontSize = 11.sp,
                        fontFamily = if (appLanguage == AppLanguage.TAMIL) TamilFontFamily else null,
                        color = Color(0xFF263238)
                    )
                    Text(
                        text = if (appLanguage == AppLanguage.TAMIL) check.detailsEn else check.detailsTa,
                        fontSize = 9.5.sp,
                        fontFamily = if (appLanguage == AppLanguage.TAMIL) null else TamilFontFamily,
                        color = Color.DarkGray
                    )
                }
            }
        }

        // Year-on-Year Variance Section
        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        Text(
            text = if (isEn) "Year-on-Year Variance Analysis (YoY > 25% Flagged)" else "ஆண்டு வாரியான மாறுபாடு பகுப்பாய்வு (YoY Variance > 25% Flagged)",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            fontFamily = if (isEn) null else TamilFontFamily
        )

        val yoyList = validation?.yoyVariances ?: emptyList()
        yoyList.filter { it.isFlagged }.forEach { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Flag, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.lineName(appLanguage),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = if (appLanguage == AppLanguage.TAMIL) TamilFontFamily else null
                        )
                        Text(
                            text = "Current: ₹ ${item.currentYearAmount}  |  Previous: ₹ ${item.previousYearAmount}  |  Variance: ${item.percentageChange}",
                            fontSize = 10.5.sp
                        )
                        Text(
                            text = item.flagReason(appLanguage),
                            fontSize = 10.sp,
                            color = WarningAmber,
                            fontFamily = if (appLanguage == AppLanguage.TAMIL) TamilFontFamily else null
                        )
                    }
                }
            }
        }

        // Audit Observations Section
        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = when (appLanguage) {
                        AppLanguage.TAMIL -> "தணிக்கை குறிப்புகள் (Auditor's Observations)"
                        AppLanguage.HINDI -> "लेखा परीक्षा टिप्पणियाँ (Auditor's Observations)"
                        AppLanguage.ENGLISH -> "Auditor's Observations"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = if (appLanguage == AppLanguage.TAMIL) TamilFontFamily else null
                )
                Text("Editable audit notes and compliance points", fontSize = 10.sp, color = Color.Gray)
            }
            IconButton(onClick = { showAddObsDialog = true }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Observation")
            }
        }

        observations.forEach { obs ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "${obs.sNo}. ${obs.observation(appLanguage)}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = if (appLanguage == AppLanguage.TAMIL) TamilFontFamily else null
                    )
                    Text(
                        text = if (appLanguage == AppLanguage.TAMIL) obs.observationEn else obs.observationTa,
                        fontSize = 9.5.sp,
                        color = Color.DarkGray,
                        fontFamily = if (appLanguage == AppLanguage.TAMIL) null else TamilFontFamily
                    )
                    if (obs.auditorRemark(appLanguage).isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Action: ${obs.auditorRemark(appLanguage)}",
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = if (appLanguage == AppLanguage.TAMIL) TamilFontFamily else null
                        )
                    }
                }
            }
        }
    }

    if (showAddObsDialog) {
        AlertDialog(
            onDismissRequest = { showAddObsDialog = false },
            title = { Text("புதிய தணிக்கை குறிப்பு (Add Observation)", fontFamily = TamilFontFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newObsTa,
                        onValueChange = { newObsTa = it },
                        label = { Text("குறிப்பு (தமிழ்)", fontFamily = TamilFontFamily) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newObsEn,
                        onValueChange = { newObsEn = it },
                        label = { Text("Observation (English)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newRemarkTa,
                        onValueChange = { newRemarkTa = it },
                        label = { Text("தணிக்கையாளர் முடிவு (தமிழ்)", fontFamily = TamilFontFamily) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newObsTa.isNotBlank() || newObsEn.isNotBlank()) {
                        val obs = AuditObservation(
                            id = "OBS_${System.currentTimeMillis()}",
                            sNo = observations.size + 1,
                            observationTa = newObsTa.ifBlank { newObsEn },
                            observationEn = newObsEn.ifBlank { newObsTa },
                            auditorRemarkTa = newRemarkTa,
                            auditorRemarkEn = newRemarkEn
                        )
                        viewModel.addObservation(obs)
                    }
                    showAddObsDialog = false
                }) {
                    Text("சேர் (Add)", fontFamily = TamilFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddObsDialog = false }) {
                    Text("ரத்து (Cancel)", fontFamily = TamilFontFamily)
                }
            }
        )
    }
}

