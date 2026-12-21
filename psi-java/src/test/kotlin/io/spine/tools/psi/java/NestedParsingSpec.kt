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

import com.intellij.psi.PsiJavaFile
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("Parsing of nested classes should")
class NestedParsingSpec: PsiTest() {

    companion object {

        const val topLevelClass = "ClassWithNested"

        lateinit var file: PsiJavaFile

        @BeforeAll
        @JvmStatic
        fun parseFile() {
            file = parse("$topLevelClass.java")
        }
    }

    @Test
    fun `locate top level class`() {
        file.locate(topLevelClass) shouldNotBe null
    }

    @Nested inner class
    `locate nested` {

        private fun assertFound(vararg simpleName: String) {
            val inner = file.locate(simpleName.asIterable())
            inner shouldNotBe null
            inner?.lineNumber shouldNotBe -1
        }

        @Test
        fun `non-static class`() =
            assertFound(topLevelClass, "InterimInner")

        @Test
        fun `static class`() =
            assertFound(topLevelClass, "InnerTwo")

        @Test
        fun `enum under a nested class`() =
            assertFound(topLevelClass, "InnerTwo", "MyEnum")
    }


    @Nested inner class
    `detect missing` {

        private fun assertNotFound(vararg simpleName: String) {
            file.locate(simpleName.asIterable()) shouldBe null
        }

        @Test
        fun `top level class`() =
            assertNotFound("MissingTop", "InnerTwo")

        @Test
        fun `nested class`() =
            assertNotFound(topLevelClass, "MyEnum")
    }
}
