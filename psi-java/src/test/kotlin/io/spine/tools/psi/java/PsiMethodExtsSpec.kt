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

import com.intellij.psi.PsiClass
import com.intellij.psi.PsiJavaFile
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow

@DisplayName("'PsiMethod' extensions should")
class PsiMethodExtsSpec: PsiTest() {

    private lateinit var cls: PsiClass
    private lateinit var file: PsiJavaFile

    @BeforeEach
    fun parseFile() {
        file = parse("Methods.java")
        cls = file.topLevelClass
    }

    @Test
    fun `annotate a method`() {
        val mainMethod = cls.method("main")
        val annotationCode = "@SuppressWarnings(\"ALL\")"
        execute {
            mainMethod.annotate(annotationCode)
        }

        file.text shouldContain annotationCode
    }

    @Test
    fun `add a Javadoc comment`() {
        val method = cls.method("test")
        val javadoc = "/**\n * A test method.\n */"
        execute {
            method.addJavadoc(javadoc)
        }

        method.text shouldContain "A test method."
    }

    @Nested inner class
    `Mark a method with '@Override'` {

        @Test
        fun `if the method is not annotated`() {
            val method = cls.method("test")
            method.run {
                isAnnotated(Override::class.java) shouldBe false
                execute {
                    annotateOverride()
                }
                isAnnotated(Override::class.java) shouldBe true
            }
        }

        @Test
        fun `accepting if the method is already annotated`() {
            val method = cls.method("run")
            method.run {
                isAnnotated(Override::class.java) shouldBe true
                assertDoesNotThrow {
                    execute {
                        annotateOverride()
                    }
                }
                isAnnotated(Override::class.java) shouldBe true
            }
        }
    }
}
