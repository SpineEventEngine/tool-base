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

import io.kotest.matchers.shouldBe
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.createFile
import kotlin.io.path.exists
import kotlin.io.path.name
import kotlin.io.path.writeText
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`Copy` should")
internal class CopySpec {

    @TempDir
    lateinit var tempDir: Path

    private lateinit var sourceDir: Path
    private lateinit var targetDir: Path

    @BeforeEach
    fun setUp() {
        sourceDir = tempDir.resolve("source").createDirectories()
        targetDir = tempDir.resolve("target").createDirectories()
    }

    @Test
    fun `copy directory and its content`() {
        val file1 = sourceDir.resolve("file1.txt").createFile()
        file1.writeText("content1")
        val subDir = sourceDir.resolve("sub").createDirectories()
        val file2 = subDir.resolve("file2.txt").createFile()
        file2.writeText("content2")

        Copy.copyDir(sourceDir, targetDir)

        val copiedDir = targetDir.resolve(sourceDir.name)
        copiedDir.exists() shouldBe true
        copiedDir.resolve("file1.txt").exists() shouldBe true
        val copiedSubDir = copiedDir.resolve("sub")
        copiedSubDir.exists() shouldBe true
        copiedSubDir.resolve("file2.txt").exists() shouldBe true
    }

    @Test
    fun `copy content only`() {
        sourceDir.resolve("file1.txt").createFile()
        val subDir = sourceDir.resolve("sub").createDirectories()
        subDir.resolve("file2.txt").createFile()

        Copy.copyContent(sourceDir, targetDir)

        targetDir.resolve(sourceDir.name).exists() shouldBe false
        targetDir.resolve("file1.txt").exists() shouldBe true
        targetDir.resolve("sub/file2.txt").exists() shouldBe true
    }

    @Test
    fun `copy content matching a predicate`() {
        sourceDir.resolve("file1.txt").createFile()
        sourceDir.resolve("file2.kt").createFile()

        Copy.copyContent(sourceDir, targetDir) { it.name.endsWith(".kt") }

        targetDir.resolve("file1.txt").exists() shouldBe false
        targetDir.resolve("file2.kt").exists() shouldBe true
    }

    @Test
    fun `create missing nested directories in target`() {
        val nested = sourceDir.resolve("a/b/c").createDirectories()
        nested.resolve("file.txt").createFile()

        Copy.copyContent(sourceDir, targetDir)

        targetDir.resolve("a/b/c/file.txt").exists() shouldBe true
    }

    @Test
    fun `not create directory if it already exists`() {
        val subDir = sourceDir.resolve("sub").createDirectories()
        subDir.resolve("file.txt").createFile()
        val targetSubDir = targetDir.resolve("sub").createDirectories()

        Copy.copyContent(sourceDir, targetDir)

        targetSubDir.exists() shouldBe true
        targetDir.resolve("sub/file.txt").exists() shouldBe true
    }
}
