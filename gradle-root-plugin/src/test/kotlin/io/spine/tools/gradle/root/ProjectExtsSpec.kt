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
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldEndWith
import io.spine.io.toUnixPath
import org.gradle.api.Project
import org.gradle.api.UnknownDomainObjectException
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("`Project` extensions of the 'root' package should")
class ProjectExtsSpec {

    private lateinit var project: Project

    @BeforeEach
    fun createProject() {
        project = ProjectBuilder.builder().build()
    }

    @Test
    fun `provide a working directory under the 'build'`() {
        project.rootWorkingDir.asFile.toUnixPath() shouldEndWith "build/spine"
    }

    @Test
    fun `tell if a project has 'RootExtension'`() {
        project.hasRootExtension shouldBe false
        RootPlugin().apply(project)
        project.hasRootExtension shouldBe true
    }

    @Test
    fun `obtain 'RootExtension' after the 'RootPlugin' is applied`() {
        assertThrows<UnknownDomainObjectException> {
            project.rootExtension
        }
        RootPlugin().apply(project)
        project.rootExtension shouldNotBe null
    }
}
