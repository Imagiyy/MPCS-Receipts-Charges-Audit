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
import com.audit.rcgenerator.ui.theme.BalanceGreen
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
    var editedSecondaryLine by remember { mutableStateOf("") }
    var editedEffects by remember { mutableStateOf(setOf<BalanceEffect>()) }
    var editedAffectsSch5 by remember { mutableStateOf(false) }
    var editedAffectsSch6 by remember { mutableStateOf(false) }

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
            titleEn = "Editable table mapping Account Head → Multiple R&C Lines → Debtor/Creditor Balance Effects",
            isEn = isEn
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(10.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isEn) "Multi-Place Posting Rules Engine:" else "பல இடங்களில் தாக்கம் ஏற்படுத்தும் பதிவு விதிகள்:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontFamily = if (isEn) null else TamilFontFamily
                )
                Text(
                    text = if (isEn)
                        "An account head can affect multiple places simultaneously (e.g. R&C Lines, Sundry Debtors Schedule 5, Sundry Creditors Schedule 6, and Union deductions)."
                    else
                        "தணிக்கையாளர் தேவைக்கேற்ப ஒரே கணக்குத் தலைப்பு பல இடங்களில் தாக்கம் ஏற்படுத்தலாம் (R&C வரிகள், அட்டவணை 5 வரவேண்டியவை, அட்டவணை 6 கொடுபட வேண்டியவை, ஒன்றிய பிடித்தங்கள்).",
                    fontSize = 11.5.sp,
                    fontFamily = if (isEn) null else TamilFontFamily,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        rules.forEach { rule ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        editingRule = rule
                        editedTargetLine = rule.defaultRcLine
                        editedSecondaryLine = rule.secondaryRcLine
                        editedEffects = rule.allEffects().toSet()
                        editedAffectsSch5 = rule.affectsSchedule5Debtors
                        editedAffectsSch6 = rule.affectsSchedule6Creditors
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
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${rule.headCode}: ${rule.headName(appLanguage)}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = if (appLanguage == AppLanguage.TAMIL) TamilFontFamily else null
                            )
                            if (rule.hasMultiplePlaces()) {
                                Surface(
                                    color = Color(0xFFE8F5E9),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = if (isEn) "Multi-Place" else "பல இடங்கள்",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BalanceGreen,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                        fontFamily = if (isEn) null else TamilFontFamily
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (appLanguage == AppLanguage.TAMIL) rule.headNameEn else rule.headNameTa,
                            fontSize = 10.sp,
                            color = Color.DarkGray,
                            fontFamily = if (appLanguage == AppLanguage.TAMIL) null else TamilFontFamily
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        // Target places / R&C Lines
                        val lines = rule.allTargetLines(appLanguage)
                        Text(
                            text = "${if (isEn) "Target Places / R&C Lines" else "R&C இனம் / இடங்கள்"}:",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        lines.forEach { line ->
                            Text(
                                text = "  • $line",
                                fontSize = 10.5.sp,
                                color = Color(0xFF1B5E20),
                                fontWeight = FontWeight.Medium
                            )
                        }

                        // Balance Effects
                        val effects = rule.allEffects()
                        Text(
                            text = "${if (isEn) "Balance Effects" else "இருப்பின் மீதான தாக்கம்"}:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.DarkGray,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        effects.forEach { effect ->
                            Text(
                                text = "  ✓ ${effect.displayName(appLanguage)}",
                                fontSize = 10.sp,
                                color = if (effect == BalanceEffect.NONE) Color.Gray else Color(0xFF0D47A1),
                                fontFamily = if (appLanguage == AppLanguage.TAMIL) TamilFontFamily else null
                            )
                        }
                    }

                    IconButton(onClick = {
                        editingRule = rule
                        editedTargetLine = rule.defaultRcLine
                        editedSecondaryLine = rule.secondaryRcLine
                        editedEffects = rule.allEffects().toSet()
                        editedAffectsSch5 = rule.affectsSchedule5Debtors
                        editedAffectsSch6 = rule.affectsSchedule6Creditors
                    }) {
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
    }

    // Edit Rule Dialog with Multi-Place & Multi-Effect Controls
    editingRule?.let { rule ->
        AlertDialog(
            onDismissRequest = { editingRule = null },
            title = {
                Text(
                    text = "${if (isEn) "Edit Posting Rule" else "விதி திருத்தம்"}: ${rule.headName(appLanguage)}",
                    fontFamily = if (isEn) null else TamilFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = "Code: ${rule.headCode} | Head: ${rule.headNameEn}", fontSize = 11.sp, color = Color.Gray)

                    // Target Place 1
                    OutlinedTextField(
                        value = editedTargetLine,
                        onValueChange = { editedTargetLine = it },
                        label = { Text(if (isEn) "Primary Target R&C Line" else "முதன்மை R&C வரி (Primary Line)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Target Place 2
                    OutlinedTextField(
                        value = editedSecondaryLine,
                        onValueChange = { editedSecondaryLine = it },
                        label = { Text(if (isEn) "Secondary Target / Additional Place" else "கூடுதல் இடம் / இரண்டாம் R&C வரி (Secondary Line)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider()

                    Text(
                        text = if (isEn) "Balance Effects (Select all that apply):" else "இருப்பின் மீதான தாக்கங்கள் (தேவையானவற்றை தேர்வு செய்க):",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )

                    listOf(
                        BalanceEffect.REDUCES_DEBTOR,
                        BalanceEffect.INCREASES_DEBTOR,
                        BalanceEffect.INCREASES_CREDITOR,
                        BalanceEffect.REDUCES_CREDITOR,
                        BalanceEffect.NONE
                    ).forEach { effect ->
                        val isChecked = editedEffects.contains(effect)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val newSet = editedEffects.toMutableSet()
                                    if (effect == BalanceEffect.NONE) {
                                        newSet.clear()
                                        newSet.add(BalanceEffect.NONE)
                                    } else {
                                        newSet.remove(BalanceEffect.NONE)
                                        if (isChecked) newSet.remove(effect) else newSet.add(effect)
                                    }
                                    editedEffects = newSet
                                }
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    val newSet = editedEffects.toMutableSet()
                                    if (effect == BalanceEffect.NONE) {
                                        newSet.clear()
                                        newSet.add(BalanceEffect.NONE)
                                    } else {
                                        newSet.remove(BalanceEffect.NONE)
                                        if (checked) newSet.add(effect) else newSet.remove(effect)
                                    }
                                    editedEffects = newSet
                                }
                            )
                            Text(
                                text = effect.displayName(appLanguage),
                                fontSize = 11.sp,
                                fontFamily = if (isEn) null else TamilFontFamily
                            )
                        }
                    }

                    HorizontalDivider()

                    Text(
                        text = if (isEn) "Schedule Links:" else "அட்டவணை இணைப்புகள்:",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { editedAffectsSch5 = !editedAffectsSch5 }
                    ) {
                        Checkbox(
                            checked = editedAffectsSch5,
                            onCheckedChange = { editedAffectsSch5 = it }
                        )
                        Text(
                            text = if (isEn) "Effects Schedule 5 (Sundry Debtors)" else "அட்டவணை 5 (வரவேண்டிய இனங்கள் அறிக்கை)",
                            fontSize = 11.sp,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { editedAffectsSch6 = !editedAffectsSch6 }
                    ) {
                        Checkbox(
                            checked = editedAffectsSch6,
                            onCheckedChange = { editedAffectsSch6 = it }
                        )
                        Text(
                            text = if (isEn) "Effects Schedule 6 (Sundry Creditors)" else "அட்டவணை 6 (கொடுபட வேண்டியது அறிக்கை)",
                            fontSize = 11.sp,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val targetList = mutableListOf<String>()
                    if (editedTargetLine.isNotBlank()) targetList.add(editedTargetLine.trim())
                    if (editedSecondaryLine.isNotBlank()) targetList.add(editedSecondaryLine.trim())
                    if (editedAffectsSch5) targetList.add("Schedule 5 (Sundry Debtors)")
                    if (editedAffectsSch6) targetList.add("Schedule 6 (Sundry Creditors)")

                    viewModel.updatePostingRule(
                        rule.copy(
                            defaultRcLine = editedTargetLine.trim(),
                            secondaryRcLine = editedSecondaryLine.trim(),
                            targetRcLines = targetList.distinct(),
                            balanceEffects = editedEffects.toList(),
                            balanceEffect = editedEffects.firstOrNull() ?: BalanceEffect.NONE,
                            affectsSchedule5Debtors = editedAffectsSch5,
                            affectsSchedule6Creditors = editedAffectsSch6
                        )
                    )
                    editingRule = null
                }) {
                    Text(if (isEn) "Save Rule" else "விதியை சேமி (Save)", fontFamily = if (isEn) null else TamilFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingRule = null }) {
                    Text(if (isEn) "Cancel" else "ரத்து (Cancel)", fontFamily = if (isEn) null else TamilFontFamily)
                }
            }
        )
    }
}
