package com.example.hello_kotlin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hello_kotlin.data.db.dao.TransactionWithTag
import com.example.hello_kotlin.ui.components.*
import com.example.hello_kotlin.ui.theme.*
import com.example.hello_kotlin.viewmodel.DashboardViewModel
import com.example.hello_kotlin.viewmodel.TagViewModel
import com.example.hello_kotlin.viewmodel.TransactionViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TransactionsScreen(
    dashboardViewModel: DashboardViewModel,
    transactionViewModel: TransactionViewModel,
    tagViewModel: TagViewModel,
) {
    val selectedMonth by dashboardViewModel.selectedMonth.collectAsState()
    val allTransactions by dashboardViewModel.recentTransactions.collectAsState()
    val allTags by tagViewModel.allTags.collectAsState()
    val untaggedCount by dashboardViewModel.untaggedCount.collectAsState()

    var selectedFilter by remember {
        mutableStateOf<String?>(null)
    } // null = All, "untagged", or tag name
    var currentSort by remember { mutableStateOf("recent") } // "recent", "lowest", "highest"
    var showTagDialog by remember { mutableStateOf<TransactionWithTag?>(null) }
    val activePeriod by dashboardViewModel.activePeriod.collectAsState()
    var warningDismissed by remember { mutableStateOf(false) }

    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("en", "IN")) }
    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    val filteredTransactions =
        when (selectedFilter) {
            null -> allTransactions
            "untagged" -> allTransactions.filter { !it.isTagged }
            else -> allTransactions.filter { it.tagName == selectedFilter }
        }

    val sortedTransactions =
        remember(filteredTransactions, currentSort) {
            when (currentSort) {
                "lowest" -> filteredTransactions.sortedBy { it.amount }
                "highest" -> filteredTransactions.sortedByDescending { it.amount }
                else -> filteredTransactions.sortedByDescending { it.timestamp }
            }
        }

    // Group transactions logically by relative date (TODAY, YESTERDAY, etc.) or sort header
    val groupedTransactions =
        remember(sortedTransactions, currentSort) {
            if (currentSort != "recent") {
                val title =
                    when (currentSort) {
                        "lowest" -> "LOWEST AMOUNT FIRST"
                        "highest" -> "HIGHEST AMOUNT FIRST"
                        else -> "SORTED"
                    }
                linkedMapOf(title to sortedTransactions)
            } else {
                val today =
                    Calendar.getInstance()
                        .apply {
                            set(Calendar.HOUR_OF_DAY, 0)
                            set(Calendar.MINUTE, 0)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        .timeInMillis
                val yesterday = today - 24 * 60 * 60 * 1000

                sortedTransactions.groupBy { tx ->
                    when {
                        tx.timestamp >= today -> "TODAY"
                        tx.timestamp >= yesterday -> "YESTERDAY"
                        else ->
                            SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                                .format(Date(tx.timestamp))
                                .uppercase()
                    }
                }
            }
        }

    val sortOptions =
        listOf("recent" to "Recent", "lowest" to "Lowest amount", "highest" to "Highest amount")
    var sortMenuExpanded by remember { mutableStateOf(false) }
    val untagged = allTransactions.count { !it.isTagged }
    val usedTags =
        remember(allTransactions) {
            allTransactions
                .mapNotNull { it.tagName }
                .groupingBy { it }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .map { it.key }
        }

    Column(Modifier.fillMaxSize().background(StitchBackground)) {
        PageHeader("History") { MonthMenu(selectedMonth, dashboardViewModel::selectMonth) }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item { PeriodTabs(activePeriod, dashboardViewModel::selectPeriod) }
            if (untaggedCount > 0 && !warningDismissed) {
                item {
                    Row(
                        Modifier.fillMaxWidth()
                            .padding(top = 12.dp)
                            .background(StitchSecondaryContainer, RoundedCornerShape(14.dp))
                            .padding(start = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "$untaggedCount untagged expense${if (untaggedCount == 1) "" else "s"} across all dates",
                            Modifier.weight(1f),
                            color = StitchOnSecondaryContainer,
                            fontSize = 13.sp,
                        )
                        IconButton(onClick = { warningDismissed = true }) {
                            Icon(
                                Icons.Default.Close,
                                "Dismiss",
                                Modifier.size(18.dp),
                                tint = StitchOnSecondaryContainer,
                            )
                        }
                    }
                }
            }
            item {
                Row(
                    Modifier.fillMaxWidth()
                        .padding(top = 8.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HistoryChip("All", selectedFilter == null) { selectedFilter = null }
                    if (untagged > 0) {
                        HistoryChip("Untagged ($untagged)", selectedFilter == "untagged") {
                            selectedFilter = if (selectedFilter == "untagged") null else "untagged"
                        }
                    }
                    usedTags.forEach { name ->
                        HistoryChip(name, selectedFilter == name) {
                            selectedFilter = if (selectedFilter == name) null else name
                        }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${sortedTransactions.size} expense${if (sortedTransactions.size == 1) "" else "s"}",
                        Modifier.weight(1f),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                    )
                    Box {
                        TextButton(onClick = { sortMenuExpanded = true }) {
                            Icon(
                                Icons.AutoMirrored.Filled.Sort,
                                "Sort transactions",
                                Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(sortOptions.first { it.first == currentSort }.second)
                        }
                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false },
                        ) {
                            sortOptions.forEach { (key, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        currentSort = key
                                        sortMenuExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }
            }
            if (sortedTransactions.isEmpty()) {
                item {
                    EmptyPanel(
                        Icons.AutoMirrored.Outlined.ReceiptLong,
                        "No matching expenses",
                        if (selectedFilter == null)
                            "Try another date or import a statement from Home."
                        else "Try another tag or date.",
                    ) {
                        if (selectedFilter != null)
                            TextButton(onClick = { selectedFilter = null }) {
                                Text("Show all tags")
                            }
                    }
                }
            } else {
                groupedTransactions.forEach { (dateHeader, txns) ->
                    item {
                        Text(
                            dateHeader,
                            Modifier.padding(top = 10.dp, bottom = 8.dp),
                            color = StitchOnSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                        )
                    }
                    itemsIndexed(txns, key = { _, tx -> tx.id }) { index, tx ->
                        val first = if (index == 0) 18.dp else 0.dp
                        val last = if (index == txns.lastIndex) 18.dp else 0.dp
                        Column(
                            Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(first, first, last, last))
                                .background(StitchSurfaceContainerLowest)
                                .clickable { showTagDialog = tx }
                        ) {
                            ExpenseRow(
                                tx,
                                currencyFormat.format(tx.amount),
                                dateFormat.format(Date(tx.timestamp)),
                            )
                            if (index < txns.lastIndex)
                                HorizontalDivider(
                                    Modifier.padding(start = 64.dp),
                                    color = StitchOutlineVariant,
                                )
                        }
                    }
                }
            }
        }
    }

    showTagDialog?.let { tx ->
        TransactionDetailsDialog(
            transaction = tx,
            allTags = allTags,
            onTagSelected = { tagId -> transactionViewModel.tagTransaction(tx.id, tagId) },
            onDeleteTransaction = { transactionViewModel.deleteTransaction(tx.id) },
            onDismiss = { showTagDialog = null },
        )
    }
}

@Composable
private fun HistoryChip(label: String, active: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = active,
        onClick = onClick,
        label = { Text(label, fontSize = 13.sp) },
        shape = RoundedCornerShape(16.dp),
        colors =
            FilterChipDefaults.filterChipColors(
                selectedContainerColor = StitchPrimary,
                selectedLabelColor = StitchOnPrimary,
                containerColor = StitchSurfaceContainerLowest,
                labelColor = StitchOnSurfaceVariant,
            ),
        border = BorderStroke(1.dp, if (active) StitchPrimary else StitchOutlineVariant),
    )
}

@Composable
private fun ExpenseRow(tx: TransactionWithTag, amount: String, time: String) {
    val debit = tx.type == "DEBIT"
    Row(
        Modifier.fillMaxWidth().padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier.size(40.dp)
                .background(tagTint(tx.tagColor).copy(alpha = .14f), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (tx.tagEmoji != null) Text(tx.tagEmoji, fontSize = 18.sp)
            else
                Icon(
                    Icons.AutoMirrored.Outlined.ReceiptLong,
                    null,
                    Modifier.size(20.dp),
                    tint = StitchOnSurfaceVariant,
                )
        }
        Column(Modifier.weight(1f)) {
            Text(
                tx.accountName ?: tx.senderAddress,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 19.sp,
            )
            Text(
                tx.tagName ?: "Untagged",
                color = StitchOnSurfaceVariant,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "${if (debit) "−" else "+"}$amount",
                color = if (debit) StitchOnSurface else StitchAccentGreen,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(time, color = StitchOnSurfaceVariant, fontSize = 11.sp)
        }
    }
}
