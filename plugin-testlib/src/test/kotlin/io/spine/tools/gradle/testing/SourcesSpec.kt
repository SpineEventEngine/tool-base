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

package io.spine.tools.gradle.testing

import com.google.common.truth.Truth.assertThat
import java.io.File
import java.nio.file.Files.exists
import java.nio.file.Path
import java.nio.file.Paths
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`Sources` should")
class SourcesSpec {

    companion object {
        private const val buildSrc = "buildSrc"

        /** The name of the directory under `resources`. */
        private const val resourceDir = "sources_test"

        /** As defined under [resourceDir]. */
        val files = listOf(
            "src/main/java/Bar.java",
            "src/main/java/Foo.java",
            "src/main/proto/prod/code/empty.proto",
            "build.gradle.kts"
        )
    }

    private lateinit var projectDir: File
    private lateinit var setup: GradleProjectSetup

    @BeforeEach
    fun setUp(@TempDir tempDir: Path) {
        projectDir = tempDir.toFile()
        setup = GradleProject.setupAt(projectDir)
    }

    private fun resolve(path: String): Path = projectDir.toPath().resolve(path)

    @Nested
    inner class `copy 'buildScr'` {

        @Test
        fun `when instructed`() {
            setup.copyBuildSrc()
            setup.create()
            assertExists(buildSrc)
        }

        @Test
        fun `only when told`() {
            setup.create()
            assertNotExists(buildSrc)
        }
    }

    @Test
    fun `create a Gradle file with test environment variables`() {
        setup.create()
        assertExists(setup.testEnvPath())
    }

    @Nested
    inner class `copy files from resources` {

        @Test
        fun `when resource directory is specified`() {
            setup.fromResources(resourceDir)
            setup.create()
            for (fileName in files) {
                assertExists(fileName)
            }
        }

        @Test
        fun `only when resource directory is specified`() {
            setup.create()
            for (fileName in files) {
                assertNotExists(fileName)
            }
        }

        @Test
        fun `selecting files by given predicate`() {
            val predicate: (p: Path) -> Boolean = { path -> path.toString().contains(".java") }
            setup.fromResources(resourceDir, predicate)
            setup.create()
            files.filter { f -> predicate.invoke(Paths.get(f)) }
                .forEach(::assertExists)
            files.filter { f -> !(predicate.invoke(Paths.get(f))) }
                .forEach(::assertNotExists)
        }
    }

    private fun assertExists(file: Path) {
        assertTrue(exists(file), "`${file}` does not exist.")
    }

    private fun assertNotExists(file: Path) {
        assertFalse(exists(file), "`${file}` expected to NOT exist.")
    }

    /** Asserts that the path relative to the `projectDir` exists. */
    private fun assertExists(path: String) {
        val resolved = resolve(path)
        assertExists(resolved)
    }

    private fun assertNotExists(path: String) {
        val resolved = resolve(path)
        assertNotExists(resolved)
    }

    @Test
    fun `add files specified by name and content`() {
        val fileName = "foo.bar"
        val content = listOf( "fiz", "baz" )
        setup.addFile(fileName, content)
        setup.create()

        assertExists(fileName)
        val lines = resolve(fileName).toFile().readLines()
        assertThat(lines).containsExactlyElementsIn(content)
    }
}
