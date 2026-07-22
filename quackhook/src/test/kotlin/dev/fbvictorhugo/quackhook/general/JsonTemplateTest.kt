package dev.fbvictorhugo.quackhook.general

import dev.fbvictorhugo.quackhook.general.JsonTemplate
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.JsonNull
import org.junit.Test
import org.junit.Assert.*

class JsonTemplateTest {
    @Test
    fun testPutPrimitivesAndNullAndObject() {
        val t = JsonTemplate().apply {
            put("s", "hello")
            put("n", 42)
            put("b", true)
            put("raw", JsonPrimitive("raw"))
            putNull("x")
            putObject("obj") {
                put("inner", "v")
                put("num", 7)
            }
        }.build().toJson()

        assertEquals(JsonPrimitive("hello"), t["s"])
        assertEquals(JsonPrimitive(42), t["n"])
        assertEquals(JsonPrimitive(true), t["b"])
        assertEquals(JsonPrimitive("raw"), t["raw"])
        assertEquals(JsonNull, t["x"])
        val obj = t["obj"]
        assertTrue(obj is JsonObject)
        assertEquals(JsonPrimitive("v"), (obj as JsonObject)["inner"])
        assertEquals(JsonPrimitive(7), obj["num"])
    }

    @Test
    fun testEmptyBuildProducesEmptyObject() {
        val t = JsonTemplate().build().toJson()
        assertTrue(t.isEmpty())
    }
}
