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

package io.spine.tools.code

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`SourceSetName` should")
internal class SourceSetNameSpec {

    @Test
    fun `reject a blank value`() {
        shouldThrow<IllegalArgumentException> { SourceSetName(" ") }
    }

    @Test
    fun `expose its value via 'toString()'`() {
        SourceSetName("test").toString() shouldBe "test"
    }

    @Test
    fun `provide the infix form`() {
        SourceSetName.main.toInfix() shouldBe ""
        SourceSetName("test").toInfix() shouldBe "Test"
    }

    @Test
    fun `provide the prefix form`() {
        SourceSetName.main.toPrefix() shouldBe ""
        SourceSetName("test").toPrefix() shouldBe "test"
    }
}
