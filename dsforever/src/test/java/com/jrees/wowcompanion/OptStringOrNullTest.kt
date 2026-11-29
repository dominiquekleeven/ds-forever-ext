package com.jrees.wowcompanion

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * the map's text reader: a missing key or a JSON null is "not given" (null), an empty string stays "".
 * The Map view tells a map with no trail from one with an empty trail, and a faction no map has from one named "".
 */
class OptStringOrNullTest {
    @Test fun aMissingKeyIsNull() = assertNull(JSONObject("{}").optStringOrNull("tr"))

    @Test fun aJsonNullIsNull() = assertNull(JSONObject("""{"tr":null}""").optStringOrNull("tr"))

    @Test fun anEmptyStringStaysEmpty() = assertEquals("", JSONObject("""{"tr":""}""").optStringOrNull("tr"))

    @Test fun aTextIsItself() = assertEquals("47:12", JSONObject("""{"tr":"47:12"}""").optStringOrNull("tr"))

    /** the documents' numbers arrive as text, as optString reads them (a mapID, a fileDataID) */
    @Test fun aNumberIsItsText() = assertEquals("571", JSONObject("""{"zone":571}""").optStringOrNull("zone"))

    @Test fun aTrueIsItsText() = assertEquals("true", JSONObject("""{"fac":true}""").optStringOrNull("fac"))
}
