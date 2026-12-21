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

package io.spine.tools.gradle

import io.kotest.matchers.shouldBe
import io.spine.code.proto.FileSet
import io.spine.tools.code.Indent
import java.util.function.Supplier
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`CodeGenerationAction` should")
internal class CodeGenerationActionSpec {

    private lateinit var project: Project
    private lateinit var action: StubAction

    @BeforeEach
    fun setUp() {
        project = ProjectBuilder.builder().build()
        action = StubAction(project)
    }

    @Test
    fun `expose the project`() {
        action.exposedProject() shouldBe project
    }

    @Test
    fun `expose the supplier of proto files`() {
        action.exposedProtoFiles() shouldBe StubAction.protoFilesSupplier
    }

    @Test
    fun `lazily compute the indentation via the abstract method`() {
        action.exposedIndent() shouldBe Indent.of4()
    }

    @Test
    fun `compute absolute directories for proto sources and the target`() {
        action.let {
            it.exposedProtoSrcDir().isAbsolute shouldBe true
            it.exposedTargetDir().isAbsolute shouldBe true
        }
    }
}

/**
 * A minimal concrete subclass exposing the `protected` API of
 * [CodeGenerationAction] for testing.
 */
private class StubAction(project: Project) : CodeGenerationAction(
    project,
    protoFilesSupplier,
    Supplier { "build/generated" },
    Supplier { "src/main/proto" }
) {
    override fun getIndent(project: Project): Indent = Indent.of4()

    override fun execute(t: Task) = Unit

    fun exposedProject() = project()
    fun exposedProtoFiles() = protoFiles()
    fun exposedIndent() = indent()
    fun exposedProtoSrcDir() = protoSrcDir()
    fun exposedTargetDir() = targetDir()

    companion object {
        val protoFilesSupplier: Supplier<FileSet> = Supplier { FileSet.of(emptyList()) }
    }
}
