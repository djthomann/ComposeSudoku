package de.tho.compose.sudoku.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 0 = leeres Feld
private const val PUZZLE =
    "530070000" +
            "600195000" +
            "098000060" +
            "800060003" +
            "400803001" +
            "700020006" +
            "060000280" +
            "000419005" +
            "000080079"

// ---------------------------------------------------------------------------
// State
// ---------------------------------------------------------------------------

class SudokuState(private val puzzle: String) {
    val given: List<Boolean> = puzzle.map { it != '0' }
    val cells = mutableStateListOf<Int>().apply { addAll(puzzle.map { it.digitToInt() }) }
    var selected by mutableStateOf<Int?>(null)

    fun select(index: Int) {
        selected = if (selected == index) null else index
    }

    fun input(number: Int) {
        val i = selected ?: return
        if (!given[i]) cells[i] = number
    }

    fun clear() = input(0)

    fun reset() {
        puzzle.forEachIndexed { i, c -> cells[i] = c.digitToInt() }
        selected = null
    }

    /** Gleiche Zeile, Spalte oder gleicher 3×3-Block */
    fun isPeer(a: Int, b: Int): Boolean {
        val sameRow = a / 9 == b / 9
        val sameCol = a % 9 == b % 9
        val sameBox = a / 27 == b / 27 && (a % 9) / 3 == (b % 9) / 3
        return sameRow || sameCol || sameBox
    }

    fun hasConflict(i: Int): Boolean {
        val v = cells[i]
        if (v == 0) return false
        return cells.indices.any { j -> j != i && cells[j] == v && isPeer(i, j) }
    }

    val isSolved: Boolean
        get() = cells.indices.all { cells[it] != 0 && !hasConflict(it) }
}

@Composable
fun rememberSudokuState(puzzle: String = PUZZLE) = remember(puzzle) { SudokuState(puzzle) }

// ---------------------------------------------------------------------------
// Screen
// ---------------------------------------------------------------------------

@Composable
fun SudokuScreen(state: SudokuState = rememberSudokuState()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Sudoku", style = MaterialTheme.typography.headlineMedium)

        SudokuBoard(
            state = state,
            modifier = Modifier
                // Nimmt nur den Platz, der nach Titel und Zahlenfeld übrig bleibt
                .weight(1f, fill = false)
                .widthIn(max = 600.dp)
        )

        NumberPad(
            onNumber = state::input,
            onClear = state::clear,
            onReset = state::reset,
            modifier = Modifier.widthIn(max = 600.dp)
        )

        if (state.isSolved) {
            Text(
                "Gelöst! 🎉",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Board
// ---------------------------------------------------------------------------

@Composable
fun SudokuBoard(state: SudokuState, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.onSurface
    val selected = state.selected
    val selectedValue = selected?.let { state.cells[it] } ?: 0

    Column(
        modifier = modifier
            .aspectRatio(1f)
            // Gitterlinien über die Zellen zeichnen: dünn innen, dick an den 3×3-Blöcken
            .drawWithContent {
                drawContent()
                val cell = size.width / 9
                for (k in 0..9) {
                    val stroke = if (k % 3 == 0) 3.dp.toPx() else 1.dp.toPx()
                    val p = (k * cell).coerceIn(stroke / 2, size.width - stroke / 2)
                    drawLine(lineColor, Offset(p, 0f), Offset(p, size.height), stroke)
                    drawLine(lineColor, Offset(0f, p), Offset(size.width, p), stroke)
                }
            }
    ) {
        for (row in 0 until 9) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                for (col in 0 until 9) {
                    val i = row * 9 + col
                    val value = state.cells[i]
                    SudokuCell(
                        value = value,
                        isGiven = state.given[i],
                        isSelected = i == selected,
                        isPeer = selected != null && state.isPeer(i, selected),
                        isSameNumber = value != 0 && value == selectedValue,
                        hasConflict = state.hasConflict(i),
                        onClick = { state.select(i) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun SudokuCell(
    value: Int,
    isGiven: Boolean,
    isSelected: Boolean,
    isPeer: Boolean,
    isSameNumber: Boolean,
    hasConflict: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val background = when {
        isSelected -> colors.primaryContainer
        isSameNumber -> colors.secondaryContainer
        isPeer -> colors.surfaceVariant
        else -> colors.surface
    }
    val textColor = when {
        hasConflict -> colors.error
        isGiven -> colors.onSurface
        else -> colors.primary
    }

    Box(
        modifier = modifier
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (value != 0) {
            Text(
                text = value.toString(),
                fontSize = 22.sp,
                fontWeight = if (isGiven) FontWeight.Bold else FontWeight.Normal,
                color = textColor
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Zahlenfeld
// ---------------------------------------------------------------------------

@Composable
fun NumberPad(
    onNumber: (Int) -> Unit,
    onClear: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (n in 1..9) {
                Button(
                    onClick = { onNumber(n) },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(n.toString(), fontSize = 18.sp)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onClear, modifier = Modifier.weight(1f)) {
                Text("Löschen")
            }
            OutlinedButton(onClick = onReset, modifier = Modifier.weight(1f)) {
                Text("Neustart")
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Preview
// ---------------------------------------------------------------------------

@Preview(showBackground = true, widthDp = 380, heightDp = 720)
@Composable
private fun SudokuPreview() {
    MaterialTheme {
        SudokuScreen()
    }
}