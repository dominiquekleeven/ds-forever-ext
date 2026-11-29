package com.jrees.wowcompanion

import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** SPF retirement uses only recorded ownership, never a downloaded archive or a device. */
class NavigationStartupTest {
    private lateinit var tmp: File
    private val all = ThirdPartyAddons.ALL
    private val running = DependencyAddons.gameRunning
    private val choices = hashMapOf<String, Boolean>()
    private val game get() = File(tmp, "game")
    private val addon get() = File(game, "Interface/AddOns/ShortestPathForever")
    private val disabled get() = File(game, "Interface/AddOns-disabled-dsforever")
    private val privateDir get() = File(tmp, "private")

    private fun start() = ThirdPartyAddons.start(object : ThirdPartyAddons.Store {
        override fun get(k: String, d: Boolean) = choices[k] ?: d
        override fun put(k: String, v: Boolean) { choices[k] = v }
    }, privateDir)

    @Before fun up() {
        tmp = Files.createTempDirectory("navigation-retirement").toFile()
        ThirdPartyAddons.ALL = emptyList()
        ThirdPartyAddons.noFetch = true
        DependencyAddons.gameRunning = { false }
        start()
    }

    @After fun down() {
        ThirdPartyAddons.ALL = all
        ThirdPartyAddons.noFetch = false
        DependencyAddons.gameRunning = running
        tmp.deleteRecursively()
    }

    private fun record(folders: List<String> = listOf("ShortestPathForever")) {
        privateDir.mkdirs()
        File(privateDir, "state.json").writeText(JSONObject().put("shortestpath/core", JSONObject()
            .put("in", "v1.45.3").put("folders", JSONArray(folders))).toString())
        start()
    }

    private fun marker(file: File, text: String): File = file.apply { parentFile!!.mkdirs(); writeText(text) }

    @Test fun noManagedSpfOrNewNavigationDefaultAndOptOutsPersist() {
        choices["questie.replacement1122"] = true
        choices["questie.core"] = false
        choices["shortestpath.core"] = false
        choices["tomtom.core"] = false
        start(); start()
        assertFalse(all.any { it.id == "shortestpath" })
        assertFalse(choices.getValue("questie.core"))
        assertFalse(choices.getValue("shortestpath.core"))
        assertFalse(choices.getValue("tomtom.core"))
        assertFalse(choices.containsKey("shortestpath.navigation1128"))
    }

    @Test fun managedInstallMovesWholeOnceWithoutDeletingOrChangingPlayerData() {
        marker(File(addon, "user.txt"), "managed SPF")
        record()
        val keep = listOf(
            marker(File(disabled, "ShortestPathForever/user.txt"), "old disabled SPF"),
            marker(File(game, "Interface/AddOns/Other/user.txt"), "unknown addon"),
            marker(File(game, "Interface/AddOns/Questie/user.txt"), "Questie"),
            marker(File(game, "Interface/AddOns/QuestieDB/user.txt"), "QuestieDB"),
            marker(File(game, "Interface/AddOns/TomTom/user.txt"), "manual TomTom"),
            marker(File(game, "WTF/Account/FAKE/SavedVariables/ShortestPathForever.lua"), "settings"),
            marker(File(game, "WTF/Account/FAKE/AddOns.txt"), "ShortestPathForever: enabled\r\nQuestie: disabled\r\n")
        ).associateWith { it.readText() }
        val line = ThirdPartyAddons.applyAtStart(game, fetchSmall = false)
        assertTrue(line, line.contains("Shortest Path Forever moved to disabled storage"))
        assertFalse(addon.exists())
        assertEquals("managed SPF", File(disabled, "ShortestPathForever~2/user.txt").readText())
        assertFalse(ThirdPartyAddons.retireShortestPath(game))
        start(); ThirdPartyAddons.applyAtStart(game, fetchSmall = false)
        assertEquals(setOf("ShortestPathForever", "ShortestPathForever~2"), disabled.list()!!.toSet())
        keep.forEach { (file, text) -> assertEquals(file.path, text, file.readText()) }
    }

    @Test fun unrecordedManualSpfIsNotAdoptedMovedOrEnabled() {
        val manual = marker(File(addon, "user.txt"), "manual SPF")
        choices["shortestpath.core"] = true
        start(); ThirdPartyAddons.applyAtStart(game, fetchSmall = false)
        assertEquals("manual SPF", manual.readText())
        assertFalse(disabled.exists())
    }

    @Test fun runningGameDefersMoveAndKeepsOwnershipForNextStart() {
        marker(File(addon, "user.txt"), "managed SPF"); record()
        DependencyAddons.gameRunning = { true }
        assertTrue(runCatching { ThirdPartyAddons.retireShortestPath(game) }.isFailure)
        assertTrue(addon.exists()); assertFalse(disabled.exists())
        DependencyAddons.gameRunning = { false }
        assertTrue(ThirdPartyAddons.retireShortestPath(game))
        assertEquals("managed SPF", File(disabled, "ShortestPathForever/user.txt").readText())
    }

    @Test fun invalidRecordedFoldersAndLinksCannotMoveUnrelatedFiles() {
        val manual = marker(File(addon, "user.txt"), "keep")
        record(listOf("../Other"))
        assertTrue(runCatching { ThirdPartyAddons.retireShortestPath(game) }.isFailure)
        assertEquals("keep", manual.readText())
        record()
        val outside = File(tmp, "outside").apply { mkdirs() }
        Files.createSymbolicLink(disabled.toPath(), outside.toPath())
        assertTrue(runCatching { ThirdPartyAddons.retireShortestPath(game) }.isFailure)
        assertEquals("keep", manual.readText())
        Files.delete(disabled.toPath())
    }
}
