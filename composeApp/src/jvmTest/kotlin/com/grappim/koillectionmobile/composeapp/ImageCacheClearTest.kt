package com.grappim.koillectionmobile.composeapp

import coil3.Canvas
import coil3.Image
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okio.Path.Companion.toOkioPath
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** The cache part moved here from `DrawerViewModelTest` (M14.28). */
class ImageCacheClearTest {

    private val cacheDir = Files.createTempDirectory("session-image-cache").toFile()
    private val imageLoader = ImageLoader.Builder(PlatformContext.INSTANCE)
        .memoryCache { MemoryCache.Builder().maxSizeBytes(MAX_SIZE).build() }
        .diskCache { DiskCache.Builder().directory(cacheDir.toOkioPath()).maxSizeBytes(MAX_SIZE).build() }
        .build()
    private val memoryCache = requireNotNull(imageLoader.memoryCache)
    private val diskCache = requireNotNull(imageLoader.diskCache)

    @AfterTest
    fun tearDown() {
        imageLoader.shutdown()
        cacheDir.deleteRecursively()
    }

    @Test
    fun `a session end with no Log out press empties both caches`() = runBlocking {
        // The server rejected the silent re-login: `BearerAuth` cleared the session, nothing else ran.
        val isLoggedIn = MutableStateFlow(true)
        val watcher = launch { clearImageCachesWhenLoggedOut(isLoggedIn, imageLoader) }
        fillCaches()

        isLoggedIn.value = false

        withTimeout(TIMEOUT_MS) { while (diskCache.size > 0) delay(POLL_MS) }
        assertEquals(0, memoryCache.keys.size)
        assertNull(diskCache.openSnapshot(KEY))
        watcher.cancel()
    }

    @Test
    fun `a logged-in session keeps both caches`() = runBlocking {
        val isLoggedIn = MutableStateFlow(true)
        fillCaches()
        val watcher = launch { clearImageCachesWhenLoggedOut(isLoggedIn, imageLoader) }

        delay(SETTLE_MS)

        assertEquals(1, memoryCache.keys.size)
        assertNotNull(diskCache.openSnapshot(KEY)).close()
        watcher.cancel()
    }

    private fun fillCaches() {
        memoryCache[MemoryCache.Key(KEY)] = MemoryCache.Value(TestImage)
        requireNotNull(diskCache.openEditor(KEY)).apply {
            diskCache.fileSystem.write(data) { writeUtf8("bytes") }
            commit()
        }
        assertEquals(1, memoryCache.keys.size)
        assertEquals(true, diskCache.size > 0)
    }

    private object TestImage : Image {
        override val size: Long = 1
        override val width: Int = 1
        override val height: Int = 1
        override val shareable: Boolean = true
        override fun draw(canvas: Canvas) = Unit
    }

    private companion object {
        const val KEY = "image"
        const val MAX_SIZE = 1_000_000L
        const val TIMEOUT_MS = 5_000L
        const val POLL_MS = 10L
        const val SETTLE_MS = 200L
    }
}
