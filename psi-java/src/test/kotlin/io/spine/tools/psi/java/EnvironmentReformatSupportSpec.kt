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

package io.spine.tools.psi.java

import com.intellij.psi.codeStyle.arrangement.MemberOrderService
import com.intellij.psi.impl.source.codeStyle.IndentHelper
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.spine.tools.psi.codeStyleManager
import io.spine.tools.psi.java.Environment.application
import io.spine.tools.psi.service
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow

@DisplayName("`Environment` should configure PSI for")
internal class EnvironmentReformatSupportSpec : PsiTest() {

    private val project = Environment.project

    @Test
    fun `obtaining 'CodeStyleManager'`() {
        assertDoesNotThrow {
            project.codeStyleManager
        }
    }

    @Test
    fun `reformat of 'PsiJavaFile'`() {
        val psiFile = parse("FieldPath.java")

        execute {
            project.codeStyleManager.reformat(psiFile)
        }

        val text = psiFile.text

        // The static field, which was not indented, got indentation of 4 spaces.
        text shouldContain "    private static final long serialVersionUID = 0L;"
    }

    @Test
    fun `obtaining 'IndentHelper' instance`() {
        val indentHelper = assertDoesNotThrow {
            IndentHelper.getInstance()
        }
        indentHelper shouldNotBe null
    }

    @Test
    fun `obtaining 'MemberOrderService' instance`() {
        val orderService = application.service<MemberOrderService>()
        orderService shouldNotBe null
    }
}
