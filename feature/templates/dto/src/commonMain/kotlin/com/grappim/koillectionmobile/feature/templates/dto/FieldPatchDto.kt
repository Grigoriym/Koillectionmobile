package com.grappim.koillectionmobile.feature.templates.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * The body of `PATCH /api/fields/{id}` (`field:write` group, Koillection 1.8.5). A merge patch: a
 * null property is left out of the body, so the server keeps that value.
 *
 * - [choiceList] is an IRI (`/api/choice_lists/<id>`) as a JSON string, or `JsonNull` to clear the
 *   field's choice list. `JsonNull` is not the default value, so the body has an explicit `null`.
 *   The server keeps the choice list when only the type changes (M14.20).
 */
@Serializable
data class FieldPatchDto(
    val name: String? = null,
    val position: Int? = null,
    val type: String? = null,
    val choiceList: JsonElement? = null
)
