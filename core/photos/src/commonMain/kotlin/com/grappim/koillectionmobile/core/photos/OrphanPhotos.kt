package com.grappim.koillectionmobile.core.photos

import okio.FileSystem
import okio.Path

/**
 * Deletes the form photo files in [dir] (on [fileSystem]) that no form can name any more.
 *
 * A form keeps its photo URIs only in saved state, and deletes its files when it leaves the back
 * stack. A form that never comes back (the task swiped away) leaves its files behind. A fresh start
 * ([restored] false) has no saved state, so no form names any file in [dir]: all of them go. A
 * restored start keeps every file, because a restored form can still name them.
 *
 * Blocking. Call it before the first form can add a photo, or the delete can take that new photo.
 */
fun deleteOrphanPhotos(fileSystem: FileSystem, dir: Path, restored: Boolean) {
    if (restored) return
    fileSystem.listOrNull(dir)?.forEach { fileSystem.delete(it) }
}
