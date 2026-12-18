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

package io.spine.tools.fs

import io.kotest.matchers.shouldBe
import io.spine.code.fs.AbstractSourceFile
import java.nio.file.Path
import java.nio.file.Paths
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`SourceCodeDirectory` should")
class SourceCodeDirectorySpec {

    private class StubSourceCodeDir(path: Path) : SourceCodeDirectory(path)
    private class StubSourceFile(path: Path) : AbstractSourceFile(path)

    @Test
    fun `resolve child directory`() {
        val root = StubSourceCodeDir(Paths.get("root"))
        val child = StubSourceCodeDir(Paths.get("child"))
        root.resolve(child) shouldBe Paths.get("root", "child")
    }

    @Test
    fun `resolve source file`() {
        val root = StubSourceCodeDir(Paths.get("root"))
        val file = StubSourceFile(Paths.get("File.java"))
        root.resolve(file) shouldBe Paths.get("root", "File.java")
    }
}
