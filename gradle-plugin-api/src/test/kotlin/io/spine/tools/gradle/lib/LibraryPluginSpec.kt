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
import io.kotest.matchers.shouldNotBe
import io.spine.tools.gradle.lib.given.AnotherStubPlugin
import io.spine.tools.gradle.lib.given.StubExtension
import io.spine.tools.gradle.lib.given.StubPlugin
import io.spine.tools.gradle.root.RootPlugin
import org.gradle.api.Project
import org.gradle.api.UnknownDomainObjectException
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows

@DisplayName("`LibraryPlugin` should")
internal class LibraryPluginSpec {

    private val rootPlugin = RootPlugin::class.java

    private lateinit var project: Project
    private lateinit var plugin: StubPlugin

    @BeforeEach
    fun createProject() {
        project = ProjectBuilder.builder().build()
        plugin = StubPlugin()
    }

    /**
     * This test ensures that plugins extending [LibraryPlugin] can work together
     * assuming the fact that [LibraryPlugin] automatically applies [RootPlugin] if
     * it is not yet allied to the project.
     */
    @Test
    fun `support applying descending plugin classes`() {
        assertDoesNotThrow {
            plugin.apply(project)
            AnotherStubPlugin().apply(project)
        }
    }

    @Test
    fun `apply 'SpinePlugin' if it is not applied yet`() {
        project.plugins.findPlugin(rootPlugin) shouldBe null

        plugin.apply(project)

        project.plugins.findPlugin(rootPlugin) shouldNotBe null
    }

    @Test
    fun `apply to a project if 'SpinePlugin' is already applied`() {
        project.pluginManager.apply(rootPlugin)
        assertDoesNotThrow {
            project.pluginManager.apply(StubPlugin::class.java)
        }
    }

    @Test
    fun `remember the project to which it is applied`() {
        assertThrows<UninitializedPropertyAccessException> {
            plugin.project()
        }
        plugin.apply(project)
        plugin.project() shouldBe project
    }

    @Test
    fun `obtain the root extension after the plugin is applied to the project`() {
        plugin.run {
            hasRootExtension(project) shouldBe false
            assertThrows<UnknownDomainObjectException> {
                rootExtension(project)
            }

            apply(project)

            hasRootExtension(project) shouldBe true
            rootExtension(project) shouldNotBe null
        }
    }

    @Test
    fun `add the extension specified the 'extensionSpec' parameter`() {
        // We have not applied the plugin yet.
        assertThrows<UnknownDomainObjectException> {
            project.spineExtension<StubExtension>()
        }

        plugin.apply(project)

        project.spineExtension<StubExtension>() shouldNotBe null
    }
}

