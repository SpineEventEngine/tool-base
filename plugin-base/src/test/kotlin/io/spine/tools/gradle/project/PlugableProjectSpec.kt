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

package io.spine.tools.gradle.project

import com.google.common.testing.NullPointerTester
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.spine.io.Resource
import io.spine.logging.Level
import io.spine.logging.toJavaLogging
import io.spine.testing.TempDir
import io.spine.testing.logging.LoggingTest
import io.spine.tools.gradle.GradlePlugin
import io.spine.tools.gradle.PluginScript
import java.util.concurrent.atomic.AtomicBoolean
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPlugin
import org.gradle.plugins.ide.idea.IdeaPlugin
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("`PlugableProject` should")
internal class PlugableProjectSpec {

    private lateinit var plugableProject: PlugableProject
    private lateinit var project: Project

    @BeforeEach
    fun setUp() {
        val tempDir = TempDir.forClass(javaClass)
        project = ProjectBuilder.builder()
            .withName(PlugableProjectSpec::class.java.simpleName)
            .withProjectDir(tempDir)
            .build()
        plugableProject = PlugableProject(project)
    }

    @Test
    fun `not accept 'null' arguments`() {
        val tester = NullPointerTester()
            .setDefault(
                GradlePlugin::class.java,
                GradlePlugin.implementedIn(JavaPlugin::class.java)
            )
        tester.testAllPublicInstanceMethods(plugableProject)
        tester.testConstructors(PlugableProject::class.java, NullPointerTester.Visibility.PACKAGE)
    }

    @Test
    fun `apply a requested plugin`() {
        val plugin: GradlePlugin<*> = GradlePlugin.implementedIn(JavaPlugin::class.java)

        plugableProject.isNotApplied(plugin) shouldBe true
        plugableProject.isApplied(plugin) shouldBe false

        plugableProject.apply(plugin)

        plugableProject.isNotApplied(plugin) shouldBe false
        plugableProject.isApplied(plugin) shouldBe true
    }

    @Nested internal inner class
    LogOnDuplicate :
        LoggingTest(PlugableProject::class.java, Level.DEBUG.toJavaLogging()) {

        private lateinit var plugin: GradlePlugin<*>

        @BeforeEach
        fun setUp() {
            plugin = GradlePlugin.implementedIn(JavaPlugin::class.java)
            applyPlugin()
            interceptLogging()
        }

        private fun applyPlugin() {
            plugableProject.isApplied(plugin) shouldBe false
            plugableProject.apply(plugin)
            plugableProject.isApplied(plugin) shouldBe true
        }

        @AfterEach
        fun restoreLogger() {
            restoreLogging()
        }

        @Test
        fun `log if a plugin is applied twice`() {
            plugableProject.apply(plugin)
            plugableProject.isApplied(plugin) shouldBe true

            val assertLogRecord = assertLog().record()
            assertLogRecord.isDebug()
            assertLogRecord.hasMessageThat()
                .contains(plugin.className().value())
        }
    }

    @Test
    fun `apply Gradle scripts from classpath`() {
        val resource = Resource.file("test-script.gradle", javaClass.classLoader)
        plugableProject.apply(PluginScript.declaredIn(resource))
        val success = project.extensions
            .extraProperties["success"]

        success shouldBe true
    }

    @Test
    fun `execute a given action if a plugin is present`() {
        val plugin = GradlePlugin.implementedIn(IdeaPlugin::class.java)
        plugableProject.apply(plugin)
        val run = AtomicBoolean(false)
        plugableProject.with(plugin) { idea: IdeaPlugin? ->
            idea shouldNotBe null
            run.set(true)
        }
        run.get() shouldBe true
    }

    @Test
    @DisplayName("execute a given action after a plugin is applied")
    fun runWhenPresent() {
        val plugin = GradlePlugin.implementedIn(IdeaPlugin::class.java)
        val run = AtomicBoolean(false)
        plugableProject.with(plugin) { idea: IdeaPlugin? ->
            idea shouldNotBe null
            run.set(true)
        }
        run.get() shouldBe false
        plugableProject.apply(plugin)
        run.get() shouldBe true
    }
}
