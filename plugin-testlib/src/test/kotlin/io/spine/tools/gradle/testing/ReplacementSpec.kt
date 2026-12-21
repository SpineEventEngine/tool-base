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

package io.spine.tools.gradle.testing

import io.kotest.matchers.shouldBe
import java.io.File
import java.nio.file.Path
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

@DisplayName("`Replacement` should")
class ReplacementSpec {

    private lateinit var folder: File

    @BeforeEach
    fun setUp(@TempDir tempDir: Path) {
        folder = tempDir.toFile()
    }

    @Test
    fun `not allow empty tokens`() {
        assertThrows<IllegalArgumentException> { Replacement("", "value") }
    }

    @Test
    fun `allow empty values-to-replace-with`() {
        Replacement("sometoken", "").value shouldBe ""
    }

    @Nested
    inner class `not accept` {

        @Test
        fun `folder as the 'replaceIn' argument`() {
            assertThrows<IllegalArgumentException> {
                Replacement("some-token", "").replaceIn(folder)
            }
        }

        @Test
        fun `non-existing file as the 'replaceIn' argument`() {
            assertThrows<IllegalArgumentException> {
                Replacement("some-token", "").replaceIn(folder.resolve("foobar"))
            }
        }
    }

    @Nested
    inner class `replace all token occurrences` {

        @Test
        fun `in a file`() {
            val file = folder.resolve("replace_all.test")
            file.writeText(TEXT)
            val value = "replaced"
            Replacement(TOKEN_NAME, value).replaceIn(file)
            file.assertReplaced(TOKEN_NAME, value)
        }

        private fun File.assertReplaced(token: String, value: String) {
            val text = this.readText()
            val expected = TEXT.replace(token, value)
            text shouldBe expected
        }
    }
}

private const val TOKEN_NAME = "@TEST_TOKEN@"
private const val TEXT = "This is a `$TOKEN_NAME` which should be replaced with " +
        "`$TOKEN_NAME`. \n\n\n And this `@TEST@ should remain the same."
