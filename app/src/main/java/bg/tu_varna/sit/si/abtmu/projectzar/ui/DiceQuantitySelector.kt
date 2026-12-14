package bg.tu_varna.sit.si.abtmu.projectzar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bg.tu_varna.sit.si.abtmu.projectzar.dice.MAX_DICE_PER_TYPE
import bg.tu_varna.sit.si.abtmu.projectzar.ui.theme.ProjectZarTheme
import kotlinx.coroutines.delay

@Composable
fun DiceQuantitySelector(
    sides: Int,
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var choosing by rememberSaveable(sides) { mutableStateOf(false) }
    OutlinedCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = "$sides страни", style = MaterialTheme.typography.titleMedium)
            DieFace(sides = sides, face = sides)
            Row(
                modifier = Modifier.widthIn(max = 184.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StepButton(
                    symbol = "−",
                    description = "Премахни зар с $sides страни",
                    enabled = quantity > 0,
                    onStep = { onQuantityChange(quantity - 1) },
                    modifier = Modifier.weight(1f)
                )
                val shape = RoundedCornerShape(14.dp)
                val colors = DiceLandSection.Prepare
                Box(
                    modifier = Modifier.weight(1.1f).heightIn(min = 48.dp)
                        .padding(vertical = 3.dp)
                        .clip(shape).background(colors.surface)
                        .border(1.dp, colors.accent, shape)
                        .clickable(role = Role.Button, onClickLabel = "Избери брой") { choosing = true }
                        .semantics { contentDescription = "Брой зарове D$sides: $quantity" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(quantity.toString(), color = colors.accent, fontSize = 20.sp,
                        fontWeight = FontWeight.Bold)
                }
                StepButton(
                    symbol = "+",
                    description = "Добави зар с $sides страни",
                    enabled = quantity < MAX_DICE_PER_TYPE,
                    onStep = { onQuantityChange(quantity + 1) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (choosing) {
        DiceQuantityDialog(
            sides = sides,
            quantity = quantity,
            onChoose = {
                onQuantityChange(it)
                choosing = false
            },
            onDismiss = { choosing = false }
        )
    }
}

@Composable
private fun StepButton(
    symbol: String,
    description: String,
    enabled: Boolean,
    onStep: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    var repeating by remember { mutableStateOf(false) }
    val currentStep by rememberUpdatedState(onStep)

    // Each update changes the quantity. Keep the same repeat timer and use the latest callback.
    LaunchedEffect(pressed, enabled, repeating) {
        if (!pressed || !enabled) {
            repeating = false
        } else if (repeating) {
            while (true) {
                delay(110)
                currentStep()
            }
        }
    }

    val color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else .32f)
    Box(
        modifier = modifier.heightIn(min = 48.dp).clip(CircleShape)
            .combinedClickable(
                interactionSource = interactions,
                indication = ripple(),
                enabled = enabled,
                role = Role.Button,
                onClick = onStep,
                onLongClickLabel = "Променяй броя при задържане",
                onLongClick = {
                    onStep()
                    repeating = true
                }
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.size(38.dp).border(1.dp, color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(symbol, color = color, fontSize = 22.sp)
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
