package com.audit.rcgenerator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audit.rcgenerator.domain.model.AppLanguage
import com.audit.rcgenerator.domain.model.AuditStrings
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.components.SectionSaveButton
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun SocietySetupScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val projectData by viewModel.projectData.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val strings = AuditStrings.get(appLanguage)
    val isEn = appLanguage == AppLanguage.ENGLISH
    val profile = projectData.profile

    var nameTa by remember(profile) { mutableStateOf(profile.societyNameTa) }
    var nameEn by remember(profile) { mutableStateOf(profile.societyNameEn) }
    var nameHi by remember(profile) { mutableStateOf(profile.societyNameHi) }
    var code by remember(profile) { mutableStateOf(profile.societyCode) }
    var villageTa by remember(profile) { mutableStateOf(profile.villageTa) }
    var villageEn by remember(profile) { mutableStateOf(profile.villageEn) }
    var villageHi by remember(profile) { mutableStateOf(profile.villageHi) }
    var unionTa by remember(profile) { mutableStateOf(profile.unionTa) }
    var unionEn by remember(profile) { mutableStateOf(profile.unionEn) }
    var unionHi by remember(profile) { mutableStateOf(profile.unionHi) }
    var fy by remember(profile) { mutableStateOf(profile.financialYear) }
    var prevFy by remember(profile) { mutableStateOf(profile.previousFinancialYear) }
    var auditorName by remember(profile) { mutableStateOf(profile.auditorName) }
    var auditorDesigTa by remember(profile) { mutableStateOf(profile.auditorDesignationTa) }
    var auditorDesigEn by remember(profile) { mutableStateOf(profile.auditorDesignationEn) }
    var auditorDesigHi by remember(profile) { mutableStateOf(profile.auditorDesignationHi) }
    var auditDate by remember(profile) { mutableStateOf(profile.auditDate) }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            titleTa = "${strings.societySetup} (Society Setup)",
            titleEn = "Enter cooperative society profile and audit credentials",
            isEn = isEn
        )

        OutlinedTextField(
            value = nameTa,
            onValueChange = { nameTa = it },
            label = { Text("சங்கத்தின் பெயர் (தமிழ்)", fontFamily = TamilFontFamily) },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = nameEn,
            onValueChange = { nameEn = it },
            label = { Text("Society Name (English)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = nameHi,
            onValueChange = { nameHi = it },
            label = { Text("समिति का नाम (हिन्दी)") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                label = { Text("${strings.societyCode} (e.g. TPD 728)") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = auditDate,
                onValueChange = { auditDate = it },
                label = { Text("${strings.auditDate}") },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = villageTa,
                onValueChange = { villageTa = it },
                label = { Text("கிராமம் (தமிழ்)", fontFamily = TamilFontFamily) },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = villageEn,
                onValueChange = { villageEn = it },
                label = { Text("Village (English)") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = villageHi,
                onValueChange = { villageHi = it },
                label = { Text("ग्राम (हिन्दी)") },
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = unionTa,
            onValueChange = { unionTa = it },
            label = { Text("மாவட்ட பால் ஒன்றியம் (தமிழ்)", fontFamily = TamilFontFamily) },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = unionEn,
            onValueChange = { unionEn = it },
            label = { Text("District Milk Union (English)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = unionHi,
            onValueChange = { unionHi = it },
            label = { Text("जिला दुग्ध संघ (हिन्दी)") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = fy,
                onValueChange = { fy = it },
                label = { Text(strings.financialYear) },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = prevFy,
                onValueChange = { prevFy = it },
                label = { Text(strings.previousFinancialYear) },
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        Text(
            text = "${strings.auditorName} & ${strings.auditorDesignation}",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            fontFamily = if (isEn) null else TamilFontFamily
        )

        OutlinedTextField(
            value = auditorName,
            onValueChange = { auditorName = it },
            label = { Text(strings.auditorName) },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = auditorDesigTa,
                onValueChange = { auditorDesigTa = it },
                label = { Text("பதவி (தமிழ்)", fontFamily = TamilFontFamily) },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = auditorDesigEn,
                onValueChange = { auditorDesigEn = it },
                label = { Text("Designation (English)") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = auditorDesigHi,
                onValueChange = { auditorDesigHi = it },
                label = { Text("पदनाम (हिन्दी)") },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        SectionSaveButton(
            title = "✓ ${strings.save}",
            onClick = {
                if (code.isBlank()) {
                    viewModel.showMessage(if (isEn) "Society code cannot be blank" else "சங்க குறியீடு காலியாக இருக்கக்கூடாது")
                    return@SectionSaveButton
                }
                viewModel.updateProfile(
                    profile.copy(
                        societyNameTa = nameTa,
                        societyNameEn = nameEn,
                        societyNameHi = nameHi,
                        societyCode = code,
                        villageTa = villageTa,
                        villageEn = villageEn,
                        villageHi = villageHi,
                        unionTa = unionTa,
                        unionEn = unionEn,
                        unionHi = unionHi,
                        financialYear = fy,
                        previousFinancialYear = prevFy,
                        auditorName = auditorName,
                        auditorDesignationTa = auditorDesigTa,
                        auditorDesignationEn = auditorDesigEn,
                        auditorDesignationHi = auditorDesigHi,
                        auditDate = auditDate
                    )
                )
                viewModel.showMessage("✓ ${strings.savedSuccessfully}")
            }
        )
    }
}

