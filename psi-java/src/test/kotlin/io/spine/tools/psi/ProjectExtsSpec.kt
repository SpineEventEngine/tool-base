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

package io.spine.tools.psi

import io.kotest.matchers.nulls.shouldNotBeNull
import io.spine.tools.psi.java.PsiTest
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow

/**
 * Tests language-neutral [com.intellij.openapi.project.Project] extensions
 * declared in the `psi` module.
 */
@DisplayName("`Project` PSI extensions should")
internal class ProjectExtsSpec : PsiTest() {

    @Test
    fun `provide the code style manager`() {
        project.codeStyleManager.shouldNotBeNull()
    }

    @Test
    fun `provide code style settings`() {
        project.codeStyleSettings.shouldNotBeNull()
    }

    @Test
    fun `force main project code style settings`() {
        val settings = project.codeStyleSettings
        assertDoesNotThrow {
            project.force(settings)
        }
    }

    @Test
    fun `provide the document manager`() {
        project.documentManager.shouldNotBeNull()
    }
}
