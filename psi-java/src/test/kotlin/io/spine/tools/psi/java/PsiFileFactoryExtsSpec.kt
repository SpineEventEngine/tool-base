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

import com.intellij.psi.PsiFileFactory
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.spine.tools.psi.java.Environment.project
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("`PsiFileFactory` extensions should")
internal class PsiFileFactoryExtsSpec {

    private val factory = PsiFileFactory.getInstance(project)

    @Nested inner class
    `create Java file` {

        private val simpleName = "MyClass"

        @Test
        fun `requiring a simple class name`() {

            fun assertIllegal(className: String) {
                assertThrows<IllegalArgumentException> {
                    factory.createJavaFile("", className)
                }
            }

            assertIllegal("")
            assertIllegal("org.example.$simpleName")
            assertIllegal("$simpleName.Nested")
            assertIllegal("$simpleName\$Nested")
        }

        @Test
        fun `without a package`() {
            val file = factory.createJavaFile("", simpleName)

            file.text shouldNotContain "package"
        }

        @Test
        fun `with a package`() {
            val expectedPackage = "org.example"
            val file = factory.createJavaFile(expectedPackage, simpleName)

            file.text shouldContain "package $expectedPackage;\n\n"
        }

        @Test
        fun `with modifiers`() {
            val publicCls = factory.createJavaFile("", simpleName, publicClass = true)
            publicCls.text shouldContain "public class $simpleName {"

            val finalCls = factory.createJavaFile("", simpleName, finalClass = true)
            finalCls.text shouldContain "final class $simpleName {"

            val publicFinalCls =
                factory.createJavaFile("", simpleName, publicClass = true, finalClass = true)
            publicFinalCls.text shouldContain "public final class $simpleName {"
        }
    }
}
