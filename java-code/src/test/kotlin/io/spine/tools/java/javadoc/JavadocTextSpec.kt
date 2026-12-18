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

package io.spine.tools.java.javadoc

import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldEndWith
import io.kotest.matchers.string.shouldStartWith
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`JavadocText` should")
internal class JavadocTextSpec {

    private val separator = System.lineSeparator()

    @Test
    fun `keep an already escaped text`() {
        JavadocText.fromEscaped("Some text.").value() shouldBe "Some text."
    }

    @Test
    fun `escape an unescaped text`() {
        JavadocText.fromUnescaped("Some text.").value() shouldBe "Some text."
    }

    @Test
    fun `wrap the text in 'pre' tags`() {
        val text = JavadocText.fromEscaped("code").inPreTags().value()

        text shouldStartWith "<pre>$separator"
        text shouldEndWith "</pre>$separator"
    }

    @Test
    fun `append a new line`() {
        JavadocText.fromEscaped("line").withNewLine().value() shouldBe "line$separator"
    }

    @Test
    fun `prepend a 'p' tag`() {
        JavadocText.fromEscaped("paragraph").withPTag().value() shouldBe "<p>paragraph"
    }

    @Test
    fun `expose the line separator`() {
        JavadocText.lineSeparator() shouldBe separator
    }
}
