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

package io.spine.tools.gradle.root

import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.spine.tools.gradle.task.BaseTaskName
import io.spine.tools.gradle.testing.Gradle
import io.spine.tools.gradle.testing.under
import io.spine.tools.gradle.testing.Gradle.BUILD_SUCCESSFUL
import io.spine.tools.gradle.testing.get
import io.spine.tools.gradle.testing.runGradleBuild
import java.io.File
import java.nio.file.Files
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`SettingsPlugin` should")
internal class SettingsPluginSpec {

    private lateinit var projectDir: File

    @BeforeEach
    fun createProjectDir() {
        projectDir = Files.createTempDirectory("settings-plugin-spec").toFile()
    }

    @AfterEach
    fun deleteProjectDir() {
        // Best-effort cleanup instead of JUnit's `@TempDir`. On Windows, the Gradle
        // TestKit worker keeps a `.gradle/.../kotlin-dsl-plugin-entries.lock` file
        // locked after the build, which makes `@TempDir`'s strict deletion throw a
        // `DeletionException` and fail the otherwise-passing test (confirmed on the
        // "Build on Windows" check for both the field and parameter `@TempDir` forms).
        // Kotlin's `deleteRecursively()` silently skips files it cannot delete.
        projectDir.deleteRecursively()
    }

    /**
     * Creates a settings file applying the [SettingsPlugin] and using
     * the [RootSettingsExtension] via its DSL.
     */
    @Test
    fun `be applied via its ID`() {
        val settingsFile = Gradle.settingsFile.under(projectDir)
        settingsFile.writeText(
            """
            plugins {
                id("io.spine.settings")
            }

            spineSettings {
                versions {
                    base.set("2.0.0")
                }
            }
            """.trimIndent()
        )

        // Optionally, add an empty build.gradle file.
        Gradle.buildFile.under(projectDir).writeText("")

        // Execute the build.
        val taskName = BaseTaskName.help
        val result = runGradleBuild(projectDir, taskName)

        result[taskName] shouldBe TaskOutcome.SUCCESS
        result.output shouldContain BUILD_SUCCESSFUL
    }

    /**
     * Exercises the [Settings.hasRootExtension][hasRootExtension] and
     * [Settings.rootExtension][rootExtension] accessors from a settings script,
     * once the [SettingsPlugin] has created the extension.
     *
     * The settings plugin runs in a Gradle TestKit worker JVM, whose coverage
     * is credited back to this module (see `enableTestKitCoverage`).
     */
    @Test
    fun `expose the root settings extension via 'Settings' accessors`() {
        val settingsFile = Gradle.settingsFile.under(projectDir)
        settingsFile.writeText(
            """
            import io.spine.tools.gradle.root.hasRootExtension
            import io.spine.tools.gradle.root.rootExtension

            plugins {
                id("io.spine.settings")
            }

            check(settings.hasRootExtension) { "The root settings extension must be present." }
            logger.lifecycle("Root settings extension: " + settings.rootExtension)
            """.trimIndent()
        )
        Gradle.buildFile.under(projectDir).writeText("")

        val taskName = BaseTaskName.help
        val result = runGradleBuild(projectDir, taskName)

        result[taskName] shouldBe TaskOutcome.SUCCESS
        result.output shouldContain BUILD_SUCCESSFUL
    }
}
