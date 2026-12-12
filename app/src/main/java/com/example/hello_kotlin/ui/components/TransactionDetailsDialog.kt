package com.example.hello_kotlin.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hello_kotlin.data.db.dao.TransactionWithTag
import com.example.hello_kotlin.data.db.entity.TagEntity
import com.example.hello_kotlin.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransactionDetailsDialog(
    transaction: TransactionWithTag,
    allTags: List<TagEntity>,
    onTagSelected: (tagId: Long) -> Unit,
    onDeleteTransaction: () -> Unit,
    onDismiss: () -> Unit,
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val currency = remember { NumberFormat.getCurrencyInstance(Locale("en", "IN")) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val source = transaction.accountName ?: transaction.senderAddress

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StitchSurfaceContainerLowest,
        title = {
            Text(
                if (transaction.isTagged) "Transaction details" else "Tag transaction",
                fontWeight = FontWeight.SemiBold,
                fontSize = 21.sp,
            )
        },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val debit = transaction.type == "DEBIT"
                Text(
                    "${if (debit) "Debit" else "Credit"}  ·  ${dateFormat.format(Date(transaction.timestamp))}",
                    color = StitchOnSurfaceVariant,
                    fontSize = 13.sp,
                )
                Text(
                    currency.format(transaction.amount),
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    color = if (debit) StitchOnSurface else StitchAccentGreen,
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        source,
                        Modifier.weight(1f),
                        color = StitchOnSurface,
                        fontWeight = FontWeight.Medium,
                    )
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(source))
                            Toast.makeText(context, "Copied: $source", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(Icons.Outlined.ContentCopy, "Copy merchant", tint = StitchPrimary)
                    }
                }
                Text("Original description", color = StitchOnSurfaceVariant, fontSize = 13.sp)
                Text(
                    transaction.rawMessage,
                    Modifier.fillMaxWidth()
                        .background(StitchSurfaceContainerLow, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    color = StitchOnSurface,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
                Text(
                    if (transaction.isTagged) "Change tag" else "Choose a tag",
                    color = StitchOnSurface,
                    fontWeight = FontWeight.SemiBold,
                )
                if (allTags.isEmpty())
                    Text("Create a tag in Tags first.", color = StitchOnSurfaceVariant)
                ChoiceRows(6.dp) {
                    allTags.forEach { tag ->
                        val selected = transaction.tagId == tag.id
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onTagSelected(tag.id)
                                onDismiss()
                            },
                            label = {
                                Text(
                                    listOfNotNull(tag.emoji, tag.name).joinToString(" "),
                                    fontSize = 13.sp,
                                )
                            },
                            leadingIcon = {
                                Box(
                                    Modifier.size(9.dp)
                                        .background(tagTint(tag.colorHex), CircleShape)
                                )
                            },
                            border =
                                BorderStroke(
                                    1.dp,
                                    if (selected) StitchPrimary else StitchOutlineVariant,
                                ),
                            colors =
                                FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StitchPrimaryContainer,
                                    selectedLabelColor = StitchOnPrimaryContainer,
                                ),
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDeleteTransaction()
                    onDismiss()
                }
            ) {
                Text("Delete", color = StitchError)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}
