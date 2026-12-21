/*
 * Copyright 2026 CodeMatters, Lda.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 * except in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under
 * the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language governing permissions
 * and limitations under the License.
 */

package io.spine.tools.io

import io.spine.tools.io.IoPreconditions.checkIsDirectory
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.isDirectory

/**
 * Utilities for copy operations.
 */
public object Copy {

    /**
     * Copies the directory and its contents matching the given predicate into another directory.
     *
     * Both paths must point to existing directories.
     *
     * The `dir` itself is copied as well. For example, if the `dir` path is
     * `/my/path/to/folder/foo` and the `target` path is `/my/other/folder`, as
     * a result of this operation, a `/my/other/folder/foo` directory will be created and all
     * the contents of the original `dir`, including nested directories, will be copied there.
     *
     * @param dir The directory to copy.
     * @param target The new parent directory.
     * @param matching The predicate accepting the copied content.
     */
    @JvmOverloads
    public fun copyDir(
        dir: Path,
        target: Path,
        matching: (Path) -> Boolean = { path -> true }
    ) {
        checkIsDirectory(dir)
        checkIsDirectory(target)
        doCopy(dir, target, matching, true)
    }

    /**
     * Copies the content of a directory into another directory.
     *
     * Both paths must point to existing directories.
     *
     * Files under the directory and all nested directories and files under
     * them are copied into the target directory.
     *
     * The directory itself is not copied.
     *
     * @param dir The directory content of which will be copied.
     * @param target The new parent directory.
     */
    public fun copyContent(dir: Path, target: Path) {
        checkIsDirectory(dir)
        checkIsDirectory(target)
        doCopy(dir, target, { path: Path -> true }, false)
    }

    /**
     * Copies the content of a directory matching the given predicate into another directory.
     *
     *
     * Both paths must point to existing directories.
     *
     * Files under the directory and all nested directories and files under them are copied
     * into the target directory. The directory itself is not copied.
     *
     * @param dir The directory content of which will be copied.
     * @param target The new parent directory.
     * @param matching The predicate accepting the copied content.
     */
    public fun copyContent(dir: Path, target: Path, matching: (Path) -> Boolean) {
        checkIsDirectory(dir)
        checkIsDirectory(target)
        doCopy(dir, target, matching, false)
    }
}

private fun doCopy(
    dir: Path,
    target: Path,
    matching: (Path) -> Boolean,
    withEnclosingDir: Boolean
) {
    val oldParent = if (withEnclosingDir) {
        dir.parent
    } else {
        dir
    }
    val paths = dir.contentMatching(matching)
    for (path in paths) {
        val relative = oldParent.relativize(path)
        val newPath = target.resolve(relative)
        if (path.isDirectory()) {
            if (!newPath.exists()) {
                newPath.createDirectories()
            }
        } else if (Files.isRegularFile(path)) {
            val containingDir = newPath.parent
            if (!containingDir.exists()) {
                containingDir.createDirectories()
            }
            Files.copy(path, newPath)
        }
    }
}
