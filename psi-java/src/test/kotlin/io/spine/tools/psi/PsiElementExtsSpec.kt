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

package io.spine.tools.psi

import io.kotest.matchers.nulls.shouldNotBeNull
import io.spine.tools.psi.java.FileSystem
import io.spine.tools.psi.java.topLevelClass
import java.nio.file.Path
import kotlin.io.path.writeText
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Tests language-neutral [com.intellij.psi.PsiElement] extensions
 * declared in the `psi` module.
 */
@DisplayName("`PsiElement` PSI extensions should")
internal class PsiElementExtsSpec {

    /**
     * Loads a disk-backed PSI class so that its containing file has both a virtual file
     * and a document, and the call resolves to the `PsiElement` extension rather than
     * to a member of `PsiFile`.
     */
    private fun loadClass(tempDir: Path) =
        FileSystem.load(tempDir.resolve("Stub.java").apply {
            writeText("class Stub {}")
        }).topLevelClass

    @Test
    fun `obtain the virtual file of an element`(@TempDir tempDir: Path) {
        loadClass(tempDir).virtualFile.shouldNotBeNull()
    }

    @Test
    fun `obtain the document of an element`(@TempDir tempDir: Path) {
        loadClass(tempDir).document.shouldNotBeNull()
    }
}
