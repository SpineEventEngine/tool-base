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

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.spine.tools.gradle.lib.given.StubLibrary
import io.spine.tools.gradle.lib.given.StubLibraryExtension
import io.spine.tools.gradle.lib.given.StubLibraryPlugin
import org.gradle.api.Project
import org.gradle.api.internal.project.ProjectInternal
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`DependencyOptions` should")
internal class DependencyOptionsSpec {

    private lateinit var project: Project
    private lateinit var options: StubLibraryExtension

    @BeforeEach
    fun applyPlugin() {
        project = ProjectBuilder.builder().build()
        project.pluginManager.apply("java")
        project.pluginManager.apply(StubLibraryPlugin::class.java)
        options = project.spineExtension()
    }

    @Test
    fun `turn on adding dependencies by default`() {
        options.addDependencies.get() shouldBe true
    }

    @Test
    fun `have the same default when nested in other options`() {
        options.nested.addDependencies.get() shouldBe true
    }

    @Test
    fun `be independent of the options in which they are nested`() {
        options.addDependencies.set(false)
        options.nested.addDependencies.get() shouldBe true
    }

    @Test
    fun `let the plugin add dependencies only after the project is evaluated`() {
        project.implementation().shouldBeEmpty()
        project.evaluate()
        project.implementation() shouldContainExactly listOf(StubLibrary.runtime.coordinates)
    }

    @Test
    fun `turn off adding dependencies, if set after the plugin is applied`() {
        options.addDependencies.set(false)
        project.evaluate()
        project.implementation().shouldBeEmpty()
    }
}

private fun Project.evaluate() = (this as ProjectInternal).evaluate()

private fun Project.implementation(): List<String> =
    configurations.getByName("implementation")
        .dependencies
        .map { "${it.group}:${it.name}:${it.version}" }
