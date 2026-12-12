package com.example.hello_kotlin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Rule
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hello_kotlin.ui.components.*
import com.example.hello_kotlin.ui.theme.*
import com.example.hello_kotlin.viewmodel.AutoTagViewModel
import com.example.hello_kotlin.viewmodel.TagViewModel

@Composable
fun AutoTagRulesScreen(autoTagViewModel: AutoTagViewModel, tagViewModel: TagViewModel) {
    val rules by autoTagViewModel.rules.collectAsState()
    val allTags by tagViewModel.allTags.collectAsState()

    var showSettingsBottomSheet by remember { mutableStateOf(false) }

    /* Disabled SMS settings states & triggers (Commented Out)
    val senderPattern by autoTagViewModel.senderPattern.collectAsState()
    val excludePattern by autoTagViewModel.excludePattern.collectAsState()
    val debitKeywords by autoTagViewModel.debitKeywords.collectAsState()
    val creditKeywords by autoTagViewModel.creditKeywords.collectAsState()
    val promoKeywords by autoTagViewModel.promoKeywords.collectAsState()
    val ignoreStrings by autoTagViewModel.ignoreStrings.collectAsState()
    val isImporting by autoTagViewModel.isImporting.collectAsState()
    val importProgress by autoTagViewModel.importProgress.collectAsState()

    var editSenderPattern by remember { mutableStateOf("") }
    var editExcludePattern by remember { mutableStateOf("") }
    var editDebitKeywords by remember { mutableStateOf("") }
    var editCreditKeywords by remember { mutableStateOf("") }
    var editPromoKeywords by remember { mutableStateOf("") }
    var editIgnoreStrings by remember { mutableStateOf("") }

    var testSender by remember { mutableStateOf("SBIUPI") }
    var testMessage by remember { mutableStateOf("") }

    LaunchedEffect(showSettingsBottomSheet) {
        if (showSettingsBottomSheet) {
            editSenderPattern = senderPattern
            editExcludePattern = excludePattern
            editDebitKeywords = debitKeywords
            editCreditKeywords = creditKeywords
            editPromoKeywords = promoKeywords
            editIgnoreStrings = ignoreStrings
        }
    }
    */

    // Rule Form state
    var ruleKeyword by remember { mutableStateOf("") }
    var selectedTagId by remember { mutableStateOf<Long?>(null) }

    Column(Modifier.fillMaxSize().background(StitchBackground).imePadding()) {
        PageHeader("Rules") {
            TextButton(onClick = { showSettingsBottomSheet = true }) {
                Icon(Icons.Default.Settings, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Import & ignore")
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
            contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                LedgerPanel {
                    SectionTitle("New auto-tag rule")
                    Text(
                        "Apply a tag to matching transactions, including past payments.",
                        color = StitchOnSurfaceVariant,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    )
                    OutlinedTextField(
                        value = ruleKeyword,
                        onValueChange = { ruleKeyword = it },
                        label = { Text("Keyword or sender name") },
                        placeholder = { Text("e.g. Zomato") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = StitchOutline) },
                        shape = RoundedCornerShape(14.dp),
                    )
                    Text("Apply tag", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    if (allTags.isEmpty()) {
                        Text(
                            "Create a tag in Tags first.",
                            color = StitchOnSurfaceVariant,
                            fontSize = 14.sp,
                        )
                    } else {
                        ChoiceRows(8.dp) {
                            allTags.forEach { tag ->
                                val selected = selectedTagId == tag.id
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedTagId = tag.id },
                                    label = { Text(tag.name, fontSize = 13.sp) },
                                    leadingIcon = {
                                        if (selected)
                                            Icon(Icons.Default.Check, null, Modifier.size(16.dp))
                                        else
                                            Box(
                                                Modifier.size(10.dp)
                                                    .background(tagTint(tag.colorHex), CircleShape)
                                            )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors =
                                        FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = StitchPrimaryContainer,
                                            selectedLabelColor = StitchOnPrimaryContainer,
                                            selectedLeadingIconColor = StitchOnPrimaryContainer,
                                        ),
                                    border =
                                        BorderStroke(
                                            1.dp,
                                            if (selected) StitchPrimary else StitchOutlineVariant,
                                        ),
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            selectedTagId?.let { id ->
                                if (ruleKeyword.isNotBlank()) {
                                    autoTagViewModel.addRule(ruleKeyword, id)
                                    ruleKeyword = ""
                                    selectedTagId = null
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                        shape = RoundedCornerShape(14.dp),
                        enabled = ruleKeyword.isNotBlank() && allTags.any { it.id == selectedTagId },
                    ) {
                        Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add rule", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            item {
                Spacer(Modifier.height(10.dp))
                SectionTitle("Active rules", rules.size.toString())
            }
            if (rules.isEmpty()) {
                item {
                    EmptyPanel(
                        Icons.AutoMirrored.Outlined.Rule,
                        "No active rules",
                        "For example, match “Zomato” to tag food orders automatically.",
                    )
                }
            }
            itemsIndexed(rules, key = { _, rule -> rule.id }) { _, rule ->
                val tint = tagTint(rule.tagColor)
                Surface(
                    Modifier.fillMaxWidth(),
                    color = StitchSurfaceContainerLowest,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, StitchOutlineVariant),
                ) {
                    Row(
                        Modifier.padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            Modifier.size(42.dp)
                                .background(tint.copy(alpha = .16f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(rule.tagEmoji ?: "🏷️", fontSize = 19.sp)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                rule.accountKeyword,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "Tag as ${rule.tagName}",
                                color = StitchOnSurfaceVariant,
                                fontSize = 13.sp,
                            )
                        }
                        IconButton(onClick = { autoTagViewModel.deleteRule(rule.id) }) {
                            Icon(
                                Icons.Default.Delete,
                                "Delete rule for ${rule.accountKeyword}",
                                tint = StitchError,
                            )
                        }
                    }
                }
            }
        }
    }
    if (showSettingsBottomSheet)
        StatementSheet(autoTagViewModel) { showSettingsBottomSheet = false }
}
