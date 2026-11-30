package com.grappim.koillectionmobile.core.domain

/**
 * True when a failed create may still have made the object on the server (M14.18). The server has
 * no idempotency key, so a retry of such a create can make a second object.
 *
 * A 4xx answer, or a proxy that stopped the request, says that nothing was made. No answer (a
 * timeout), a 5xx, and an answer the app could not read leave it unknown.
 */
fun Throwable.mayHaveCreated(): Boolean = when (this) {
    is KoillectionError.Unauthorized,
    is KoillectionError.NotFound,
    is KoillectionError.Validation,
    is KoillectionError.ProxyRejection,
    is KoillectionError.Http -> false

    else -> true
}

/**
 * The id of the newest object with exactly [name], or null when there is none. Koillection makes
 * every id a UUIDv7, which starts with the creation time, so the greatest id is the newest
 * (Koillection 1.8.5, `Uuid::v7()` in each entity's constructor).
 */
fun <T> List<T>.newestIdNamed(name: String, nameOf: (T) -> String, idOf: (T) -> String): String? =
    filter { nameOf(it) == name }.maxOfOrNull(idOf)
