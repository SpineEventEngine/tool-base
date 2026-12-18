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

package io.spine.tools.fs

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldEndWith
import io.spine.tools.java.fs.DefaultJavaPaths
import java.nio.file.Path
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("Default project paths should")
internal class ProjectPathsSpec {

    private lateinit var paths: DefaultJavaPaths

    @BeforeEach
    fun setUp(@TempDir projectDir: Path) {
        paths = DefaultJavaPaths.at(projectDir)
    }

    @Test
    fun `point to the 'build' root`() {
        paths.buildRoot().path().fileName.toString() shouldBe "build"
    }

    @Test
    fun `point to the 'descriptors' directory of a source set`() {
        val descriptors = paths.buildRoot().descriptors()

        descriptors.path().fileName.toString() shouldBe "descriptors"
        descriptors.forSourceSet("main").fileName.toString() shouldBe "main"
    }

    @Test
    fun `reject a blank source set name for descriptors`() {
        val descriptors = paths.buildRoot().descriptors()
        shouldThrow<IllegalArgumentException> {
            descriptors.forSourceSet(" ")
        }
    }

    @Test
    fun `point to the temporary artifacts directory`() {
        paths.tempArtifacts().toString() shouldEndWith ".spine"
    }

    @Test
    fun `point to the 'src' directory`() {
        paths.src().path().fileName.toString() shouldBe "src"
    }

    @Test
    fun `return itself as the project directory`() {
        paths.projectDir() shouldBe paths
    }
}
