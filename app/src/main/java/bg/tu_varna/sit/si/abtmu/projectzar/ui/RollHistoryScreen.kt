package bg.tu_varna.sit.si.abtmu.projectzar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import bg.tu_varna.sit.si.abtmu.projectzar.dice.DieResult
import bg.tu_varna.sit.si.abtmu.projectzar.dice.HistoryDeletion
import bg.tu_varna.sit.si.abtmu.projectzar.dice.RollHistoryEntry
import bg.tu_varna.sit.si.abtmu.projectzar.ui.theme.ProjectZarTheme
import java.text.DateFormat
import java.util.Date
import java.util.Locale

internal fun rollDateFormat(): DateFormat =
    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale.forLanguageTag("bg-BG"))

@Composable
fun RollHistoryScreen(
    history: ReadState<List<RollHistoryEntry>>,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onOpenResult: (Long) -> Unit,
    onReuse: (RollHistoryEntry) -> Unit,
    onDelete: (HistoryDeletion) -> Unit,
    deletion: DeletionState,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState()
) {
    var pending by remember { mutableStateOf<HistoryDeletion?>(null) }
    val busy = deletion == DeletionState.Deleting
    val dateFormat = remember { rollDateFormat() }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        GameBack("Към менюто", onBack, Modifier.padding(top = 12.dp))
        if (deletion == DeletionState.Failed) {
            Text("Изтриването не успя. Опитай пак.", color = MaterialTheme.colorScheme.error)
        }
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                Text("История на хвърлянията", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
            }
            when (history) {
                ReadState.Loading -> item { Text("Зареждане на историята…") }
                ReadState.ReadError -> item {
                    Text("Историята не се зареди", color = MaterialTheme.colorScheme.error)
                    GameButton("Опитай отново", onRetry, Modifier.padding(top = 8.dp))
                }
                is ReadState.Loaded -> if (history.data.isEmpty()) {
                    item {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            DieFace(20, 20, angle = -12f)
                            Text("Няма хвърляния за показване")
                        }
                    }
                } else {
                    item(key = "actions") {
                        FlowRow(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            itemVerticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Записи: ${history.data.size}", fontWeight = FontWeight.Bold)
                            GameButton("Изчисти историята", {
                                pending = HistoryDeletion.All(history.data.maxOf { it.rollId })
                            }, section = DiceLandSection.History, enabled = !busy)
                        }
                    }
                    items(history.data, key = { it.rollId }) { entry ->
                        HistoryCard(
                            entry, dateFormat.format(Date(entry.rolledAt)), enabled = !busy,
                            onOpen = { onOpenResult(entry.rollId) },
                            onReuse = { onReuse(entry) },
                            onDelete = { pending = HistoryDeletion.Single(entry.rollId) }
                        )
                    }
                }
            }
        }
    }

    pending?.let { target ->
        val all = target is HistoryDeletion.All
        AlertDialog(
            onDismissRequest = { pending = null },
            title = {
                Text(when (target) {
                    is HistoryDeletion.Single -> "Да изтрия ли хвърляне №${target.id}?"
                    is HistoryDeletion.All -> "Да изчистя ли цялата история?"
                })
            },
            text = {
                Text(if (all) "Всички записани хвърляния и резултатите им ще се изтрият завинаги. Статистиката ще се нулира."
                    else "Резултатите от това хвърляне ще се изтрият завинаги и ще отпаднат от статистиката.")
            },
            confirmButton = {
                TextButton(onClick = { pending = null; onDelete(target) }, enabled = !busy) {
                    Text(if (all) "Изтрий всичко" else "Потвърди изтриването", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("Отказ") } }
        )
    }
}

@Composable
private fun HistoryCard(
    entry: RollHistoryEntry,
    date: String,
    enabled: Boolean,
    onOpen: () -> Unit,
    onReuse: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(shape = RoundedCornerShape(22.dp), color = Color(0xFFFFFBF8), shadowElevation = 2.dp) {
        Column(Modifier.fillMaxWidth()) {
            Column(
                Modifier.fillMaxWidth().clickable(onClickLabel = "Виж подробности", onClick = onOpen)
                    .padding(start = 14.dp, end = 14.dp, top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.padding(end = 4.dp)) {
                        Text("Хвърляне №${entry.rollId}", fontWeight = FontWeight.Bold)
                        Text(date, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Общо: ${entry.total}",
                        Modifier.background(DiceLandSection.History.surface, RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        fontWeight = FontWeight.Bold)
                }
                Text(entry.quantities.entries.joinToString("  ·  ") { (sides, count) -> "$count × D$sides" },
                    style = MaterialTheme.typography.labelLarge, color = DiceLandSection.History.accent)
                LazyRow(Modifier.fillMaxWidth()) {
                    items(entry.results) { die -> DieFace(die.sides, die.value, size = 58.dp) }
                }
            }
            FlowRow(
                Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GameButton("Използвай отново", onReuse, enabled = enabled && entry.canReuse)
                TextButton(onClick = onDelete, enabled = enabled) {
                    Text("Изтрий", color = MaterialTheme.colorScheme.error)
                }
            }
            if (!entry.canReuse) {
                Text("Този набор е извън текущите ограничения за зарове.", Modifier.padding(12.dp))
            }
        }
    }
}

@Composable
private fun HistoryPreviewContent(history: ReadState<List<RollHistoryEntry>>) {
    ProjectZarTheme {
        DiceLandPage(section = DiceLandSection.History) {
            RollHistoryScreen(history = history, onRetry = {}, onBack = {}, onOpenResult = {},
                onReuse = {}, onDelete = {}, deletion = DeletionState.Idle)
        }
    }
}

@Preview(name = "Грешка при четене", showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun RollHistoryReadErrorPreview() {
    HistoryPreviewContent(ReadState.ReadError)
}

@Preview(name = "Зареждане", showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun RollHistoryLoadingPreview() {
    HistoryPreviewContent(ReadState.Loading)
}

@Preview(name = "Празна история", showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun RollHistoryEmptyPreview() {
    HistoryPreviewContent(ReadState.Loaded(emptyList()))
}

@Preview(name = "Записано хвърляне", showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun RollHistoryPreview() {
    val sampleRoll = RollHistoryEntry(
        rollId = 12L,
        rolledAt = 1_700_000_000_000L,
        results = listOf(
            DieResult(sides = 6, value = 4),
            DieResult(sides = 6, value = 4),
            DieResult(sides = 20, value = 17)
        )
    )

    HistoryPreviewContent(ReadState.Loaded(listOf(sampleRoll)))
}
