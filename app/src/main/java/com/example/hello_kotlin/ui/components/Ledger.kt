package com.example.hello_kotlin.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hello_kotlin.ui.theme.*
import com.example.hello_kotlin.viewmodel.AutoTagViewModel
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

fun tagTint(hex: String?): Color =
    try {
        if (hex == null) StitchOutline else Color(android.graphics.Color.parseColor(hex))
    } catch (_: IllegalArgumentException) {
        StitchPrimary
    }

@Composable
fun PageHeader(
    title: String,
    leading: @Composable RowScope.() -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp).heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Text(
            title,
            Modifier.weight(1f).semantics { heading() },
            color = StitchOnSurface,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.9).sp,
        )
        actions()
    }
}

@Composable
fun SectionTitle(title: String, detail: String? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title,
            Modifier.weight(1f).semantics { heading() },
            color = StitchOnSurface,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.3).sp,
        )
        if (detail != null) Text(detail, color = StitchOnSurfaceVariant, fontSize = 13.sp)
    }
}

@Composable
fun LedgerPanel(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = StitchSurfaceContainerLowest,
        border = BorderStroke(1.dp, StitchOutlineVariant),
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
fun SummaryPanel(content: @Composable ColumnScope.() -> Unit) {
    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(HeroInk, Color(0xFF095758))))
    ) {
        // Fine curved lines inspired by the engraving on a banknote.
        Canvas(Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            repeat(18) { i ->
                val shift = i * w * 0.016f
                val curve =
                    Path().apply {
                        moveTo(w * .58f + shift, -h * .1f)
                        cubicTo(
                            w * .82f + shift,
                            h * .12f,
                            w * .55f + shift,
                            h * .42f,
                            w * 1.05f,
                            h * .64f - shift * .45f,
                        )
                    }
                drawPath(curve, HeroMint.copy(alpha = .16f), style = Stroke(.8.dp.toPx()))
            }
        }
        Column(Modifier.fillMaxWidth().padding(20.dp), content = content)
    }
}

@Composable
fun EmptyPanel(
    icon: ImageVector,
    title: String,
    hint: String,
    action: @Composable () -> Unit = {},
) {
    LedgerPanel {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                icon,
                null,
                Modifier.size(46.dp)
                    .background(StitchPrimaryContainer, RoundedCornerShape(14.dp))
                    .padding(11.dp),
                tint = StitchOnPrimaryContainer,
            )
            Text(
                title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
            )
            Text(
                hint,
                color = StitchOnSurfaceVariant,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
            )
            action()
        }
    }
}

@Composable
fun MonthMenu(month: YearMonth, onSelect: (YearMonth) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val format = remember { DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault()) }
    val current = YearMonth.now()
    Box {
        TextButton(onClick = { open = true }, contentPadding = PaddingValues(horizontal = 8.dp)) {
            Text(month.format(format), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Icon(Icons.Default.KeyboardArrowDown, "Select month", Modifier.size(20.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            repeat(12) {
                val option = current.minusMonths(it.toLong())
                DropdownMenuItem(
                    text = {
                        Text(
                            option.format(format),
                            color = if (option == month) StitchPrimary else StitchOnSurface,
                        )
                    },
                    onClick = {
                        open = false
                        onSelect(option)
                    },
                )
            }
        }
    }
}

@Composable
fun PeriodTabs(selected: String, onSelect: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .selectableGroup()
            .background(StitchSurfaceContainer, RoundedCornerShape(16.dp))
            .padding(4.dp)
    ) {
        listOf("Week", "Month", "Year").forEach { period ->
            val active = selected == period
            val fill by
                animateColorAsState(
                    if (active) StitchSurfaceContainerLowest else Color.Transparent,
                    label = "period",
                )
            Box(
                Modifier.weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(fill)
                    .selectable(active, role = Role.Tab, onClick = { onSelect(period) })
                    .heightIn(min = 40.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    period,
                    color = if (active) StitchPrimary else StitchOnSurfaceVariant,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 14.sp,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatementSheet(viewModel: AutoTagViewModel, onClose: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = StitchSurfaceContainerLowest,
    ) {
        Box(
            Modifier.fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            PassbookSettingsContent(autoTagViewModel = viewModel, onImportComplete = onClose)
        }
    }
}

// Keep chips and swatches fully visible without relying on the experimental FlowRow ABI.
@Composable
fun ChoiceRows(horizontalGap: Dp, verticalGap: Dp = 0.dp, content: @Composable () -> Unit) {
    Layout(content = content, modifier = Modifier.fillMaxWidth()) { children, constraints ->
        val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val columnGap = horizontalGap.roundToPx()
        val rowGap = verticalGap.roundToPx()
        var x = 0
        var y = 0
        var rowHeight = 0
        val positions =
            children.map { child ->
                val item = child.measure(childConstraints)
                if (x > 0 && x + item.width > constraints.maxWidth) {
                    x = 0
                    y += rowHeight + rowGap
                    rowHeight = 0
                }
                val position = Triple(item, x, y)
                x += item.width + columnGap
                rowHeight = maxOf(rowHeight, item.height)
                position
            }
        layout(
            constraints.maxWidth,
            (y + rowHeight).coerceIn(constraints.minHeight, constraints.maxHeight),
        ) {
            positions.forEach { (item, left, top) -> item.placeRelative(left, top) }
        }
    }
}
