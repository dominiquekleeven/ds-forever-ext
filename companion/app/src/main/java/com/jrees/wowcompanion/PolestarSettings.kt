package com.jrees.wowcompanion

/** Common controls share the existing character settings and game bridge. */
object PolestarSettings {
    const val TITLE = "Polestar settings"
    data class Option(val label: String, val detail: String, val bit: Int)
    val options = listOf(
        Option("Auto quest", "Accept and turn in guide quests.", PolestarQol.QUEST),
        Option("Auto vendor", "Sell grey items and buy guide supplies.", PolestarQol.VENDOR),
        Option("Auto repair", "Repair gear at a vendor.", PolestarQol.REPAIR),
        Option("Top screen", "Show Polestar windows on the top screen.", 0)
    )

    fun available(): Boolean = GameUi.character != null && PolestarQol.have
    fun on(option: Option): Boolean = if (option.bit == 0) !GameUi.swWant(GameUi.SW_PS)
        else PolestarQol.on(GameUi.character, option.bit)

    fun status(option: Option): String = when {
        !available() -> "Waiting for Polestar"
        option.bit == 0 -> if (on(option)) "On" else "Off"
        else -> PolestarQol.line(GameUi.character, option.bit, "On", "Off")
    }

    fun toggle(index: Int): Boolean {
        val option = options.getOrNull(index) ?: return false
        if (!available()) return false
        if (option.bit == 0) GameUi.setSwitch(GameUi.SW_PS, !GameUi.swWant(GameUi.SW_PS))
        else PolestarQol.set(GameUi.character, option.bit, !on(option))
        return true
    }
}
