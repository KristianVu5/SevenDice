package bg.tu_varna.sit.si.abtmu.projectzar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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

@Composable
fun RollHistoryScreen(
    history: List<RollHistoryEntry>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember {
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = onBack) {
            Text("Към подготовката")
        }

        Text(
            text = "История на хвърлянията",
            style = MaterialTheme.typography.headlineSmall
        )

        if(history.isEmpty()) {
            Text("Няма хвърляния за показване")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(history, key = { entry -> entry.rollId }) { entry ->
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Хвърляне №${entry.rollId}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(dateFormat.format(Date(entry.rolledAt)))
                            Text(entry.results.joinToString(" . ") {die ->
                                "D${die.sides} -> ${die.value}"
                            })
                        }
                    }
                }
            }
        }
    }
}