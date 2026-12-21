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

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.jupiter.api.assertDoesNotThrow

@DisplayName("`PsiCommands` should")
internal class PsiCommandsSpec {

    @Nested inner class
    `provide 'execute' function` {

        @Test
        fun `which rethrows the caught exception by default`() {
            val msg = "Kaboom"
            val exception = assertThrows<IllegalStateException> {
                execute {
                    error(msg)
                }
            }
            exception.message shouldBe msg
        }

        @Test
        fun `which applies custom error handler`() {
            var caught: Throwable? = null
            val handler = { th: Throwable -> caught = th }
            val expected = "Catch me if you can"
            assertDoesNotThrow {
                execute(handler) {
                    error(expected)
                }
            }
            caught shouldNotBe null
            caught?.message shouldBe expected
        }
    }
}
