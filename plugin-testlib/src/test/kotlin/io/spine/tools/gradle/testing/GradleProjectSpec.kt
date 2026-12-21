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

import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.spine.base.Identifier
import io.spine.tools.gradle.task.BaseTaskName
import io.spine.tools.gradle.task.JavaTaskName.Companion.compileJava
import java.io.File
import java.nio.file.Path
import org.gradle.testkit.runner.TaskOutcome
import org.gradle.testkit.runner.UnexpectedBuildFailure
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

@DisplayName("`GradleProject` should")
class GradleProjectSpec {

    companion object {
        private const val origin = "gradle_project_test"
    }

    private lateinit var projectDir: File
    private lateinit var setup: GradleProjectSetup

    @BeforeEach
    fun setUp(@TempDir tempDir: Path) {
        projectDir = tempDir.toFile()
        setup = GradleProject.setupAt(projectDir)
    }

    @Test
    fun `be created with only project directory specified`() {
        val project = setup.create()
        project.projectDir shouldBe projectDir
    }

    @Test
    fun `execute a successful build`() {
        setup.fromResources(origin) { path ->
            val name = path.toString()
            name.contains("Foo.java") || name.contains("Bar.java") ||
                    name.contains("build.gradle")
        }
        val project = setup.create()

        val result = project.executeTask(compileJava)
        result[compileJava] shouldBe TaskOutcome.SUCCESS
    }

    @Test
    fun `report a missing task in the build result`() {
        setup.fromResources(origin) { path ->
            val name = path.toString()
            name.contains("Foo.java") || name.contains("Bar.java") ||
                    name.contains("build.gradle")
        }
        val project = setup.create()
        val result = project.executeTask(compileJava)

        assertThrows<IllegalStateException> {
            result[BaseTaskName.assemble]
        }
    }

    @Test
    fun `run with custom environment variables`() {
        setup.fromResources(origin) { path ->
            val name = path.toString()
            name.contains("Foo.java") || name.contains("Bar.java") ||
                    name.contains("build.gradle")
        }
        setup.withEnvironment(mapOf("SPINE_TEST_VAR" to "value"))
        val project = setup.create()

        project.executeTask(compileJava)[compileJava] shouldBe TaskOutcome.SUCCESS
    }

    @Test
    fun `run using a shared TestKit directory`() {
        setup.fromResources(origin) { path ->
            val name = path.toString()
            name.contains("Foo.java") || name.contains("Bar.java") ||
                    name.contains("build.gradle")
        }
        setup.withSharedTestKitDirectory()
        val project = setup.create()

        project.executeTask(compileJava)[compileJava] shouldBe TaskOutcome.SUCCESS
    }

    @Test
    fun `execute faulty build`() {
        setup.fromResources(origin) { path ->
            val name = path.toString()
            name.contains("Faulty.java") || name.contains("build.gradle")
        }
        val project = setup.create()

        val buildResult = project.executeAndFail(compileJava)
        buildResult shouldNotBe null

        val compileTask = buildResult.task(compileJava.path())
        compileTask shouldNotBe null

        compileTask!!.outcome shouldBe TaskOutcome.FAILED
    }

    @Test
    fun `replace tokens in the build files, but exclude the 'buildSrc' folder`() {
        val replacement = Identifier.newUuid()
        setup.fromResources(origin)
            .replace("TEST_TOKEN", replacement)
            .create()

        val buildScript = projectDir.resolve("build.gradle.kts")

        buildScript.readText() shouldContain replacement

        val noReplacementFile = projectDir
            .resolve("buildSrc")
            .resolve("no-replacement.txt")

        noReplacementFile.readText() shouldNotContain  replacement

        val replacementFile = projectDir
            .resolve("src/main/java/acme/replacement.txt")

        replacementFile.readText() shouldContain replacement
    }

    @Test
    fun `provide diagnostic message when build fails undexpectedly`() {
        setup.fromResources("failing_build")
        val project = setup.create()
        val task = BaseTaskName.build
        val exception = assertThrows<IllegalStateException> {
            project.executeTask(task)
        }
        val output = (exception.cause as UnexpectedBuildFailure).buildResult.output
        exception.message.run {
            shouldContain("Project:")
            shouldContain(project.projectDir.toString())
            shouldContain("Task:")
            shouldContain(task.name)
            shouldContain("Build result output")
            shouldContain(output)
            shouldContain("Build result output end.")
        }
    }

    @Nested
    @DisplayName("provide diagnostic `directoryName` property")
    inner class DirectoryNameProperty {

        private lateinit var project: GradleProject

        @BeforeEach
        fun createProject() {
            project = setup.create()
        }

        @Test
        fun `obtained from the temp directory name`() {
            project.directoryName shouldBe projectDir.name
        }

        @Test
        fun `used in toString()`() {
            project.toString() shouldBe project.directoryName
        }

        @Test
        fun `obtained from the the resource directory`() {
            setup.fromResources(origin)
            val project = setup.create()
            project.directoryName shouldBe origin
        }
    }
}
