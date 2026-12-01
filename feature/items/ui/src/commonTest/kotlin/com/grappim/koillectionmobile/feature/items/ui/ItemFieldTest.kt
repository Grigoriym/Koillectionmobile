package com.grappim.koillectionmobile.feature.items.ui

import com.grappim.koillectionmobile.feature.items.domain.Datum
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * How the item screen shows a typed value: a `checkbox` as yes or no (M14.15), a `choice-list` and
 * a `list` as their entries, a `date` in the user's date format (M14.27).
 */
class ItemFieldTest {

    private fun datum(type: String, value: String?) =
        Datum(id = "d1", type = type, label = "Label", value = value, position = 1, image = null)

    private fun Datum.toField() = toField(dateFormat = "Y-m-d")

    @Test
    fun `checkbox 1 is checked`() {
        assertEquals(ItemField.Checkbox("d1", "Label", isChecked = true), datum("checkbox", "1").toField())
    }

    @Test
    fun `checkbox 0 is not checked`() {
        assertEquals(ItemField.Checkbox("d1", "Label", isChecked = false), datum("checkbox", "0").toField())
    }

    @Test
    fun `filled choice list shows the picks joined by commas`() {
        assertEquals(
            ItemField.Text("d1", "Label", "Novel, Poem"),
            datum("choice-list", """["Novel","Poem"]""").toField()
        )
    }

    @Test
    fun `empty choice list shows nothing`() {
        assertEquals(ItemField.Text("d1", "Label", ""), datum("choice-list", "[]").toField())
    }

    @Test
    fun `filled list shows its entries joined by commas`() {
        // The seed's "Characters" value, as the server stores it.
        assertEquals(
            ItemField.Text("d1", "Label", "Night Watch, The Captain"),
            datum("list", """["Night Watch", "The Captain"]""").toField()
        )
    }

    @Test
    fun `empty list shows nothing`() {
        assertEquals(ItemField.Text("d1", "Label", ""), datum("list", "[]").toField())
    }

    @Test
    fun `date shows in each date format of the server`() {
        val expected = mapOf(
            "d/m/Y" to "05/03/1986",
            "m/d/Y" to "03/05/1986",
            "Y/m/d" to "1986/03/05",
            "d-m-Y" to "05-03-1986",
            "m-d-Y" to "03-05-1986",
            "Y-m-d" to "1986-03-05"
        )

        expected.forEach { (format, shown) ->
            assertEquals(ItemField.Text("d1", "Label", shown), datum("date", "1986-03-05").toField(format), format)
        }
    }

    @Test
    fun `date without a known format shows as the server sends it`() {
        assertEquals(ItemField.Text("d1", "Label", "1986-03-05"), datum("date", "1986-03-05").toField(null))
    }

    @Test
    fun `date that is not Y-m-d shows as the server sends it`() {
        assertEquals(ItemField.Text("d1", "Label", "March 1986"), datum("date", "March 1986").toField("d/m/Y"))
    }

    @Test
    fun `empty date shows nothing`() {
        assertEquals(ItemField.Text("d1", "Label", ""), datum("date", null).toField("d/m/Y"))
    }

    @Test
    fun `other text value shows as the server sends it`() {
        assertEquals(ItemField.Text("d1", "Label", "2024-01-31"), datum("text", "2024-01-31").toField())
    }
}
