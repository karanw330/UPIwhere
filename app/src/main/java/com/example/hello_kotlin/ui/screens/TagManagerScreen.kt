package com.example.hello_kotlin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hello_kotlin.data.db.entity.TagEntity
import com.example.hello_kotlin.ui.components.*
import com.example.hello_kotlin.ui.theme.*
import com.example.hello_kotlin.viewmodel.DashboardViewModel
import com.example.hello_kotlin.viewmodel.TagViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagManagerScreen(viewModel: TagViewModel, dashboardViewModel: DashboardViewModel) {
    val tags by viewModel.allTags.collectAsState()
    val transactions by dashboardViewModel.recentTransactions.collectAsState()

    var showBottomSheet by remember { mutableStateOf(false) }
    var editingTag by remember { mutableStateOf<TagEntity?>(null) }
    var deleteConfirmTag by remember { mutableStateOf<TagEntity?>(null) }

    // Form state
    var tagName by remember { mutableStateOf("") }
    var tagColor by remember { mutableStateOf("#4648d4") }
    var tagEmoji by remember { mutableStateOf("🏷️") }

    val topCategory =
        remember(transactions) {
            if (transactions.isEmpty()) "None"
            else {
                transactions
                    .filter { it.isTagged }
                    .groupBy { it.tagName }
                    .maxByOrNull { entry -> entry.value.sumOf { it.amount } }
                    ?.key ?: "None"
            }
        }

    val usageRate =
        remember(transactions) {
            if (transactions.isEmpty()) 0
            else {
                val tagged = transactions.count { it.isTagged }
                (tagged * 100) / transactions.size
            }
        }

    val counts = remember(transactions) { transactions.groupingBy { it.tagId }.eachCount() }
    Column(Modifier.fillMaxSize().background(StitchBackground)) {
        PageHeader("Tags") {
            Button(
                onClick = {
                    editingTag = null
                    tagName = ""
                    tagColor = "#4648d4"
                    tagEmoji = "🏷️"
                    showBottomSheet = true
                },
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("New tag")
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
        ) {
            item {
                SummaryPanel {
                    Text("Expenses tagged", color = HeroMint, fontSize = 14.sp)
                    Text(
                        "$usageRate%",
                        fontSize = 32.sp,
                        lineHeight = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier.fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = .18f))
                    ) {
                        Box(
                            Modifier.fillMaxWidth(usageRate / 100f)
                                .fillMaxHeight()
                                .background(HeroMint, CircleShape)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Top category by spend", color = HeroAmber, fontSize = 12.sp)
                    Text(
                        topCategory,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            item {
                Spacer(Modifier.height(12.dp))
                SectionTitle("Your tags", "${tags.size} active")
            }
            if (tags.isEmpty()) {
                item {
                    EmptyPanel(
                        Icons.AutoMirrored.Outlined.Label,
                        "No tags yet",
                        "Create a tag to group expenses in History.",
                    )
                }
            }
            itemsIndexed(tags, key = { _, tag -> tag.id }) { _, tag ->
                val count = counts[tag.id] ?: 0
                val tint = tagTint(tag.colorHex)
                var showMenu by remember { mutableStateOf(false) }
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
                            Modifier.size(44.dp)
                                .background(tint.copy(alpha = .16f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(tag.emoji ?: "🏷️", fontSize = 20.sp)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                tag.name,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "$count transaction${if (count == 1) "" else "s"}",
                                color = StitchOnSurfaceVariant,
                                fontSize = 13.sp,
                            )
                        }
                        Box(Modifier.size(10.dp).background(tint, CircleShape))
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(
                                    Icons.Default.MoreVert,
                                    "Options for ${tag.name}",
                                    tint = StitchOnSurfaceVariant,
                                )
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Edit") },
                                    leadingIcon = { Icon(Icons.Default.Edit, null) },
                                    onClick = {
                                        showMenu = false
                                        editingTag = tag
                                        tagName = tag.name
                                        tagEmoji = tag.emoji ?: "🏷️"
                                        tagColor = tag.colorHex
                                        showBottomSheet = true
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete", color = StitchError) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Delete, null, tint = StitchError)
                                    },
                                    onClick = {
                                        showMenu = false
                                        deleteConfirmTag = tag
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = StitchSurfaceContainerLowest,
            dragHandle = { BottomSheetDefaults.DragHandle() },
        ) {
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = if (editingTag != null) "Edit tag" else "New tag",
                    color = StitchOnSurface,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Tag name",
                        color = StitchOutline,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    OutlinedTextField(
                        value = tagName,
                        onValueChange = { tagName = it },
                        placeholder = { Text("e.g. Dining, Utilities, Shopping") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors =
                            OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = StitchPrimary,
                                unfocusedBorderColor = StitchOutlineVariant,
                                cursorColor = StitchPrimary,
                            ),
                        shape = RoundedCornerShape(12.dp),
                    )
                }

                // Emoji Picker
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Choose an icon",
                        color = StitchOutline,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    val emojiPresets =
                        listOf(
                            "🍔",
                            "🏠",
                            "🚗",
                            "🛍️",
                            "🍿",
                            "🏥",
                            "💡",
                            "✈️",
                            "💰",
                            "🎓",
                            "🎁",
                            "🏷️",
                        )
                    ChoiceRows(8.dp, 8.dp) {
                        emojiPresets.forEach { emoji ->
                            val isSelected = tagEmoji == emoji
                            Box(
                                modifier =
                                    Modifier.size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) StitchPrimary
                                            else StitchSurfaceContainerLow
                                        )
                                        .clickable { tagEmoji = emoji }
                                        .padding(4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(text = emoji, fontSize = 18.sp)
                            }
                        }
                    }
                }

                // Color Picker
                ColorPicker(
                    selectedColor = tagColor,
                    onColorSelected = { tagColor = it },
                    modifier = Modifier.fillMaxWidth(),
                )

                // Preview Box
                val previewColor = tagTint(tagColor)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = StitchSurfaceContainerLowest),
                    border = BorderStroke(1.dp, StitchSurfaceContainerLow),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier.size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(previewColor.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(text = tagEmoji, fontSize = 20.sp)
                        }

                        Column {
                            Text(
                                text = tagName.ifBlank { "Untitled tag" },
                                color = StitchOnSurface,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(text = "Tag preview", color = StitchOutline, fontSize = 11.sp)
                        }
                    }
                }

                // Save button
                Button(
                    onClick = {
                        if (tagName.isNotBlank()) {
                            if (editingTag != null) {
                                viewModel.updateTag(
                                    editingTag!!.copy(
                                        name = tagName.trim(),
                                        colorHex = tagColor,
                                        emoji = tagEmoji,
                                    )
                                )
                            } else {
                                viewModel.createTag(
                                    name = tagName.trim(),
                                    colorHex = tagColor,
                                    emoji = tagEmoji,
                                )
                            }
                            showBottomSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = StitchPrimary,
                            contentColor = StitchOnPrimary,
                        ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = tagName.isNotBlank(),
                ) {
                    Text(
                        text = if (editingTag != null) "Save changes" else "Create tag",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Delete Confirmation dialog
    deleteConfirmTag?.let { tag ->
        AlertDialog(
            onDismissRequest = { deleteConfirmTag = null },
            title = {
                Text(
                    text = "Delete '${tag.name}'?",
                    fontWeight = FontWeight.Bold,
                    color = StitchOnSurface,
                )
            },
            text = {
                Text(
                    text = "Transactions tagged with '${tag.name}' will become untagged.",
                    color = StitchOnSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTag(tag.id)
                        deleteConfirmTag = null
                    }
                ) {
                    Text(text = "Delete", color = StitchError, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmTag = null }) {
                    Text(text = "Cancel", color = StitchOutline, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = StitchSurfaceContainerLowest,
        )
    }
}
