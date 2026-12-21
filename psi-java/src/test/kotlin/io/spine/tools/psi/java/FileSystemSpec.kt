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

import io.kotest.matchers.shouldNotBe
import io.spine.tools.psi.readResource
import java.io.File
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

@DisplayName("`FileSystem` should")
internal class FileSystemSpec : PsiTest() {

    companion object {

        lateinit var file: File
        private const val fileName = "FileOnDisk.java"

        @BeforeAll
        @JvmStatic
        fun createFile(@TempDir tempDir: File) {
            file = tempDir.resolve(fileName)
            val code = readResource(fileName)
            file.writeText(code)
        }
    }

    @Test
    fun `load existing file`() {
        val psiFile = FileSystem.load(file)
        psiFile shouldNotBe null
    }

    @Test
    fun `require file to have proper extension`() {
        assertThrows<IllegalArgumentException> {
            FileSystem.load(File("file.txt"))
        }
    }

    @Test
    fun `reject non-existing file`() {
        val nonExistingFile = File("non-existing-file.java")
        assertThrows<IllegalArgumentException> {
            FileSystem.load(nonExistingFile)
        }
    }
}
