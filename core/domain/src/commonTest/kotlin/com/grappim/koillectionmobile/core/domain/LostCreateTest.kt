package com.grappim.koillectionmobile.core.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LostCreateTest {

    @Test
    fun `no answer and a 5xx may have created`() {
        assertTrue(KoillectionError.Network(RuntimeException("timeout")).mayHaveCreated())
        assertTrue(KoillectionError.Server(504, null).mayHaveCreated())
        assertTrue(IllegalStateException("unreadable answer").mayHaveCreated())
    }

    @Test
    fun `a 4xx answer or a proxy rejection created nothing`() {
        assertFalse(KoillectionError.Validation(null).mayHaveCreated())
        assertFalse(KoillectionError.Unauthorized(null).mayHaveCreated())
        assertFalse(KoillectionError.NotFound(null).mayHaveCreated())
        assertFalse(KoillectionError.Http(403, null).mayHaveCreated())
        assertFalse(KoillectionError.ProxyRejection(407).mayHaveCreated())
    }

    @Test
    fun `the newest id with the exact name wins`() {
        val objects = listOf(
            "019a0000-0000-7000-8000-000000000001" to "Dune",
            "019b0000-0000-7000-8000-000000000002" to "Dune",
            "019c0000-0000-7000-8000-000000000003" to "dune",
            "019d0000-0000-7000-8000-000000000004" to "Emma"
        )

        val id = objects.newestIdNamed("Dune", nameOf = { it.second }, idOf = { it.first })

        assertEquals("019b0000-0000-7000-8000-000000000002", id)
    }

    @Test
    fun `no object with the name gives null`() {
        assertNull(listOf("1" to "Emma").newestIdNamed("Dune", nameOf = { it.second }, idOf = { it.first }))
    }
}
