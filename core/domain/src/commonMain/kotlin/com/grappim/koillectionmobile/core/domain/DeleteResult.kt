package com.grappim.koillectionmobile.core.domain

/**
 * A delete that gets 404 ([KoillectionError.NotFound]) counts as done: the object is already gone.
 * A retry after a lost answer ends this way, and so does a delete of an object that the web UI
 * deleted meanwhile (M14.17). Any other failure stays a failure.
 */
fun Result<Unit>.goneCountsAsDeleted(): Result<Unit> =
    if (exceptionOrNull() is KoillectionError.NotFound) Result.success(Unit) else this
