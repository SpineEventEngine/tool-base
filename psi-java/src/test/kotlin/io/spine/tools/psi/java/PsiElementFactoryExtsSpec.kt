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

import com.intellij.psi.javadoc.PsiDocComment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.spine.testing.TestValues.randomString
import io.spine.tools.psi.java.Environment.elementFactory
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("`PsiElementFactory` extensions should")
internal class PsiElementFactoryExtsSpec {

    @Nested inner class
    `create one-line Javadoc` {

        @Test
        fun `with the given content`() {
            val line = randomString()
            val javadoc = elementFactory.createJavadoc(line)
            javadoc.text shouldBe "/** $line */"
        }

        @Test
        fun `prohibiting empty Javadoc`() {
            assertThrows<IllegalArgumentException> {
                elementFactory.createJavadoc("")
            }
        }

        /**
         * We do not allow multi-line Javadoc comments passed to the utility under the tests
         * to encourage using [com.intellij.psi.PsiElementFactory.createDocCommentFromText]
         * method directly when more advanced Javadoc is needed.
         *
         * We do this to avoid formatting and other possible issues which could occur, had
         * we allowed multi-line comments without surrounding slashes and star symbols.
         */
        @Test
        fun `prohibiting multi-line Javadoc`() {
            assertThrows<IllegalArgumentException> {
                elementFactory.createJavadoc("line1.\nline2.")
            }
        }
    }

    @Nested inner class
    `create private constructor` {

        private val className = "StubClass"
        private val cls = elementFactory.createClass(className)

        @Test
        fun `for the given class`() {
            val ctor = elementFactory.createPrivateConstructor(cls)

            ctor.name shouldBe className
            ctor.isPrivate shouldBe true
        }

        @Test
        fun `with Javadoc one-line comment`() {
            val line = randomString()

            val ctor = elementFactory.createPrivateConstructor(cls, line)
            val javadoc = ctor.children.first()
            (javadoc is PsiDocComment) shouldBe true
            javadoc.text shouldBe "/** $line */"
        }

        @Test
        fun `prohibiting empty Javadoc`() {
            assertThrows<IllegalArgumentException> {
                elementFactory.createPrivateConstructor(cls, "")
            }
        }

        @Test
        fun `prohibiting multi-line Javadoc`() {
            assertThrows<IllegalArgumentException> {
                elementFactory.createPrivateConstructor(cls, "line1.\nline2.")
            }
        }
    }

    @Nested inner class
    `create a class reference` {

        @Test
        fun `without generic parameters`() {
            val ref = elementFactory.createClassReference("java.util.List")
            ref.text shouldBe "java.util.List"
        }

        @Test
        fun `with generic parameters passed as 'vararg'`() {
            val ref = elementFactory.createClassReference(
                "java.util.Map", "String", "Integer"
            )
            ref.text shouldContain "Map"
            ref.text shouldContain "String"
            ref.text shouldContain "Integer"
        }

        @Test
        fun `with generic parameters passed as an iterable`() {
            val ref = elementFactory.createClassReference(
                "java.util.List", listOf("String")
            )
            ref.text shouldContain "List"
            ref.text shouldContain "String"
        }
    }

    @Nested inner class
    `create an interface reference` {

        @Test
        fun `without generic parameters`() {
            val ref = elementFactory.createInterfaceReference("java.lang.Runnable")
            ref.text shouldBe "java.lang.Runnable"
        }

        @Test
        fun `with generic parameters passed as 'vararg'`() {
            val ref = elementFactory.createInterfaceReference(
                "java.util.function.Function", "String", "Integer"
            )
            ref.text shouldContain "Function"
            ref.text shouldContain "String"
            ref.text shouldContain "Integer"
        }
    }
}
