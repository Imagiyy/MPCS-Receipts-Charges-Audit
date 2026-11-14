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
    val isEn = appLanguage == AppLanguage.ENGLISH
    val profile = projectData.profile

    var nameTa by remember(profile) { mutableStateOf(profile.societyNameTa) }
    var nameEn by remember(profile) { mutableStateOf(profile.societyNameEn) }
    var code by remember(profile) { mutableStateOf(profile.societyCode) }
    var villageTa by remember(profile) { mutableStateOf(profile.villageTa) }
    var villageEn by remember(profile) { mutableStateOf(profile.villageEn) }
    var unionTa by remember(profile) { mutableStateOf(profile.unionTa) }
    var unionEn by remember(profile) { mutableStateOf(profile.unionEn) }
    var fy by remember(profile) { mutableStateOf(profile.financialYear) }
    var prevFy by remember(profile) { mutableStateOf(profile.previousFinancialYear) }
    var auditorName by remember(profile) { mutableStateOf(profile.auditorName) }
    var auditorDesigTa by remember(profile) { mutableStateOf(profile.auditorDesignationTa) }
    var auditorDesigEn by remember(profile) { mutableStateOf(profile.auditorDesignationEn) }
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
            titleTa = "சங்க விவரங்கள் (Society Setup)",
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                label = { Text("சங்க குறியீடு (e.g. TPD 728)") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = auditDate,
                onValueChange = { auditDate = it },
                label = { Text("தணிக்கை நாள் (Audit Date)") },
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
                label = { Text("கிராமம் / ஊர் (தமிழ்)", fontFamily = TamilFontFamily) },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = villageEn,
                onValueChange = { villageEn = it },
                label = { Text("Village (English)") },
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = fy,
                onValueChange = { fy = it },
                label = { Text("நடப்பு தணிக்கை ஆண்டு") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = prevFy,
                onValueChange = { prevFy = it },
                label = { Text("கடந்த ஒப்பீட்டு ஆண்டு") },
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        Text(
            text = if (isEn) "Auditor Credentials" else "தணிக்கையாளர் விவரங்கள் (Auditor Credentials)",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            fontFamily = if (isEn) null else TamilFontFamily
        )

        OutlinedTextField(
            value = auditorName,
            onValueChange = { auditorName = it },
            label = { Text("தணிக்கையாளர் பெயர் (Auditor Name)") },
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
        }

        Spacer(modifier = Modifier.height(10.dp))
        SectionSaveButton(
            title = if (isEn) "✓ Save & Validate Society Profile" else "✓ சங்க விவரங்களை சரிபார்த்து சேமி (Save Profile)",
            onClick = {
                if (code.isBlank()) {
                    viewModel.showMessage(if (isEn) "Society code cannot be blank" else "சங்க குறியீடு காலியாக இருக்கக்கூடாது")
                    return@SectionSaveButton
                }
                viewModel.updateProfile(
                    profile.copy(
                        societyNameTa = nameTa,
                        societyNameEn = nameEn,
                        societyCode = code,
                        villageTa = villageTa,
                        villageEn = villageEn,
                        unionTa = unionTa,
                        unionEn = unionEn,
                        financialYear = fy,
                        previousFinancialYear = prevFy,
                        auditorName = auditorName,
                        auditorDesignationTa = auditorDesigTa,
                        auditorDesignationEn = auditorDesigEn,
                        auditDate = auditDate
                    )
                )
                viewModel.showMessage(
                    if (isEn) "✓ Society profile validated & saved successfully"
                    else "✓ சங்க விவரங்கள் சரிபார்க்கப்பட்டு வெற்றிகரமாக சேமிக்கப்பட்டது"
                )
            }
        )
    }
}

