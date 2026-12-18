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

package io.spine.tools.gradle.lib

import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.spine.tools.gradle.lib.given.StubSettingsPlugin
import io.spine.tools.gradle.task.BaseTaskName
import io.spine.tools.gradle.testing.Gradle
import io.spine.tools.gradle.testing.Gradle.BUILD_SUCCESSFUL
import io.spine.tools.gradle.testing.GradleProject
import io.spine.tools.java.classpathElement
import io.spine.tools.gradle.testing.get
import io.spine.tools.gradle.testing.under
import java.io.File
import org.gradle.api.Plugin
import org.gradle.testkit.runner.TaskOutcome
import org.intellij.lang.annotations.Language
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * The ID of the plugin under the test.
 *
 * The value of this constant must match the name of the `.properties` file under
 * `resources/META-INF/gradle-plugins/` directory.
 */
private const val PLUGIN_ID = """io.spine.test.settings"""

@DisplayName("`LibrarySettingsPlugin` should")
internal class LibrarySettingsPluginSpec {

    @TempDir
    lateinit var projectDir: File

    @Test
    fun `add custom extension`() {
        @Language("Groovy") // It's Kotlin, actually, but highlighting works better for Groovy.
        val text = """
            plugins {
                id("$PLUGIN_ID")
            }

            spineSettings {
                // This is the extension added by the plugin under the test.
                nameHolder.name.set("test-name")
            }
            """.trimIndent()
        Gradle.settingsFile.under(projectDir).writeText(text)

        // Add the plugin class and its definition to the `GradleRunner` classpath.
        // By default, the runner picks only the `main` source set.
        @Suppress("UNCHECKED_CAST")
        val pluginClass = StubSettingsPlugin::class.java as Class<Plugin<*>>
        val testFixturesFile = pluginClass.classpathElement()

        val gradleProject = GradleProject.setupAt(projectDir)
            .withPluginClasspath(testFixturesFile)
            .create()

        // Execute the build.
        val taskName = BaseTaskName.help
        val result = gradleProject.executeTask(taskName)

        result[taskName] shouldBe TaskOutcome.SUCCESS
        result.output shouldContain BUILD_SUCCESSFUL
    }

    @Test
    fun `reuse an existing root extension and tolerate a null DSL spec`() {
        // Applying two settings plugins in a row drives both remaining
        // branches of `LibrarySettingsPlugin.apply`:
        //  * the second plugin sees the root extension already created by
        //    the first one (the `hasRootExtension == true` path);
        //  * the second plugin has no `DslSpec` (the `dslSpec == null` path).
        @Language("Groovy") // It's Kotlin, actually, but highlighting works better for Groovy.
        val text = """
            plugins {
                id("$PLUGIN_ID")
                id("$PLUGIN_ID-no-dsl")
            }

            spineSettings {
                nameHolder.name.set("test-name")
            }
            """.trimIndent()
        Gradle.settingsFile.under(projectDir).writeText(text)

        @Suppress("UNCHECKED_CAST")
        val pluginClass = StubSettingsPlugin::class.java as Class<Plugin<*>>
        val testFixturesFile = pluginClass.classpathElement()

        val gradleProject = GradleProject.setupAt(projectDir)
            .withPluginClasspath(testFixturesFile)
            .create()

        val taskName = BaseTaskName.help
        val result = gradleProject.executeTask(taskName)

        result[taskName] shouldBe TaskOutcome.SUCCESS
        result.output shouldContain BUILD_SUCCESSFUL
    }
}
