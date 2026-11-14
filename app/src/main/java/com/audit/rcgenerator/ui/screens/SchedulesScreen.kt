package com.audit.rcgenerator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audit.rcgenerator.domain.model.ScheduleReport
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun SchedulesScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val calcResult by viewModel.calculationResult.collectAsState()
    val scrollState = rememberScrollState()

    var selectedTab by remember { mutableStateOf(0) } // 0 = Debtors, 1 = Creditors

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            titleTa = "துணை அட்டவணைகள் (Supporting Schedules)",
            titleEn = "Roll-forward balances for Sundry Debtors & Sundry Creditors"
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("அட்டவணை 5: கடனாளிகள் (Debtors)", fontFamily = TamilFontFamily, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("அட்டவணை 6: கடனீந்தோர் (Creditors)", fontFamily = TamilFontFamily, fontWeight = FontWeight.Bold) }
            )
        }

        val schedule = if (selectedTab == 0) calcResult?.debtorsSchedule else calcResult?.creditorsSchedule

        if (schedule != null) {
            ScheduleCard(schedule = schedule)
        }
    }
}

@Composable
fun ScheduleCard(schedule: ScheduleReport) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "${schedule.scheduleNumber}: ${schedule.titleTa}",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontFamily = TamilFontFamily
            )
            Text(
                text = schedule.titleEn,
                fontSize = 10.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Table Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("கணக்கு தலைப்பு", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.3f), fontFamily = TamilFontFamily)
                Text("தொடக்க இருப்பு", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontFamily = TamilFontFamily)
                Text("நடப்பு அதிகரிப்பு", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontFamily = TamilFontFamily)
                Text("வசூல் / வழங்கல்", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontFamily = TamilFontFamily)
                Text("இறுதி இருப்பு", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontFamily = TamilFontFamily)
            }

            Divider()

            schedule.rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.3f)) {
                        Text(row.nameTa, fontSize = 11.sp, fontWeight = FontWeight.Medium, fontFamily = TamilFontFamily)
                        Text(row.nameEn, fontSize = 9.sp, color = Color.Gray)
                    }
                    Text(row.openingBalance, fontSize = 10.sp, modifier = Modifier.weight(1f))
                    Text(row.additions, fontSize = 10.sp, modifier = Modifier.weight(1f))
                    Text(row.deductions, fontSize = 10.sp, modifier = Modifier.weight(1f))
                    Text(row.closingBalance, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                }
                Divider(color = Color(0xFFEEEEEE))
            }

            // Total Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF9FBE7), RoundedCornerShape(6.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("மொத்தம் (Total)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1.3f), fontFamily = TamilFontFamily)
                Text(schedule.totalOpening, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(schedule.totalAdditions, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(schedule.totalDeductions, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(schedule.totalClosing, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            }
        }
    }
}

