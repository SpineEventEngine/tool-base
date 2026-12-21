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

import com.google.errorprone.annotations.CanIgnoreReturnValue
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.exists

/**
 * Preconditions for I/O operations.
 */
public object IoPreconditions {

    /**
     * Ensures that the passed file exists.
     *
     * @return the passed file if it exists.
     * @throws IllegalStateException if the file is missing.
     */
    @CanIgnoreReturnValue
    public fun checkExists(file: File): File {
        check(file.exists()) { "The file `$file` does not exist." }
        return file
    }

    /**
     * Ensures that the file with the passed path exists.
     *
     * @return the passed path if it exists.
     * @throws IllegalArgumentException if the path does not exist.
     */
    @CanIgnoreReturnValue
    public fun checkExists(path: Path): Path {
        check(path.exists()) { "The path `$path` does not exist." }
        return path
    }

    /**
     * Ensures that the passed path is a directory.
     *
     * @return the passed path if it represents a directory
     * @throws IllegalArgumentException
     * if the path is not a directory
     */
    @CanIgnoreReturnValue
    @Throws(IllegalArgumentException::class)
    public fun checkIsDirectory(dir: Path): Path {
        checkNotNull(dir)
        require(Files.isDirectory(dir)) { "The path `$dir` is not a directory." }
        return dir
    }

    /**
     * Ensures that the passed `File` is not an existing directory.
     */
    @CanIgnoreReturnValue
    public fun checkNotDirectory(file: File): File {
        if (file.exists() && file.isDirectory()) {
            error("File expected, but a directory found: `${file.getAbsolutePath()}`.")
        }
        return file
    }
}
