package com.jrees.wowcompanion

import android.content.SharedPreferences
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

/**
 * The Polestar quest guide is part of the base install again, beside Questie (the user, 2026-11-29: "bring Polestar back alongside
 * Questie"). One choice drives the add-on and the Quest tracking mode; a device that ran the retirement gets the guide back once.
 */
class PolestarGuideTest {
    private val savedBase = ThirdPartyAddons.baseChoice
    private val savedSetBase = ThirdPartyAddons.setBaseChoice

    @After fun down() {
        Settings.startForTest(null)
        ThirdPartyAddons.baseChoice = savedBase
        ThirdPartyAddons.setBaseChoice = savedSetBase
    }

    @Test fun oneChoiceDrivesTheGuideAndItsAddon() {
        assertEquals("vanilla", PolestarGuide.mode(null))
        assertTrue(PolestarGuide.ask(null))
        assertNull(PolestarGuide.wanted(null))
        assertEquals("polestar", PolestarGuide.mode(PolestarGuide.ON))
        assertFalse(PolestarGuide.ask(PolestarGuide.ON))
        assertEquals(true, PolestarGuide.wanted(PolestarGuide.ON))
        assertEquals("vanilla", PolestarGuide.mode(PolestarGuide.OFF))
        assertFalse(PolestarGuide.ask(PolestarGuide.OFF))
        assertEquals(false, PolestarGuide.wanted(PolestarGuide.OFF))
        assertEquals(listOf("vanilla", "polestar"), Settings.QUEST_TRACKING)
        assertTrue(Settings.ROUTE_MODES_ON)
        assertTrue(ThirdPartyAddons.ALL.any { it.id == "polestar" })
        assertTrue(ThirdPartyAddons.ALL.any { it.id == "questie" })
    }

    @Test fun theSwitchStoresTheChoiceAndTheAddonFollowsIt() {
        Settings.startForTest(Prefs())
        assertNull(Settings.polestarGuide)
        PolestarGuide.set(true)
        assertEquals(PolestarGuide.ON, Settings.polestarGuide)
        assertEquals("polestar", Settings.questTracking)
        assertTrue(ThirdPartyAddons.coreWanted(ThirdPartyAddons.POLESTAR))
        assertFalse("answered Yes: nothing to fetch ahead", ThirdPartyAddons.prefetch(ThirdPartyAddons.POLESTAR, "core"))
        PolestarGuide.set(false)
        assertEquals(PolestarGuide.OFF, Settings.polestarGuide)
        assertEquals("vanilla", Settings.questTracking)
        assertFalse(ThirdPartyAddons.coreWanted(ThirdPartyAddons.POLESTAR))
    }

    @Test fun aNewInstallIsAskedAndStaysVanilla() {
        Settings.startForTest(Prefs())
        assertNull(Settings.polestarGuide)
        assertTrue(PolestarGuide.ask(Settings.polestarGuide))
        assertEquals("vanilla", Settings.questTracking)
        assertNull(PolestarGuide.wanted(Settings.polestarGuide))
    }

    @Test fun anExistingInstallGetsTheGuideBackOnce() {
        val p = Prefs(HashMap(mapOf("questTrackingSafePath" to true)))
        Settings.startForTest(p)
        assertEquals(PolestarGuide.ON, Settings.polestarGuide)
        assertFalse(PolestarGuide.ask(Settings.polestarGuide))
        assertEquals("polestar", Settings.questTracking)
        assertTrue("the restoration is marked done", p.contains("polestarRestored1129"))
    }

    @Test fun theRetiredOffIsTurnedBackOn() {
        val p = Prefs(HashMap(mapOf("questTrackingSafePath" to true, "questTrackingPolestar1112" to true,
            "polestarGuide" to PolestarGuide.OFF, "questTracking" to "vanilla")))
        Settings.startForTest(p)
        assertEquals(PolestarGuide.ON, Settings.polestarGuide)
        assertEquals("polestar", Settings.questTracking)
    }

    @Test fun aLaterOffIsKeptOnTheNextStart() {
        val p = Prefs(HashMap(mapOf("questTrackingSafePath" to true)))
        Settings.startForTest(p)
        PolestarGuide.set(false)
        assertEquals(PolestarGuide.OFF, Settings.polestarGuide)
        Settings.startForTest(p)
        assertEquals(PolestarGuide.OFF, Settings.polestarGuide)
        assertFalse(PolestarGuide.ask(Settings.polestarGuide))
        assertEquals("vanilla", Settings.questTracking)
        assertFalse(ThirdPartyAddons.coreWanted(ThirdPartyAddons.POLESTAR))
    }

    @Test fun aNewInstallsOffIsKeptOnTheNextStart() {
        val p = Prefs()
        Settings.startForTest(p)
        PolestarGuide.set(false)
        Settings.startForTest(p)
        assertEquals(PolestarGuide.OFF, Settings.polestarGuide)
        assertEquals("vanilla", Settings.questTracking)
        assertFalse(ThirdPartyAddons.coreWanted(ThirdPartyAddons.POLESTAR))
    }

    @Test fun aNewInstallIsStillAskedOnTheNextStart() {
        val p = Prefs()
        Settings.startForTest(p)
        Settings.startForTest(p)
        assertNull(Settings.polestarGuide)
        assertTrue(PolestarGuide.ask(Settings.polestarGuide))
        assertEquals("vanilla", Settings.questTracking)
    }

    @Test fun theOneTimeMoveKeepsAKnownChoice() {
        assertEquals(PolestarGuide.ON, PolestarGuide.migrate(true, "safepath", null))
        assertEquals(PolestarGuide.ON, PolestarGuide.migrate(true, "questtrail", null))
        assertEquals(PolestarGuide.ON, PolestarGuide.migrate(true, null, null))
        assertNull("a Vanilla player is asked", PolestarGuide.migrate(true, "vanilla", null))
        assertNull("a new install is asked", PolestarGuide.migrate(false, null, null))
        assertEquals(PolestarGuide.OFF, PolestarGuide.migrate(true, "polestar", PolestarGuide.OFF))
        assertEquals(PolestarGuide.ON, PolestarGuide.migrate(true, "vanilla", PolestarGuide.ON))
    }

    @Test fun retiredValuesNeverReachTheMap() {
        Settings.startForTest(Prefs())
        Settings.polestarGuide = "safepath"
        assertNull(Settings.polestarGuide)
        assertEquals("vanilla", Settings.questTracking)
        assertEquals("vanilla", PolestarGuide.mode("polestar"))
    }

    @Test fun theLauncherAsksBeforePlay() {
        val ready = SetupFlow.Inputs(path = "/g", folderFound = true, art = SetupFlow.Art.READY,
            loginSaved = true, addonsInstalled = true, polestarAsk = true)
        val prompt = SetupFlow.screen(ready).prompt
        assertEquals("polestar", prompt!!.id)
        assertEquals(PolestarGuide.TITLE, prompt.title)
        assertTrue("the question never holds Play", SetupFlow.screen(ready).play!!.enabled)
    }

    private class Prefs(val m: HashMap<String, Any?> = HashMap()) : SharedPreferences {
        override fun getAll(): MutableMap<String, *> = m
        override fun getString(k: String?, d: String?) = m[k] as? String ?: d
        @Suppress("UNCHECKED_CAST")
        override fun getStringSet(k: String?, d: MutableSet<String>?) = m[k] as? MutableSet<String> ?: d
        override fun getInt(k: String?, d: Int) = m[k] as? Int ?: d
        override fun getLong(k: String?, d: Long) = m[k] as? Long ?: d
        override fun getFloat(k: String?, d: Float) = m[k] as? Float ?: d
        override fun getBoolean(k: String?, d: Boolean) = m[k] as? Boolean ?: d
        override fun contains(k: String?) = m.containsKey(k)
        override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            val put = HashMap<String, Any?>(); val gone = HashSet<String>()
            override fun putString(k: String, v: String?) = apply { put[k] = v }
            override fun putStringSet(k: String, v: MutableSet<String>?) = apply { put[k] = v }
            override fun putInt(k: String, v: Int) = apply { put[k] = v }
            override fun putLong(k: String, v: Long) = apply { put[k] = v }
            override fun putFloat(k: String, v: Float) = apply { put[k] = v }
            override fun putBoolean(k: String, v: Boolean) = apply { put[k] = v }
            override fun remove(k: String) = apply { gone.add(k) }
            override fun clear() = apply { gone.addAll(m.keys) }
            override fun commit(): Boolean { apply(); return true }
            override fun apply() { for (k in gone) m.remove(k); m.putAll(put) }
        }
    }
}
