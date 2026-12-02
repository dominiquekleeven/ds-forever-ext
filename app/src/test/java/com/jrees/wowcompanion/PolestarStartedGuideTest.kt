package com.jrees.wowcompanion

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Check the shared menu's notification for a new guide. Adapted from upstream pg4. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PolestarStartedGuideTest {
    private fun guide(title: String? = null, stamp: Int? = null) = JSONObject().put("type", "pguide")
        .put("have", true).put("gid", "forever/alliance/20-30/redridge").put("gs", 700)
        .put("t", "Redridge").put("n", 25).put("s", 1).put("l", 1)
        .also { if (title != null) it.put("as", title) }.also { if (stamp != null) it.put("an", stamp) }

    @Test fun aStartedGuideIsSaidOncePerStart() {
        val app = RuntimeEnvironment.getApplication()
        Settings.init(app)
        Settings.polestarGuide = PolestarGuide.ON
        val q = QuestsView(app, { null }, { })
        val said = ArrayList<String>()
        q.psMenu.note = { said.add(it) }
        q.onPolestarDoc(guide())
        assertEquals(emptyList<String>(), said)
        q.onPolestarDoc(guide("Redridge", 1234))
        q.onPolestarDoc(guide("Redridge", 1234))
        q.onPolestarDoc(guide())
        assertEquals(listOf("Started guide: Redridge"), said)
        q.onPolestarDoc(guide("Duskwood", 5678))
        assertEquals(listOf("Started guide: Redridge", "Started guide: Duskwood"), said)
    }
}
