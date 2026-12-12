package bg.tu_varna.sit.si.abtmu.projectzar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import bg.tu_varna.sit.si.abtmu.projectzar.dice.RollHistoryEntry
import java.text.DateFormat
import java.util.Date
import androidx.compose.ui.tooling.preview.Preview
import bg.tu_varna.sit.si.abtmu.projectzar.dice.DieResult
import bg.tu_varna.sit.si.abtmu.projectzar.ui.theme.ProjectZarTheme

@Composable
fun RollHistoryScreen(
    history: RollHistoryState,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onOpenResult: (Long) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState()
) {
    val dateFormat = remember {
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = onBack) {
            Text("Към менюто")
        }

        Text(
            text = "История на хвърлянията",
            style = MaterialTheme.typography.headlineSmall
        )

        when (history) {
            RollHistoryState.Loading -> Text("Зареждане на историята…")
            RollHistoryState.ReadError -> {
                Text("Историята не се зареди", color = MaterialTheme.colorScheme.error)
                Button(onClick = onRetry) { Text("Опитай отново") }
            }
            is RollHistoryState.Loaded -> if (history.entries.isEmpty()) {
                Text("Няма хвърляния за показване")
            } else {
                LazyColumn(state = listState, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(history.entries, key = { entry -> entry.rollId }) { entry ->
                        OutlinedCard(onClick = { onOpenResult(entry.rollId) }, modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Хвърляне №${entry.rollId}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(dateFormat.format(Date(entry.rolledAt)))
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    for (die in entry.results) {
                                        DieFace(sides = die.sides, face = die.value)
                                    }
                                }
                                Text(
                                    text = "Общо: ${entry.total}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryPreviewContent(history: RollHistoryState) {
    ProjectZarTheme {
        DiceLandPage(section = DiceLandSection.History) {
            RollHistoryScreen(history = history, onRetry = {}, onBack = {}, onOpenResult = {})
        }
    }
}

@Preview(name = "Грешка при четене", showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun RollHistoryReadErrorPreview() {
    HistoryPreviewContent(RollHistoryState.ReadError)
}

@Preview(name = "Зареждане", showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun RollHistoryLoadingPreview() {
    HistoryPreviewContent(RollHistoryState.Loading)
}

@Preview(name = "Празна история", showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun RollHistoryEmptyPreview() {
    HistoryPreviewContent(RollHistoryState.Loaded(emptyList()))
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

    HistoryPreviewContent(RollHistoryState.Loaded(listOf(sampleRoll)))
}
