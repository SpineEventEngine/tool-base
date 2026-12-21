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

import com.google.common.testing.EqualsTester
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`Indent` should")
internal class IndentSpec {

    @Test
    fun `obtain an instance at the given level`() {
        val indent = Indent.of(2).at(3)

        indent.size() shouldBe 2
        indent.level() shouldBe 3
        indent.text() shouldBe " ".repeat(6)
    }

    @Test
    fun `reject a negative level`() {
        shouldThrow<IllegalArgumentException> { Indent.of(2).at(-1) }
    }

    @Test
    fun `shift to the right by one level`() {
        Indent.of(2).at(1).shiftedRight().level() shouldBe 2
    }

    @Test
    fun `shift to the left by one level`() {
        Indent.of(2).at(2).shiftedLeft().level() shouldBe 1
    }

    @Test
    fun `fail to shift to the left below zero`() {
        shouldThrow<IllegalStateException> { Indent.of(2).at(0).shiftedLeft() }
    }

    @Test
    fun `return itself when shifted by zero`() {
        val indent = Indent.of(2).at(1)
        indent.shifted(0) shouldBe indent
    }

    @Test
    fun `shift by a positive delta`() {
        Indent.of(2).at(1).shifted(2).level() shouldBe 3
    }

    @Test
    fun `fail to shift below zero`() {
        shouldThrow<IllegalArgumentException> { Indent.of(2).at(1).shifted(-2) }
    }

    @Test
    fun `support equality`() {
        EqualsTester()
            .addEqualityGroup(Indent.of(2).at(1), Indent.of(2).at(1))
            .addEqualityGroup(Indent.of(2).at(2))
            .addEqualityGroup(Indent.of(4).at(1))
            .testEquals()
    }
}
