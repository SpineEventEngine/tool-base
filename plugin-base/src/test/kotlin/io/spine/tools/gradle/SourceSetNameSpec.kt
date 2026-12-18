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

package io.spine.tools.gradle

import io.kotest.matchers.shouldBe
import io.spine.string.titleCase
import io.spine.tools.code.SourceSetName
import io.spine.tools.code.SourceSetName.Companion.main
import org.gradle.api.tasks.SourceSet.MAIN_SOURCE_SET_NAME
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("`SourceSetName` should")
class SourceSetNameSpec {

    @Test
    fun `reject empty values`() {
        assertThrows<IllegalArgumentException> { SourceSetName("") }
    }

    @Test
    fun `reject blank values`() {
        assertThrows<IllegalArgumentException> { SourceSetName(" ") }
    }

    @Test
    fun `expose the value`() {
        main.value shouldBe MAIN_SOURCE_SET_NAME
    }

    @Nested
    inner class `provide infix form` {

        @Test
        fun `of 'main' as empty string`() {
            main.toInfix() shouldBe ""
        }

        @Test
        fun `as value in 'TitleCase'`() {
            val customName = "customName"
            SourceSetName(customName).toInfix() shouldBe customName.titleCase()
        }
    }

    @Nested
    inner class `provide prefix form` {

        @Test
        fun `of 'main' as empty string`() {
            main.toPrefix() shouldBe ""
        }

        @Test
        fun `as value`() {
            val mySourceSetName = "mySourceSetName"
            SourceSetName(mySourceSetName).toPrefix() shouldBe mySourceSetName
        }
    }
}
