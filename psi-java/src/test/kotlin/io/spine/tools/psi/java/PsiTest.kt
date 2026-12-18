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

import com.intellij.openapi.project.Project
import com.intellij.psi.PsiJavaFile
import io.spine.tools.psi.readResource
import java.io.File
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll

/**
 * Abstract base for test suites which need PSI [Environment].
 */
@Suppress(
    "UtilityClassWithPublicConstructor" // Adds `@BeforeAll` and `@AfterAll` for derived classes.
)
abstract class PsiTest {

    companion object {

        lateinit var project: Project

        val parser: Parser by lazy {
            Parser(project)
        }

        @JvmStatic
        @BeforeAll
        fun setupIdea() {
            Environment.setUp()
            project = Environment.project
        }

        @JvmStatic
        @AfterAll
        fun dispose() {
            Environment.close()
        }

        fun parse(fileName: String): PsiJavaFile {
            val code = readResource(fileName)
            val file = File(fileName)
            val psiFile = parser.parse(code, file)
            return psiFile
        }
    }
}
