package bg.tu_varna.sit.si.abtmu.projectzar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import bg.tu_varna.sit.si.abtmu.projectzar.dice.DiceType

@Composable
fun DiceDetailsScreen(
    die: DiceType,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    ScrollablePage(onBack, modifier, backLabel = "Към каталога", spacing = 16.dp) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DieFace(sides = die.sides, face = die.sides)
            Text(
                text = die.shapeName,
                style = MaterialTheme.typography.headlineMedium
            )
        }

        Text(text = "Брой страни: ${die.sides}")

        Text(text = "Възможни резултати: от 1 до ${die.sides}")

        Text(
            text = "Приложение в игрите",
            style = MaterialTheme.typography.titleMedium
        )

        Text(text = die.description)

    }
}
