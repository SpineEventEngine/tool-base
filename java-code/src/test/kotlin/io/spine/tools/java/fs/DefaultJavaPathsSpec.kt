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

package io.spine.tools.java.fs

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.spine.tools.fs.DirectoryName
import io.spine.tools.fs.DirectoryName.build
import io.spine.tools.fs.div
import java.nio.file.Path
import kotlin.io.path.div
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`DefaultJavaPaths` should")
internal class DefaultJavaPathsSpec {

    @Test
    fun `obtain 'build' dir`() {
        val paths = DefaultJavaPaths.at(projectPath)
        paths.buildRoot().path() shouldBe

                projectPath / build
    }

    @Test
    fun `obtain 'generated' dir`() {
        val paths = DefaultJavaPaths.at(projectPath)
        paths.generated().path() shouldBe

                projectPath / GENERATED_DIR
    }

    @Test
    fun `be created from a 'File'`() {
        DefaultJavaPaths.at(projectPath.toFile()).path() shouldBe projectPath
    }

    @Test
    fun `obtain the 'src' directory`() {
        DefaultJavaPaths.at(projectPath).src().path().fileName.toString() shouldBe "src"
    }

    @Test
    fun `obtain the generated Java directory for a source set`() {
        val dir = DefaultJavaPaths.at(projectPath).generated().dir("main")
        dir.path().fileName.toString() shouldBe "java"
    }

    @Test
    fun `reject a blank source set name`() {
        val generated = DefaultJavaPaths.at(projectPath).generated()

        // A blank name would otherwise resolve to the `generated` root itself.
        listOf("", " ", "\t").forEach {
            shouldThrow<IllegalArgumentException> { generated.dir(it) }
        }
    }

    companion object {
        private val projectPath = Path.of("/test-path")
        private val GENERATED_DIR = DirectoryName.generated.value()
    }
}
