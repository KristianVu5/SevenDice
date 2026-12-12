package bg.tu_varna.sit.si.abtmu.projectzar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import bg.tu_varna.sit.si.abtmu.projectzar.dice.diceCatalog
import bg.tu_varna.sit.si.abtmu.projectzar.ui.theme.ProjectZarTheme

@Composable
fun DiceCatalogScreen(
    onDieClick: (Int) -> Unit,
    modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Каталог на заровете",
            style = MaterialTheme.typography.headlineSmall
        )

        for (die in diceCatalog) {
            OutlinedCard(
                onClick = { onDieClick(die.sides) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DieFace(sides = die.sides, face = die.sides)
                    Column {
                        Text(
                            text = "${die.sides} страни",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(text = die.shapeName)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun DiceCatalogPreview() {
    ProjectZarTheme {
        DiceLandPage(section = DiceLandSection.Catalog) {
            DiceCatalogScreen(onDieClick = {})
        }
    }
}
