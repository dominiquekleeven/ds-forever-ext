package com.jrees.wowcompanion

import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files

/**
 * Questie is the quest add-on the replacement brought in; Polestar is back beside it (the user, 2026-11-29: "bring Polestar back
 * alongside Questie"). The two choices stay independent.
 */
class QuestieReplacementTest {
    private lateinit var tmp: File
    private val choices = HashMap<String, Boolean>()
    private val all = ThirdPartyAddons.ALL
    private val running = DependencyAddons.gameRunning
    private val game get() = File(tmp, "game")
    private val privateDir get() = File(tmp, "private")
    private fun start() = ThirdPartyAddons.start(object : ThirdPartyAddons.Store {
        override fun get(k: String, d: Boolean) = choices[k] ?: d
        override fun put(k: String, v: Boolean) { choices[k] = v }
    }, privateDir)

    @Before fun up() {
        tmp = Files.createTempDirectory("questie-replacement").toFile()
        ThirdPartyAddons.noFetch = true
        DependencyAddons.gameRunning = { false }
    }
    @After fun down() {
        tmp.deleteRecursively()
        ThirdPartyAddons.ALL = all
        ThirdPartyAddons.noFetch = false
        DependencyAddons.gameRunning = running
    }

    @Test fun officialPinAndMenuKeepQuestieBesidePolestar() {
        val a = ThirdPartyAddons.QUESTIE
        assertEquals("Questie/Questie", a.repo)
        assertEquals("bundle/v12.12.0+v1.1.4", a.core.tag)
        assertEquals(88_661_277L, a.core.bytes)
        assertEquals("116eadd5833836d1b8ff30c9c8b5aaf724bc2de75eea362d6eee3d9962506b5f", a.core.sha256)
        assertEquals(listOf("Questie"), a.core.folders)
        assertTrue(ThirdPartyAddons.ALL.any { it.id == "questie" })
        assertTrue(ThirdPartyAddons.ALL.any { it.id == "polestar" })
        assertTrue(SettingsTabs.shown(SettingsTabs.Block.ADDON_QUESTIE))
        assertTrue(SettingsTabs.shown(SettingsTabs.Block.ADDON_POLESTAR))
        assertTrue(SettingsTabs.shown(SettingsTabs.Block.POLESTAR_TOP))
        assertTrue(SettingsTabs.shown(SettingsTabs.Block.QUEST_TRACKING))
        assertEquals("Questie settings", a.settings)
        assertFalse(a.base)
    }

    @Test fun replacementIsWantedOnceButLaterUninstallIsKept() {
        start()
        assertTrue(ThirdPartyAddons.coreWanted(ThirdPartyAddons.QUESTIE))
        ThirdPartyAddons.setCore(ThirdPartyAddons.QUESTIE, false)
        start()
        assertFalse(ThirdPartyAddons.coreWanted(ThirdPartyAddons.QUESTIE))
    }

    @Test fun aQuestieUninstallLeavesThePolestarChoiceAlone() {
        start()
        ThirdPartyAddons.setCore(ThirdPartyAddons.QUESTIE, false)
        assertFalse(ThirdPartyAddons.coreWanted(ThirdPartyAddons.QUESTIE))
        assertNull("Polestar keeps its own choice", ThirdPartyAddons.baseChoice(ThirdPartyAddons.POLESTAR))
    }

    @Test fun installationEnableTargetsOnlyQuestieAndItsDatabase() {
        val before = "Questie: disabled\r\nQuestieDB: disabled\r\nPolestar: disabled\r\nOther: disabled\r\n"
        val (after, count) = LauncherSetup.switchOn(before, setOf("Questie", "QuestieDB"))
        assertEquals(2, count)
        assertEquals("Questie: enabled\r\nQuestieDB: enabled\r\nPolestar: disabled\r\nOther: disabled\r\n", after)
    }
}
