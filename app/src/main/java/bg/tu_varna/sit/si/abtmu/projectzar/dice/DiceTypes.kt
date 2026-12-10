package bg.tu_varna.sit.si.abtmu.projectzar.dice

data class DiceType(val sides: Int,
                    val shapeName: String,
                    val description: String)

val diceCatalog = listOf(
    DiceType(4,
        "Тетраедър",
        "Използва се в ролеви игри за определяне на малки бонуси и ефекти."),
    DiceType(6,
        "Куб",
        "Класическият зар, използван в табла и много настолни игри."),
    DiceType(8,
        "Октаедър",
        "Използва се в ролеви игри за определяне на стойността на различни ефекти."),
    DiceType(10,
        "Петоъгълен трапецоедър",
        "Два такива зара могат да се използват за генериране на процентен резултат."),
    DiceType(12,
        "Додекаедър",
        "Подходящ е за игри с дванадесет възможни събития или резултата."),
    DiceType(20,
        "Икосаедър",
        "Използва се в ролеви игри за определяне на успеха на дадено действие.")
)

val supportedDiceSides = diceCatalog.map { it.sides }
const val MAX_DICE_PER_TYPE = 40
