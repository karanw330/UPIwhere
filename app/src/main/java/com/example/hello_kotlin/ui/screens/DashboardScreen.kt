package com.example.hello_kotlin.ui.screens

import android.content.Context
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hello_kotlin.R
import com.example.hello_kotlin.data.db.dao.TagTotal
import com.example.hello_kotlin.data.db.dao.TransactionWithTag
import com.example.hello_kotlin.ui.components.*
import com.example.hello_kotlin.ui.theme.*
import com.example.hello_kotlin.viewmodel.*
import java.text.NumberFormat
import java.time.Instant
import java.time.Month
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.atan2

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    transactionViewModel: TransactionViewModel,
    tagViewModel: TagViewModel,
    autoTagViewModel: AutoTagViewModel,
) {
    val month by viewModel.selectedMonth.collectAsState()
    val period by viewModel.activePeriod.collectAsState()
    val total by viewModel.totalExpenditure.collectAsState()
    val top by viewModel.topExpenditure.collectAsState()
    val breakdown by viewModel.tagBreakdown.collectAsState()
    val calendarDays by viewModel.dailySpending.collectAsState()
    val expenses by viewModel.recentTransactions.collectAsState()
    // The calendar is a snapshot. Keep its bars in sync with imports and deletions.
    val daily =
        remember(calendarDays, expenses, period) {
            if (period == "Year") emptyList()
            else {
                val zone = ZoneId.systemDefault()
                val byDay =
                    expenses
                        .groupingBy {
                            Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate()
                        }
                        .fold(0.0) { sum, expense -> sum + expense.amount }
                calendarDays.map { it.copy(totalAmount = byDay[it.date] ?: 0.0) }
            }
        }
    val yearly by viewModel.yearlySpending.collectAsState()
    val tags by tagViewModel.allTags.collectAsState()
    val currency = remember { NumberFormat.getCurrencyInstance(Locale("en", "IN")) }
    var details by remember { mutableStateOf<TransactionWithTag?>(null) }
    var showStatement by remember { mutableStateOf(false) }
    val prefs = LocalContext.current.getSharedPreferences("expense_tracker", Context.MODE_PRIVATE)
    LaunchedEffect(Unit) {
        if (prefs.getBoolean("trigger_passbook_sheet", false)) {
            showStatement = true
            prefs.edit().remove("trigger_passbook_sheet").apply()
        }
    }

    Column(
        Modifier.fillMaxSize().background(StitchBackground).verticalScroll(rememberScrollState())
    ) {
        PageHeader(
            "UPIwhere",
            leading = {
                Image(
                    painterResource(R.mipmap.ic_launcher_foreground),
                    null,
                    Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).scale(1.5f),
                )
                Spacer(Modifier.width(9.dp))
            },
        ) {
            IconButton(onClick = { showStatement = true }) {
                Icon(Icons.Outlined.FileUpload, "Import Google Pay statement", tint = StitchPrimary)
            }
            val dark = AppThemeState.isDark
            IconButton(
                onClick = {
                    AppThemeState.isDark = !dark
                    prefs.edit().putBoolean("dark_mode", !dark).apply()
                }
            ) {
                Icon(
                    if (dark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    if (dark) "Use light mode" else "Use dark mode",
                    tint = StitchOnSurface,
                )
            }
        }
        Column(
            Modifier.padding(start = 18.dp, end = 18.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Overview",
                    Modifier.weight(1f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                MonthMenu(month, viewModel::selectMonth)
            }
            PeriodTabs(period, viewModel::selectPeriod)
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                val label =
                    when (period) {
                        "Year" -> "Total spent in ${month.year}"
                        "Week" -> {
                            val format = DateTimeFormatter.ofPattern("d MMM")
                            val start = daily.firstOrNull()?.date
                            val end = daily.lastOrNull()?.date
                            if (start == null || end == null) "Total spent this week"
                            else "Spent from ${start.format(format)} to ${end.format(format)}"
                        }
                        else ->
                            "Total spent in ${month.format(DateTimeFormatter.ofPattern("MMMM"))}"
                    }
                Text(
                    label,
                    color = StitchOnSurfaceVariant,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
                val amount = currency.format(total)
                Text(
                    amount,
                    color = StitchOnSurface,
                    fontSize = if (amount.length > 12) 31.sp else 40.sp,
                    lineHeight = 44.sp,
                    letterSpacing = (-1).sp,
                    fontWeight = FontWeight.Bold,
                )
                top?.let { expense ->
                    Spacer(Modifier.height(18.dp))
                    HorizontalDivider(color = StitchOutlineVariant)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Largest expense",
                        color = StitchOnSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Row(
                        Modifier.fillMaxWidth()
                            .clickable { details = expense }
                            .heightIn(min = 36.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            expense.accountName ?: expense.tagName ?: expense.senderAddress,
                            Modifier.weight(1f),
                            color = StitchOnSurface,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            currency.format(expense.amount),
                            color = StitchOnSurface,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            if (breakdown.isEmpty()) {
                EmptyPanel(
                    Icons.AutoMirrored.Outlined.ReceiptLong,
                    "No expenses in this period",
                    "Choose another date or import a Google Pay PDF to see your spending.",
                ) {
                    Button(onClick = { showStatement = true }, shape = RoundedCornerShape(12.dp)) {
                        Text("Import statement")
                    }
                }
            } else {
                key(period, month) {
                    SpendingTrend(period, month, daily, yearly, currency)
                    CategoryBreakdown(breakdown, total, currency)
                }
            }
        }
    }

    details?.let { tx ->
        TransactionDetailsDialog(
            transaction = tx,
            allTags = tags,
            onTagSelected = { transactionViewModel.tagTransaction(tx.id, it) },
            onDeleteTransaction = { transactionViewModel.deleteTransaction(tx.id) },
            onDismiss = { details = null },
        )
    }
    if (showStatement) StatementSheet(autoTagViewModel) { showStatement = false }
}

private data class TrendBar(val label: String, val date: String, val amount: Double)

@Composable
private fun SpendingTrend(
    period: String,
    month: YearMonth,
    daily: List<DailySpent>,
    yearly: List<Double>,
    currency: NumberFormat,
) {
    val bars =
        remember(period, daily, yearly) {
            val dayFormat = DateTimeFormatter.ofPattern("d MMM")
            val weekday = DateTimeFormatter.ofPattern("EEE")
            if (period == "Year") {
                yearly.mapIndexed { index, amount ->
                    val name = Month.of(index + 1)
                    TrendBar(
                        name.getDisplayName(TextStyle.SHORT, Locale.US),
                        name.getDisplayName(TextStyle.FULL, Locale.US),
                        amount,
                    )
                }
            } else
                daily.map { item ->
                    val date = item.date
                    val label = if (period == "Week") date?.format(weekday) else null
                    TrendBar(
                        label ?: item.day.toString(),
                        date?.format(dayFormat) ?: item.day.toString(),
                        item.totalAmount,
                    )
                }
        }
    val peak = bars.maxOfOrNull { it.amount } ?: 0.0
    var selected by remember(bars) { mutableIntStateOf(-1) }
    val active = bars.getOrNull(selected)
    LedgerPanel {
        SectionTitle(
            if (period == "Year") "Monthly spending" else "Daily spending",
            if (period == "Year") month.year.toString()
            else month.format(DateTimeFormatter.ofPattern("MMM yyyy")),
        )
        Text(
            if (active == null) "Peak  ·  ${currency.format(peak)}"
            else "${active.date}  ·  ${currency.format(active.amount)}",
            color = if (active == null) StitchOnSurfaceVariant else StitchPrimary,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
        )
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val minWidth =
                when (period) {
                    "Year" -> 27.dp
                    "Month" -> 32.dp
                    else -> 38.dp
                }
            val width = (maxWidth / bars.size.coerceAtLeast(1)).coerceAtLeast(minWidth)
            Row(Modifier.horizontalScroll(rememberScrollState())) {
                bars.forEachIndexed { index, bar ->
                    val isSelected = selected == index
                    val ratio = if (peak > 0) (bar.amount / peak).toFloat().coerceIn(0f, 1f) else 0f
                    val height by
                        animateDpAsState((90.dp * ratio).coerceAtLeast(3.dp), label = "spending")
                    Column(
                        Modifier.width(width)
                            .semantics {
                                contentDescription = "${bar.date}, ${currency.format(bar.amount)}"
                            }
                            .selectable(
                                isSelected,
                                onClick = { selected = if (isSelected) -1 else index },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(Modifier.height(94.dp), contentAlignment = Alignment.BottomCenter) {
                            val color =
                                when {
                                    isSelected -> StitchPrimary
                                    bar.amount == 0.0 -> StitchSurfaceContainer
                                    selected != -1 -> StitchSurfaceContainerHighest
                                    bar.amount == peak -> StitchPrimary
                                    else -> StitchPrimary.copy(alpha = .52f)
                                }
                            Box(
                                Modifier.width(18.dp)
                                    .height(height)
                                    .background(color, RoundedCornerShape(5.dp))
                            )
                        }
                        Text(
                            bar.label,
                            Modifier.padding(top = 6.dp),
                            fontSize = 11.sp,
                            color = if (isSelected) StitchPrimary else StitchOnSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryBreakdown(items: List<TagTotal>, total: Double, currency: NumberFormat) {
    var selected by remember(items) { mutableIntStateOf(-1) }
    val sum = items.sumOf { it.totalAmount }
    val shares = items.map { if (sum > 0) (it.totalAmount / sum).toFloat() else 0f }
    val active = items.getOrNull(selected)
    LedgerPanel {
        SectionTitle("Spending by tag")
        Box(
            Modifier.align(Alignment.CenterHorizontally).size(200.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                Modifier.fillMaxSize().pointerInput(items) {
                    detectTapGestures { point ->
                        val delta = point - Offset(size.width / 2f, size.height / 2f)
                        val radius = minOf(size.width, size.height) / 2f
                        if (delta.getDistance() !in (radius - 32.dp.toPx())..radius) {
                            selected = -1
                        } else {
                            // Both the hit test and arcs begin at twelve o'clock.
                            val degrees = Math.toDegrees(atan2(delta.y, delta.x).toDouble())
                            val position = ((degrees + 450) % 360) / 360
                            var end = 0f
                            val hit =
                                shares.indexOfFirst {
                                    end += it
                                    position < end
                                }
                            selected = if (selected == hit) -1 else hit
                        }
                    }
                }
            ) {
                val inset = 15.dp.toPx()
                val diameter = size.minDimension - 2 * inset
                var start = -90f
                items.forEachIndexed { index, item ->
                    val sweep = shares[index] * 360f
                    val gap = if (items.size > 1) minOf(2f, sweep / 4f) else 0f
                    drawArc(
                        color = tagTint(item.tagColor),
                        startAngle = start + gap / 2f,
                        sweepAngle = sweep - gap,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(diameter, diameter),
                        alpha = if (selected == -1 || selected == index) 1f else .32f,
                        style = Stroke(if (selected == index) 28.dp.toPx() else 20.dp.toPx()),
                    )
                    start += sweep
                }
            }
            Column(Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (active == null) "Total spent" else active.tagName ?: "Untagged",
                    color = StitchOnSurfaceVariant,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val amount = currency.format(active?.totalAmount ?: total)
                Text(
                    amount,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (amount.length > 10) 15.sp else 19.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Column {
            items.forEachIndexed { index, item ->
                val chosen = selected == index
                val tint = tagTint(item.tagColor)
                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (chosen) tint.copy(alpha = .14f) else Color.Transparent)
                        .selectable(chosen, onClick = { selected = if (chosen) -1 else index })
                        .heightIn(min = 50.dp)
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(Modifier.size(10.dp).background(tint, CircleShape))
                    Text(
                        item.tagName ?: "Untagged",
                        Modifier.weight(1f),
                        fontSize = 14.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "${(shares[index] * 100).toInt()}%",
                        color = StitchOnSurfaceVariant,
                        fontSize = 12.sp,
                    )
                    Text(
                        currency.format(item.totalAmount),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}
