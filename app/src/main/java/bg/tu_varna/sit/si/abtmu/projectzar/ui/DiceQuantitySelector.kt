package bg.tu_varna.sit.si.abtmu.projectzar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import bg.tu_varna.sit.si.abtmu.projectzar.ui.theme.ProjectZarTheme
import bg.tu_varna.sit.si.abtmu.projectzar.dice.MAX_DICE_PER_TYPE

@Composable
fun DiceQuantitySelector(
    sides: Int,
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "$sides страни", style = MaterialTheme.typography.titleMedium)
            DieFace(sides = sides, face = sides)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OutlinedIconButton(
                    onClick = { onQuantityChange(quantity - 1) },
                    enabled = quantity > 0,
                    modifier = Modifier.semantics { contentDescription = "Премахни зар с $sides страни" }
                ) {
                    Text("−")
                }
                Text(
                    text = quantity.toString(),
                    modifier = Modifier.widthIn(min = 24.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedIconButton(
                    onClick = { onQuantityChange(quantity + 1) },
                    enabled = quantity < MAX_DICE_PER_TYPE,
                    modifier = Modifier.semantics { contentDescription = "Добави зар с $sides страни" }
                ) {
                    Text("+")
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 184)
@Composable
private fun DiceQuantitySelectorPreview() {
    val quantity = rememberSaveable { mutableIntStateOf(0) }

    ProjectZarTheme {
        DiceQuantitySelector(
            sides = 6,
            quantity = quantity.intValue,
            onQuantityChange = { newQuantity ->
                quantity.intValue = newQuantity
            },
            modifier = Modifier.padding(8.dp)
        )
    }
}
