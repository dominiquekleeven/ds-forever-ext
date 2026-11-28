package com.jrees.wowcompanion

import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipFile

/** Official archives are local test inputs, never repository/APK assets. */
class NavigationStartupTest {
    private lateinit var tmp: File
    private val all = ThirdPartyAddons.ALL
    private val running = DependencyAddons.gameRunning
    private val a = ThirdPartyAddons.SHORTESTPATH
    private val choices = hashMapOf<String, Boolean>()
    private val game get() = File(tmp, "game")
    private val addons get() = File(game, "Interface/AddOns")
    private val addon get() = File(addons, "ShortestPathForever")
    private val privateDir get() = File(tmp, "private")
    private val archive get() = File(System.getenv("SPF_ZIP") ?: "/tmp/opencode/ds-ext-navigation/ShortestPathForever-v1.45.3-forever.zip")

    private fun start() = ThirdPartyAddons.start(object : ThirdPartyAddons.Store {
        override fun get(k: String, d: Boolean) = choices[k] ?: d
        override fun put(k: String, v: Boolean) { choices[k] = v }
    }, privateDir)

    @Before fun up() {
        tmp = Files.createTempDirectory("navigation-startup").toFile()
        ThirdPartyAddons.ALL = listOf(a)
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

    private fun record() {
        privateDir.mkdirs()
        File(privateDir, "state.json").writeText(JSONObject().put("shortestpath/core", JSONObject()
            .put("in", a.core.tag).put("folders", JSONArray(a.core.folders))).toString())
        start()
    }

    private fun syntheticInstall() {
        val required = listOf("Core/API.lua", "Core/APIInput.lua", "Core/APIStops.lua", "Libs/ForeverCore/Core/Loader.lua", "Libs/ForeverCore/Core/APIKit.lua", "Libs/ForeverCore/Core/API.lua", "Libs/ForeverCore/Begin.lua", "Libs/ForeverCore/End.lua")
        File(addon, "ShortestPathForever.toc").apply {
            parentFile.mkdirs()
            writeText("## Interface: 16001\n## Version: 1.45.3\n" + required.joinToString("\n") + "\n")
        }
        required.forEach { File(addon, it).apply { parentFile.mkdirs(); writeText("-- test core") } }
        record()
    }

    private fun cacheArchive() {
        File(privateDir, "dl/${a.core.asset}").apply { parentFile.mkdirs(); archive.copyTo(this, overwrite = true) }
        File(privateDir, "state.json").writeText(JSONObject().put("shortestpath/core", JSONObject().put("zip", a.core.tag)).toString())
        start()
    }

    @Test fun installsByDefaultOnceAndOptOutPersists() {
        assertTrue(ThirdPartyAddons.coreWanted(a))
        ThirdPartyAddons.setCore(a, false)
        start()
        assertFalse(ThirdPartyAddons.coreWanted(a))
        ThirdPartyAddons.applyAtStart(game, fetchSmall = false)
        assertFalse(addon.exists())
        assertFalse(ThirdPartyAddons.coreWanted(a))
    }

    @Test fun eachStartupEnablesOnlyWantedNavigationAndUninstallPreservesSharedFiles() {
        syntheticInstall()
        val txt = File(game, "WTF/Account/FAKE/AddOns.txt").apply { parentFile.mkdirs() }
        val before = "ShortestPathForever: disabled\r\nQuestie: disabled\r\nQuestieDB: disabled\r\nOther: disabled\r\n"
        txt.writeText(before)
        val keep = listOf("Questie/user.txt", "QuestieDB/user.txt", "Other/user.txt").map { n ->
            File(addons, n).apply { parentFile.mkdirs(); writeText(n) }
        } + File(game, "WTF/Account/FAKE/SavedVariables/ShortestPathForever.lua").apply {
            parentFile.mkdirs(); writeText("keep player settings")
        }
        val line = ThirdPartyAddons.applyAtStart(game, fetchSmall = false)
        assertTrue(line, line.contains("Shortest Path Forever dependencies installed and enabled"))
        assertEquals(before.replace("ShortestPathForever: disabled", "ShortestPathForever: enabled"), txt.readText())
        assertEquals(before, txt.parentFile.listFiles()!!.single { it.name.startsWith("AddOns.txt.dsf-before-") }.readText())
        assertEquals(ThirdPartyAddons.Kind.INSTALLED, ThirdPartyAddons.status(a, "core").kind)
        val expected = keep.associateWith { it.readText() }
        ThirdPartyAddons.setCore(a, false)
        start()
        ThirdPartyAddons.applyAtStart(game, fetchSmall = false)
        assertFalse(addon.exists())
        assertTrue(File(game, "Interface/${DependencyAddons.BACKUP}").listFiles()!!.any { it.name.startsWith("ShortestPathForever-") })
        for ((file, text) in expected) assertEquals(file.path, text, file.readText())
        assertFalse(ThirdPartyAddons.coreWanted(a))
    }

    @Test fun missingForeverTocFolderOrLoadFileCannotReportReady() {
        syntheticInstall()
        File(addon, "Core/API.lua").delete()
        assertNotNull(ThirdPartyAddons.shortestPathProblem(addon))
        var line = ThirdPartyAddons.applyAtStart(game, fetchSmall = false)
        assertTrue(line, line.contains("Shortest Path Forever not ready"))
        assertFalse(ThirdPartyAddons.coreInstalled(a))
        syntheticInstall()
        File(addon, "ShortestPathForever.toc").renameTo(File(addon, "ShortestPathForever_Vanilla.toc"))
        ThirdPartyAddons.repairMissing(game)
        assertFalse(ThirdPartyAddons.coreInstalled(a))
        assertTrue(File(addon, "ShortestPathForever_Vanilla.toc").isFile)
        syntheticInstall()
        addon.deleteRecursively()
        line = ThirdPartyAddons.applyAtStart(game, fetchSmall = false)
        assertTrue(line, line.contains("not ready"))
        assertNotEquals(ThirdPartyAddons.Kind.INSTALLED, ThirdPartyAddons.status(a, "core").kind)
    }

    @Test fun actualPinnedArchiveInstallsAndRepairsWithoutTouchingUnknownFiles() {
        assumeTrue("provide SPF_ZIP", archive.isFile)
        assertEquals(a.core.bytes, archive.length())
        assertEquals(a.core.sha256, DependencyAddons.sha256(archive))
        ZipFile(archive).use { z ->
            assertEquals(setOf("ShortestPathForever"), z.entries().asSequence().map { it.name.substringBefore('/') }.toSet())
        }
        val keep = File(addons, "Other/user.txt").apply { parentFile.mkdirs(); writeText("unknown addon") }
        cacheArchive()
        var line = ThirdPartyAddons.applyAtStart(game, fetchSmall = false)
        assertTrue(line, line.contains("Shortest Path Forever 1.45.3 installed"))
        assertTrue(line, line.contains("dependencies installed and enabled"))
        assertNull(ThirdPartyAddons.shortestPathProblem(addon))
        assertEquals(a.core.folders, ThirdPartyAddons.folders(a, "core"))
        assertTrue(File(addon, "Libs/ForeverCore/LICENSE").isFile)
        assertTrue(File(addon, "LICENSE").isFile)
        File(addon, "ShortestPathForever.toc").delete()
        File(addon, "user-marker.txt").writeText("preserve old copy")
        ThirdPartyAddons.repairMissing(game)
        assertFalse(ThirdPartyAddons.coreInstalled(a))
        cacheArchive()
        line = ThirdPartyAddons.applyAtStart(game, fetchSmall = false)
        assertTrue(line, line.contains("dependencies installed and enabled"))
        assertNull(ThirdPartyAddons.shortestPathProblem(addon))
        val backup = File(game, "Interface/${DependencyAddons.BACKUP}").listFiles()!!.single { it.name.startsWith("ShortestPathForever-") }
        assertEquals("preserve old copy", File(backup, "user-marker.txt").readText())
        assertEquals("unknown addon", keep.readText())
    }

    @Test fun migrationPreservesSpfAndMovesOnlyRecordedTomTom() {
        syntheticInstall()
        val old = File(addons, "TomTom/user.txt").apply { parentFile.mkdirs(); writeText("managed") }
        val saved = File(game, "WTF/Account/FAKE/SavedVariables/TomTom.lua").apply { parentFile.mkdirs(); writeText("settings") }
        val spfMarker = File(addon, "user.txt").apply { writeText("keep SPF") }
        File(privateDir, "state.json").writeText(JSONObject()
            .put("shortestpath/core", JSONObject().put("in", a.core.tag).put("folders", JSONArray(a.core.folders)))
            .put("tomtom/core", JSONObject().put("in", ThirdPartyAddons.TOMTOM.core.tag).put("folders", JSONArray(listOf("TomTom")))).toString())
        choices.remove("shortestpath.navigation1128")
        choices["tomtom.navigation1125"] = true
        choices["tomtom.core"] = true
        ThirdPartyAddons.ALL = listOf(a, ThirdPartyAddons.TOMTOM)
        start()
        ThirdPartyAddons.applyAtStart(game, fetchSmall = false)
        assertFalse(old.exists())
        val backup = File(game, "Interface/${DependencyAddons.BACKUP}").listFiles()!!.single { it.name.startsWith("TomTom-") }
        assertEquals("managed", File(backup, "user.txt").readText())
        assertEquals("settings", saved.readText())
        assertEquals("keep SPF", spfMarker.readText())
        ThirdPartyAddons.setCore(ThirdPartyAddons.TOMTOM, true)
        start()
        assertTrue(ThirdPartyAddons.coreWanted(ThirdPartyAddons.TOMTOM))
    }

    @Test fun unrecordedTomTomIsNotMoved() {
        val manual = File(addons, "TomTom/user.txt").apply { parentFile.mkdirs(); writeText("manual") }
        ThirdPartyAddons.ALL = listOf(a, ThirdPartyAddons.TOMTOM)
        ThirdPartyAddons.applyAtStart(game, fetchSmall = false)
        assertEquals("manual", manual.readText())
    }
}
