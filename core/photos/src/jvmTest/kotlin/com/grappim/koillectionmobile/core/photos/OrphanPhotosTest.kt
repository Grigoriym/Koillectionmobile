package com.grappim.koillectionmobile.core.photos

import okio.FileSystem
import okio.Path
import okio.Path.Companion.toOkioPath
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class OrphanPhotosTest {

    private val fileSystem = FileSystem.SYSTEM
    private val dir: Path = Files.createTempDirectory("photos").toOkioPath()

    @AfterTest
    fun tearDown() {
        fileSystem.deleteRecursively(dir)
    }

    @Test
    fun `a fresh start deletes every photo file`() {
        val orphan = photo("photo1.jpg")

        deleteOrphanPhotos(fileSystem, dir, restored = false)

        assertFalse(fileSystem.exists(orphan))
        assertEquals(emptyList(), fileSystem.list(dir))
    }

    @Test
    fun `a restored start keeps the files a restored form names`() {
        val named = photo("photo1.jpg")

        deleteOrphanPhotos(fileSystem, dir, restored = true)

        assertEquals(listOf(named), fileSystem.list(dir))
    }

    @Test
    fun `a missing folder is not an error`() {
        fileSystem.deleteRecursively(dir)

        deleteOrphanPhotos(fileSystem, dir, restored = false)
    }

    private fun photo(name: String): Path = (dir / name).also { fileSystem.write(it) { writeUtf8("jpeg") } }
}
