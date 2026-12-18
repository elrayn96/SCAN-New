package com.intellectus.scwn

import java.io.File
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

/** Finish writing in the destination directory before publishing the new version. */
internal fun File.replaceMetadata(write: (File) -> Unit) {
    val pending = File.createTempFile("scan-", ".tmp", absoluteFile.parentFile)
    try {
        write(pending)
        val source = pending.toPath()
        val target = toPath()
        try {
            Files.move(source, target, ATOMIC_MOVE, REPLACE_EXISTING)
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(source, target, REPLACE_EXISTING)
        } catch (_: FileAlreadyExistsException) {
            // Some providers ignore REPLACE_EXISTING for atomic moves.
            Files.move(source, target, REPLACE_EXISTING)
        }
    } finally {
        pending.delete()
    }
}
