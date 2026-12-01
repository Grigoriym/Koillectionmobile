package com.grappim.koillectionmobile.feature.items.ui

import com.grappim.koillectionmobile.feature.items.domain.Datum
import com.grappim.koillectionmobile.feature.items.domain.Image
import com.grappim.koillectionmobile.feature.items.domain.TEXT_TYPES
import com.grappim.koillectionmobile.feature.items.domain.TYPE_CHECKBOX
import com.grappim.koillectionmobile.feature.items.domain.TYPE_CHOICE_LIST

/** One field of the item, in the form the screen shows it. */
sealed interface ItemField {
    val id: String
    val label: String

    data class Text(override val id: String, override val label: String, val value: String) : ItemField

    /** A `checkbox`: the screen shows yes or no. */
    data class Checkbox(override val id: String, override val label: String, val isChecked: Boolean) : ItemField

    data class Picture(override val id: String, override val label: String, val image: Image) : ItemField

    /** A type the screen does not show, or an image field without an uploaded image. */
    data class NotShown(override val id: String, override val label: String, val type: String) : ItemField
}

/** The types that carry an uploaded image (`DatumTypeEnum::IMAGE_TYPES` without `video`). */
private val IMAGE_TYPES = setOf("image", "sign")

private const val TYPE_LIST = "list"
private const val TYPE_DATE = "date"

/** The `Y-m-d` value the server stores for a `date` field (plan §2). */
private val STORED_DATE = Regex("""(\d{4})-(\d{2})-(\d{2})""")

/**
 * [value] in [phpFormat]. The formats in `DateFormatEnum::FORMATS` use only `d`, `m` and `Y`, each
 * as a number with leading zeros; every other character is copied as it is.
 */
private fun formatDate(value: String, phpFormat: String?): String {
    val (year, month, day) = STORED_DATE.matchEntire(value)?.destructured ?: return value
    if (phpFormat == null) return value
    return phpFormat.map { char ->
        when (char) {
            'd' -> day
            'm' -> month
            'Y' -> year
            else -> char.toString()
        }
    }.joinToString("")
}

/**
 * A `checkbox` shows yes or no, and a `choice-list` or a `list` its entries joined by commas. A
 * `date` shows in [dateFormat], the user's PHP date format, as the web item page shows it. With no
 * [dateFormat], or a value that is not `Y-m-d`, the date shows as the server sends it. Another text
 * type's value shows as the server sends it.
 */
internal fun Datum.toField(dateFormat: String?): ItemField {
    val label = label.orEmpty()
    val image = image
    return when {
        type == TYPE_CHECKBOX -> ItemField.Checkbox(id = id, label = label, isChecked = isChecked(value.orEmpty()))

        type == TYPE_CHOICE_LIST || type == TYPE_LIST ->
            ItemField.Text(id = id, label = label, value = pickedChoices(value.orEmpty()).joinToString(", "))

        type == TYPE_DATE -> ItemField.Text(id = id, label = label, value = formatDate(value.orEmpty(), dateFormat))

        type in TEXT_TYPES -> ItemField.Text(id = id, label = label, value = value.orEmpty())

        type in IMAGE_TYPES && image != null -> ItemField.Picture(id = id, label = label, image = image)

        else -> ItemField.NotShown(id = id, label = label, type = type)
    }
}
