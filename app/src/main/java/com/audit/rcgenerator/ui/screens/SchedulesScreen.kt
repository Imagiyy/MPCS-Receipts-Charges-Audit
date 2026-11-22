package com.audit.rcgenerator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audit.rcgenerator.domain.model.AppLanguage
import com.audit.rcgenerator.domain.model.ItemizedScheduleReport
import com.audit.rcgenerator.domain.model.MoneyUtils
import com.audit.rcgenerator.domain.model.ScheduleReport
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.theme.BalanceGreen
import com.audit.rcgenerator.ui.theme.CooperativePrimary
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun SchedulesScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val calcResult by viewModel.calculationResult.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val isEn = appLanguage == AppLanguage.ENGLISH
    val scrollState = rememberScrollState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var isTableView by remember { mutableStateOf(false) } // false = Portrait Card View, true = Full Schedule Table

    val tabs = when (appLanguage) {
        AppLanguage.TAMIL -> listOf(
            "அட்டவணை 5: கடனாளிகள்",
            "அட்டவணை 6: கடனீந்தோர்",
            "அட்டவணை 1: இதர வரவுகள்",
            "அட்டவணை 8: வியாபாரச் செலவு",
            "அட்டவணை 9: நிர்வாகச் செலவு"
        )
        AppLanguage.ENGLISH -> listOf(
            "Sch 5: Debtors",
            "Sch 6: Creditors",
            "Sch 1: Misc Income",
            "Sch 8: Trade Exp",
            "Sch 9: E&C Exp"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            titleTa = "துணை அட்டவணைகள் (Supporting Schedules)",
            titleEn = "Itemized schedules for Debtors, Creditors, Misc Income, Trade & E&C Expenses",
            isEn = isEn
        )

        // View Mode Switcher (Portrait Cards vs Full Table)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEEEEEE), RoundedCornerShape(8.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                onClick = { isTableView = false },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isTableView) CooperativePrimary else Color.Transparent,
                    contentColor = if (!isTableView) Color.White else Color.DarkGray
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                Icon(Icons.Default.ViewAgenda, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isEn) "📱 Portrait View" else "📱 கார்டு பார்வை",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (isEn) null else TamilFontFamily,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Button(
                onClick = { isTableView = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isTableView) CooperativePrimary else Color.Transparent,
                    contentColor = if (isTableView) Color.White else Color.DarkGray
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isEn) "📊 Full Table" else "📊 முழு அட்டவணை",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (isEn) null else TamilFontFamily,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        SecondaryScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 0.dp,
            containerColor = Color.White,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { index, label ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = label,
                            fontFamily = if (isEn) null else TamilFontFamily,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> calcResult?.debtorsSchedule?.let { ScheduleCard(schedule = it, isEn = isEn, isTableView = isTableView, language = appLanguage) }
            1 -> calcResult?.creditorsSchedule?.let { ScheduleCard(schedule = it, isEn = isEn, isTableView = isTableView, language = appLanguage) }
            2 -> calcResult?.miscIncomeSchedule?.let { ItemizedScheduleCard(schedule = it, isEn = isEn, language = appLanguage) }
            3 -> calcResult?.tradeExpensesSchedule?.let { ItemizedScheduleCard(schedule = it, isEn = isEn, language = appLanguage) }
            4 -> calcResult?.ecExpensesSchedule?.let { ItemizedScheduleCard(schedule = it, isEn = isEn, language = appLanguage) }
        }
    }
}

@Composable
fun ScheduleCard(
    schedule: ScheduleReport,
    isEn: Boolean,
    isTableView: Boolean,
    language: AppLanguage = if (isEn) AppLanguage.ENGLISH else AppLanguage.TAMIL
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "${schedule.scheduleNumber}: ${schedule.title(language)}",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontFamily = if (language == AppLanguage.TAMIL) TamilFontFamily else null
            )
            Text(
                text = if (language == AppLanguage.TAMIL) schedule.titleEn else schedule.titleTa,
                fontSize = 10.5.sp,
                color = Color.Gray,
                fontFamily = if (language == AppLanguage.TAMIL) null else TamilFontFamily,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (!isTableView) {
                // ================= NATIVE PORTRAIT CARDS FOR EACH HEAD =================
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    schedule.rows.forEach { row ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = row.name(language),
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = if (language == AppLanguage.TAMIL) TamilFontFamily else null
                                        )
                                        Text(
                                            text = if (language == AppLanguage.TAMIL) row.nameEn else row.nameTa,
                                            fontSize = 10.sp,
                                            color = Color.Gray,
                                            fontFamily = if (language == AppLanguage.TAMIL) null else TamilFontFamily
                                        )
                                    }
                                    Surface(
                                        color = Color(0xFFE8F5E9),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = if (row.isDebtor) (if (isEn) "Debtor" else "வரவேண்டியது") else (if (isEn) "Creditor" else "கொடுபட வேண்டியது"),
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = BalanceGreen,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                HorizontalDivider(color = Color(0xFFEEEEEE))

                                // Grid of Balances with Total
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(if (isEn) "Opening Bal" else "தொடக்க இருப்பு", fontSize = 9.5.sp, color = Color.Gray, fontFamily = if (isEn) null else TamilFontFamily)
                                        Text("₹ ${row.openingBalance}", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(if (isEn) "Additions (+)" else "அதிகரிப்பு (+)", fontSize = 9.5.sp, color = Color.Gray, fontFamily = if (isEn) null else TamilFontFamily)
                                        Text("₹ ${row.additions}", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(if (isEn) "Total (=)" else "மொத்தம் (=)", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray, fontFamily = if (isEn) null else TamilFontFamily)
                                        Text("₹ ${row.total()}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(if (isEn) "Paid/Collected (−)" else "வழங்கியது / வசூல் (−)", fontSize = 9.5.sp, color = Color.Gray, fontFamily = if (isEn) null else TamilFontFamily)
                                        Text("₹ ${row.deductions}", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(if (isEn) "Due for Next Yr" else "நிலுவை இருப்பு", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontFamily = if (isEn) null else TamilFontFamily)
                                        Text("₹ ${row.closingBalance}", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = BalanceGreen)
                                    }
                                }
                            }
                        }
                    }

                    // Total Card for Portrait View
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FBE7)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (isEn) "Schedule Summary Totals:" else "அட்டவணை கூட்டுத் தொகைகள்:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontFamily = if (isEn) null else TamilFontFamily
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (isEn) "Total Opening:" else "மொத்த தொடக்க இருப்பு:", fontSize = 11.5.sp)
                                Text("₹ ${schedule.totalOpening}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (isEn) "Total Additions:" else "மொத்த அதிகரிப்பு:", fontSize = 11.5.sp)
                                Text("₹ ${schedule.totalAdditions}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (isEn) "Total Collections/Payments:" else "மொத்த வசூல் / வழங்கல்:", fontSize = 11.5.sp)
                                Text("₹ ${schedule.totalDeductions}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            HorizontalDivider()
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = if (isEn) "Total Closing Balance:" else "மொத்த இறுதி இருப்பு:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text("₹ ${schedule.totalClosing}", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = BalanceGreen)
                            }
                        }
                    }
                }
            } else {
                // ================= FULL SCHEDULE TABLE WITH HORIZONTAL SCROLL =================
                val headWidth = 170.dp
                val openWidth = 100.dp
                val addWidth = 100.dp
                val totWidth = 100.dp
                val dedWidth = 100.dp
                val closeWidth = 110.dp
                val totalTableWidth = headWidth + openWidth + addWidth + totWidth + dedWidth + closeWidth // 680.dp

                Text(
                    text = if (isEn) "↔ Swipe horizontally to view all columns" else "↔ முழு அட்டவணையை காண பக்கவாட்டில் நகர்த்தவும்",
                    fontSize = 10.5.sp,
                    color = Color.Gray,
                    fontFamily = if (isEn) null else TamilFontFamily,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                val horizontalScroll = rememberScrollState()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(horizontalScroll)
                ) {
                    Column(modifier = Modifier.width(totalTableWidth)) {
                        // Header
                        Row(
                            modifier = Modifier
                                .width(totalTableWidth)
                                .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isEn) "Account Head" else "கணக்கு தலைப்பு", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(headWidth), fontFamily = if (isEn) null else TamilFontFamily, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            Text(if (isEn) "Opening (₹)" else "தொடக்க இருப்பு (₹)", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(openWidth), textAlign = TextAlign.End, fontFamily = if (isEn) null else TamilFontFamily, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            Text(if (isEn) "Additions (₹)" else "வரவு/அதிகரிப்பு (₹)", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(addWidth), textAlign = TextAlign.End, fontFamily = if (isEn) null else TamilFontFamily, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            Text(if (isEn) "Total (₹)" else "கூடுதல் (₹)", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(totWidth), textAlign = TextAlign.End, fontFamily = if (isEn) null else TamilFontFamily, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            Text(if (isEn) "Paid/Col (₹)" else "வழங்கல்/வசூல் (₹)", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(dedWidth), textAlign = TextAlign.End, fontFamily = if (isEn) null else TamilFontFamily, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            Text(if (isEn) "Due/Close (₹)" else "நிலுவை/இறுதி (₹)", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(closeWidth), textAlign = TextAlign.End, fontFamily = if (isEn) null else TamilFontFamily, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }

                        HorizontalDivider()

                        schedule.rows.forEach { row ->
                            Row(
                                modifier = Modifier
                                    .width(totalTableWidth)
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.width(headWidth)) {
                                    Text(row.name(language), fontSize = 11.sp, fontWeight = FontWeight.Medium, fontFamily = if (language == AppLanguage.TAMIL) TamilFontFamily else null)
                                    Text(if (language == AppLanguage.TAMIL) row.nameEn else row.nameTa, fontSize = 9.sp, color = Color.Gray, fontFamily = if (language == AppLanguage.TAMIL) null else TamilFontFamily)
                                }
                                Text(row.openingBalance, fontSize = 10.5.sp, modifier = Modifier.width(openWidth), textAlign = TextAlign.End)
                                Text(row.additions, fontSize = 10.5.sp, modifier = Modifier.width(addWidth), textAlign = TextAlign.End)
                                Text(row.total(), fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(totWidth), textAlign = TextAlign.End)
                                Text(row.deductions, fontSize = 10.5.sp, modifier = Modifier.width(dedWidth), textAlign = TextAlign.End)
                                Text(row.closingBalance, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(closeWidth), textAlign = TextAlign.End, color = BalanceGreen)
                            }
                            HorizontalDivider(color = Color(0xFFEEEEEE))
                        }

                        // Summary Totals
                        Row(
                            modifier = Modifier
                                .width(totalTableWidth)
                                .background(Color(0xFFF9FBE7), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isEn) "Total:" else "மொத்தம்:", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(headWidth), fontFamily = if (isEn) null else TamilFontFamily)
                            Text(schedule.totalOpening, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(openWidth), textAlign = TextAlign.End)
                            Text(schedule.totalAdditions, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(addWidth), textAlign = TextAlign.End)
                            Text(schedule.totalSum(), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(totWidth), textAlign = TextAlign.End)
                            Text(schedule.totalDeductions, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(dedWidth), textAlign = TextAlign.End)
                            Text(schedule.totalClosing, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(closeWidth), textAlign = TextAlign.End)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ItemizedScheduleCard(
    schedule: ItemizedScheduleReport,
    isEn: Boolean,
    language: AppLanguage = if (isEn) AppLanguage.ENGLISH else AppLanguage.TAMIL
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "${schedule.scheduleNumber}: ${schedule.title(language)}",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontFamily = if (language == AppLanguage.TAMIL) TamilFontFamily else null
            )
            Text(
                text = if (language == AppLanguage.TAMIL) schedule.titleEn else schedule.titleTa,
                fontSize = 10.5.sp,
                color = Color.Gray,
                fontFamily = if (language == AppLanguage.TAMIL) null else TamilFontFamily,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Table Header natively fitted to Portrait screen width
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isEn) "S.No" else "வ.எண்", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(38.dp), fontFamily = if (isEn) null else TamilFontFamily)
                Text(if (isEn) "Particulars (Account Head)" else "விவரம் (கணக்கு தலைப்பு)", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontFamily = if (isEn) null else TamilFontFamily)
                Text(if (isEn) "Amount (₹)" else "தொகை (₹)", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(110.dp), textAlign = TextAlign.End, fontFamily = if (isEn) null else TamilFontFamily)
            }

            HorizontalDivider()

            if (schedule.rows.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    Text(if (isEn) "No line items entered." else "இனங்கள் எதுவும் பதிவு செய்யப்படவில்லை.", fontSize = 11.5.sp, color = Color.Gray, fontFamily = if (isEn) null else TamilFontFamily)
                }
            } else {
                schedule.rows.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(row.sNo, fontSize = 10.5.sp, modifier = Modifier.width(38.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(row.name(language), fontSize = 11.5.sp, fontWeight = FontWeight.Medium, fontFamily = if (language == AppLanguage.TAMIL) TamilFontFamily else null)
                            Text(if (language == AppLanguage.TAMIL) row.nameEn else row.nameTa, fontSize = 9.sp, color = Color.Gray, fontFamily = if (language == AppLanguage.TAMIL) null else TamilFontFamily)
                        }
                        Text(row.amount, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(110.dp), textAlign = TextAlign.End)
                    }
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                }
            }

            // Total
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF9FBE7), RoundedCornerShape(6.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isEn) "Total Schedule Amount:" else "மொத்த அட்டவணைத் தொகை:", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontFamily = if (isEn) null else TamilFontFamily)
                Text("₹ ${schedule.totalAmount}", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(120.dp), textAlign = TextAlign.End)
            }
        }
    }
}
