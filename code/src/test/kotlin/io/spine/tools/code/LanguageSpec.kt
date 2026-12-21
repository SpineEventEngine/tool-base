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

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import java.io.File
import java.nio.file.Path
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`Language` should")
internal class LanguageSpec {

    @Test
    fun `detect a language by a 'File' extension`() {
        Language.of(File("model.proto")) shouldBe Protobuf
    }

    @Test
    fun `reject a directory`(@TempDir dir: Path) {
        shouldThrow<IllegalArgumentException> {
            Language.of(dir)
        }
    }

    @Test
    fun `expose typed instances for Java interoperability`() {
        Protobuf.lang() shouldBe Protobuf
        Java.lang() shouldBe Java
        Kotlin.lang() shouldBe Kotlin
        JavaScript.lang() shouldBe JavaScript
        TypeScript.lang() shouldBe TypeScript
        Dart.lang() shouldBe Dart
    }
}
