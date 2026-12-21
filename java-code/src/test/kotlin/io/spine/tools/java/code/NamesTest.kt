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

package io.spine.tools.java.code

import io.kotest.matchers.shouldBe
import io.spine.testing.UtilityClassTest
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("`Names` utility class should")
internal class NamesTest : UtilityClassTest<Names>(Names::class.java) {

    @Nested
    @DisplayName("create `ClassName` by ")
    internal inner class ClassNameFactory {

        @Test
        fun `a class`() {
            val cls: Class<NamesTest> = NamesTest::class.java
            val className = Names.className(cls)

            className.getCanonical() shouldBe cls.getCanonicalName()
        }

        @Test
        fun `given canonical class name`() {
            val canonicalName = NamesTest::class.java.getCanonicalName()
            val className = Names.className(canonicalName)

            className.getCanonical() shouldBe canonicalName
        }
    }
}
