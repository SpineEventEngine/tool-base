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
import java.io.File
import java.nio.file.Path
import java.util.function.Supplier
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Path and file extensions should")
internal class PathAndFileExtsSpec {

    @Test
    fun `resolve a directory name against a 'File'`() {
        File("root").resolve(DirectoryName.java) shouldBe File("root", "java")
    }

    @Test
    fun `resolve a directory name against a 'File' using the 'div' operator`() {
        File("root") / DirectoryName.java shouldBe File("root", "java")
    }

    @Test
    fun `resolve a directory name against a 'Path'`() {
        Path.of("root").resolve(DirectoryName.java) shouldBe Path.of("root", "java")
    }

    @Test
    fun `convert a 'String' 'Supplier' to absolute file`() {
        val sup: Supplier<String> = Supplier { "." }

        sup.toAbsoluteFile().isAbsolute shouldBe true
    }

    @Test
    fun `tell if a file is a Protobuf source code file`() {
        File("mycode.proto").isProtoSource() shouldBe true
        File("util.java").isProtoSource() shouldBe false
    }
}
