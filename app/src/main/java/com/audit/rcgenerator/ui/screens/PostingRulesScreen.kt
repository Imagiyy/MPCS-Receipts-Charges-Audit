package com.audit.rcgenerator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audit.rcgenerator.domain.model.AppLanguage
import com.audit.rcgenerator.domain.model.BalanceEffect
import com.audit.rcgenerator.domain.model.PostingRule
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun PostingRulesScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val projectData by viewModel.projectData.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val isEn = appLanguage == AppLanguage.ENGLISH
    val rules = projectData.postingRules

    var editingRule by remember { mutableStateOf<PostingRule?>(null) }
    var editedTargetLine by remember { mutableStateOf("") }
    var editedEffect by remember { mutableStateOf(BalanceEffect.NONE) }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            titleTa = "கணக்கு தலைப்புகள் மற்றும் விதிகள் (Posting Rules Table)",
            titleEn = "Editable table mapping Account Head → R&C Line → Debtor/Creditor Balance Effect",
            isEn = isEn
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = "தணிக்கையாளர் தேவைக்கேற்ப தலைப்புகளின் இணைப்புகளையும் இருப்பின் மீதான தாக்கத்தையும் மாற்றியமைக்கலாம்.",
                fontSize = 11.5.sp,
                fontFamily = TamilFontFamily,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(12.dp)
            )
        }

        rules.forEach { rule ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        editingRule = rule
                        editedTargetLine = rule.defaultRcLine
                        editedEffect = rule.balanceEffect
                    },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${rule.headCode}: ${rule.headName(appLanguage)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = if (appLanguage == AppLanguage.TAMIL) TamilFontFamily else null
                        )
                        Text(
                            text = if (appLanguage == AppLanguage.TAMIL) rule.headNameEn else rule.headNameTa,
                            fontSize = 10.sp,
                            color = Color.DarkGray,
                            fontFamily = if (appLanguage == AppLanguage.TAMIL) null else TamilFontFamily
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "R&C Line: ${rule.rcLine(appLanguage)}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Effect: ${rule.balanceEffect.displayName(appLanguage)}",
                            fontSize = 10.sp,
                            color = Color.DarkGray,
                            fontFamily = if (appLanguage == AppLanguage.TAMIL) TamilFontFamily else null
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Rule",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    // Edit Rule Dialog
    editingRule?.let { rule ->
        AlertDialog(
            onDismissRequest = { editingRule = null },
            title = {
                Text(
                    text = "விதி திருத்தம்: ${rule.headNameTa}",
                    fontFamily = TamilFontFamily
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "குறியீடு: ${rule.headCode} (${rule.headNameEn})", fontSize = 11.sp)
                    OutlinedTextField(
                        value = editedTargetLine,
                        onValueChange = { editedTargetLine = it },
                        label = { Text("இணைக்கப்படும் R&C வரி (Target R&C Line)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(text = "இருப்பின் மீதான தாக்கம் (Balance Effect):", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    BalanceEffect.entries.forEach { effect ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { editedEffect = effect }
                        ) {
                            RadioButton(
                                selected = editedEffect == effect,
                                onClick = { editedEffect = effect }
                            )
                            Text(
                                text = effect.displayNameTa,
                                fontSize = 11.sp,
                                fontFamily = TamilFontFamily
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updatePostingRule(
                        rule.copy(
                            defaultRcLine = editedTargetLine,
                            balanceEffect = editedEffect
                        )
                    )
                    editingRule = null
                }) {
                    Text("சேமி (Save)", fontFamily = TamilFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingRule = null }) {
                    Text("ரத்து (Cancel)", fontFamily = TamilFontFamily)
                }
            }
        )
    }
}

