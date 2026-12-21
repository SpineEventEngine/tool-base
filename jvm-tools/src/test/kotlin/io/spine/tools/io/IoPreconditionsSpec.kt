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

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.createFile
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`IoPreconditions` should")
internal class IoPreconditionsSpec {

    @TempDir
    lateinit var tempDir: Path

    @Nested
    @DisplayName("check if file or path exists")
    inner class Exists {

        @Test
        fun `returning the same file if it exists`() {
            val file = tempDir.resolve("exists.txt").createFile().toFile()
            IoPreconditions.checkExists(file) shouldBe file
        }

        @Test
        fun `throwing 'IllegalStateException' if the file is missing`() {
            val file = tempDir.resolve("missing.txt").toFile()
            shouldThrow<IllegalStateException> {
                IoPreconditions.checkExists(file)
            }
        }

        @Test
        fun `returning the same path if it exists`() {
            val path = tempDir.resolve("exists_path").createDirectories()
            IoPreconditions.checkExists(path) shouldBe path
        }

        @Test
        fun `throwing 'IllegalStateException' if the path is missing`() {
            val path = tempDir.resolve("missing_path")
            shouldThrow<IllegalStateException> {
                IoPreconditions.checkExists(path)
            }
        }
    }

    @Nested
    @DisplayName("check if the path is a directory")
    inner class IsDirectory {

        @Test
        fun `returning the path if it is a directory`() {
            val dir = tempDir.resolve("dir").createDirectories()
            IoPreconditions.checkIsDirectory(dir) shouldBe dir
        }

        @Test
        fun `throwing 'IllegalArgumentException' if the path is a file`() {
            val file = tempDir.resolve("not_a_dir").createFile()
            shouldThrow<IllegalArgumentException> {
                IoPreconditions.checkIsDirectory(file)
            }
        }
    }

    @Nested
    @DisplayName("check that the file is not a directory")
    inner class NotDirectory {

        @Test
        fun `returning the file if it is not a directory`() {
            val file = tempDir.resolve("file").createFile().toFile()
            IoPreconditions.checkNotDirectory(file) shouldBe file
        }

        @Test
        fun `throwing 'IllegalStateException' if the file is a directory`() {
            val dir = tempDir.resolve("actual_dir").createDirectories().toFile()
            shouldThrow<IllegalStateException> {
                IoPreconditions.checkNotDirectory(dir)
            }
        }

        @Test
        fun `returning the file if it does not exist`() {
            val file = tempDir.resolve("non_existent_file").toFile()
            IoPreconditions.checkNotDirectory(file) shouldBe file
        }
    }
}
