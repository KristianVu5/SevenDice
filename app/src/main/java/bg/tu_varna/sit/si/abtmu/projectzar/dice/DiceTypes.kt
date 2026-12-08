package bg.tu_varna.sit.si.abtmu.projectzar.dice

data class DiceType(val sides: Int, val shapeName: String)

val diceCatalog = listOf(
    DiceType(4, "Тетраедър"),
    DiceType(6, "Куб"),
    DiceType(8, "Октаедър"),
    DiceType(10, "Петоъгълен трапецоедър"),
    DiceType(12, "Додекаедър"),
    DiceType(20, "Икосаедър")
)

val supportedDiceSides = diceCatalog.map { it.sides }
const val MAX_DICE_PER_TYPE = 40
