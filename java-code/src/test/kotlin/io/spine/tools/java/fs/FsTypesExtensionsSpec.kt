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

package io.spine.tools.java.fs

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldEndWith
import io.spine.code.java.PackageName
import java.nio.file.Path
import java.nio.file.Paths
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`FsTypeExtensions` should")
class FsTypeExtensionsSpec {

    @Test
    fun `convert Java package to a directory`() {
        val javaPackage = PackageName.of(String::class.java)

        javaPackage.toDirectory() shouldBe Paths.get("java/lang")
    }

    @Test
    fun `obtain a source code file from a path and file name`() {
        val dir = Paths.get("some/dir/")
        val typeName = "SomethingBlue"
        val file = FileName.forType(typeName)
        val resolved = dir.resolve(file)

        resolved.path().map(Path::toString) shouldContainExactly listOf(
            "some", "dir", "$typeName.java"
        )
    }

    @Test
    fun `obtain a source file under a source code directory`(@TempDir projectDir: Path) {
        val directory = DefaultJavaPaths.at(projectDir).generated().dir("main")
        val file = FileName.forType("MyType")

        directory.resolve(file).path().toString() shouldEndWith "MyType.java"
    }

    @Test
    fun `obtain a path under a source code directory`(@TempDir projectDir: Path) {
        val directory = DefaultJavaPaths.at(projectDir).generated().dir("main")

        directory.resolve(Paths.get("nested", "File.java")).toString() shouldEndWith
                "File.java"
    }
}
