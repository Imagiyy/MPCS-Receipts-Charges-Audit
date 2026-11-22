package com.audit.rcgenerator.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audit.rcgenerator.domain.model.AppLanguage
import com.audit.rcgenerator.domain.model.AuditStatus
import com.audit.rcgenerator.domain.model.SavedHeadOption
import com.audit.rcgenerator.ui.theme.BalanceGreen
import com.audit.rcgenerator.ui.theme.CooperativePrimary
import com.audit.rcgenerator.ui.theme.ErrorRed
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.theme.WarningAmber

@Composable
fun MoneyInputField(
    labelEn: String,
    labelTa: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isNegativeAllowed: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = { newVal ->
            // Filter numbers and decimal
            val filtered = if (isNegativeAllowed) {
                newVal.filter { it.isDigit() || it == '.' || it == '-' }
            } else {
                newVal.filter { it.isDigit() || it == '.' }
            }
            onValueChange(filtered)
        },
        label = {
            Column {
                Text(
                    text = labelTa,
                    fontFamily = TamilFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = labelEn,
                    fontSize = 9.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        prefix = { Text("₹ ", fontWeight = FontWeight.Bold) }
    )
}

@Composable
fun QuantityInputField(
    labelEn: String,
    labelTa: String,
    unit: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { newVal ->
            val filtered = newVal.filter { it.isDigit() || it == '.' }
            onValueChange(filtered)
        },
        label = {
            Column {
                Text(
                    text = labelTa,
                    fontFamily = TamilFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = labelEn,
                    fontSize = 9.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier.fillMaxWidth(),
        suffix = { Text(unit, fontWeight = FontWeight.SemiBold) }
    )
}

@Composable
fun StatusBadge(status: AuditStatus, modifier: Modifier = Modifier) {
    val (bgColor, textColor, text) = when (status) {
        AuditStatus.PASS -> Triple(Color(0xFFE8F5E9), BalanceGreen, "PASS (சரி)")
        AuditStatus.WARNING -> Triple(Color(0xFFFFF3E0), WarningAmber, "WARNING (கவனம்)")
        AuditStatus.FAIL -> Triple(Color(0xFFFFEBEE), ErrorRed, "FAIL (தவறு)")
    }

    Box(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = TamilFontFamily
        )
    }
}

@Composable
fun SectionHeader(
    titleTa: String,
    titleEn: String,
    isEn: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(
            text = if (isEn) titleEn else titleTa,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            fontFamily = if (isEn) null else TamilFontFamily,
            softWrap = true
        )
        Text(
            text = if (isEn) titleTa else titleEn,
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = if (isEn) TamilFontFamily else null,
            softWrap = true
        )
    }
}

@Composable
fun SectionSaveButton(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CooperativePrimary,
            contentColor = Color.White
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Text(
            text = title,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = TamilFontFamily
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedHeadDropdownSelector(
    options: List<SavedHeadOption>,
    onSelectOption: (SavedHeadOption) -> Unit,
    isEn: Boolean = true,
    modifier: Modifier = Modifier,
    label: String? = null,
    initialSelectedText: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedText by remember(initialSelectedText) { mutableStateOf(initialSelectedText) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            readOnly = true,
            label = {
                Text(
                    text = label ?: (if (isEn) "Pick from Saved Debtors/Creditors" else "சேமிக்கப்பட்ட தலைப்புகள் (Debtors/Creditors)"),
                    fontFamily = if (isEn) null else TamilFontFamily,
                    fontSize = 11.5.sp
                )
            },
            placeholder = {
                Text(
                    text = if (isEn) "-- Choose existing account head --" else "-- சேமிக்கப்பட்ட தலைப்பைத் தேர்ந்தெடுக்கவும் --",
                    fontSize = 11.sp,
                    fontFamily = if (isEn) null else TamilFontFamily
                )
            },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 280.dp)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = option.fullLabel(if (isEn) AppLanguage.ENGLISH else AppLanguage.TAMIL),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                fontFamily = if (isEn) null else TamilFontFamily
                            )
                            if (!isEn && option.nameEn.isNotBlank()) {
                                Text(
                                    text = option.nameEn,
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    },
                    onClick = {
                        selectedText = option.displayName(if (isEn) AppLanguage.ENGLISH else AppLanguage.TAMIL)
                        expanded = false
                        onSelectOption(option)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedHeadDropdownSelector(
    heads: List<SavedHeadOption>,
    selectedHeadName: String = "",
    onHeadSelected: (SavedHeadOption) -> Unit,
    label: String? = null,
    isEn: Boolean = true,
    modifier: Modifier = Modifier
) {
    SavedHeadDropdownSelector(
        options = heads,
        onSelectOption = onHeadSelected,
        isEn = isEn,
        modifier = modifier,
        label = label,
        initialSelectedText = selectedHeadName
    )
}

