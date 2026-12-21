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

import com.google.common.truth.Truth.assertThat
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import java.io.File
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.io.path.Path
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/**
 * This test suite verifies that the Kotlin API for [Language] works as expected.
 *
 * For Java-related part of the API, see [LanguageJavaApiSpec].
 */
@DisplayName("`Language` should")
class LanguageKotlinApiSpec {

    @Test
    fun `return its name in the string form`() {
        Kotlin.toString() shouldBe "Kotlin"
    }

    @Test
    fun `expose file pattern`() {
        Kotlin.fileExtensions shouldContainExactly listOf("kt")

        Brainfuck.fileExtensions shouldContainExactly listOf("b", "bf")
    }

    @Test
    fun `format a test line as comments`() {
        Java.comment("Hey!") shouldBe "/* Hey! */"
    }

    @Test
    fun `filter files by their extension`() {
        // Passing the directory, rather than a file.
        Protobuf.matches(File("Windows")) shouldBe false

        // Passing file with an extension.
        TypeScript.matches(File("safari.swift")) shouldBe false

        JavaScript.matches(File("mozilla.js")) shouldBe true
    }

    @Test
    fun `throw 'UnsupportedOperationException' for the synthetic 'any' language`() {
        assertThrows<UnsupportedOperationException> { AnyLanguage.comment("kaboom") }
    }

    @Nested
    inner class `support more than one file extension` {

        private val cpp =
            object : SlashAsteriskCommentLang("C++", listOf(".HPP", ".cc", ".CPP", "h")) {}

        @Test
        fun `sorting and lower-casing them on initialization`() {
            assertThat(cpp.fileExtensions).containsExactly("cc", "cpp", "h", "hpp")
        }

        @Test
        fun `matching all kinds of files`() {
            assertMatches("1.cc")
            assertMatches("2.h")
            assertMatches("3.hpp")
            assertMatches("4.cpp")
        }

        private fun assertMatches(file: String) {
            val path = Paths.get(file)
            cpp.matches(path) shouldBe true
        }
    }

    @Test
    fun `'TypeScript' should recognise all the files`() {
        with(TypeScript) {
            matches(File("foo.ts")) shouldBe true
            matches(File("jQuery.d.ts")) shouldBe true
            matches(File("jQuery.js")) shouldBe true
            matches(File("bar.map")) shouldBe true
            matches(File("Main.java")) shouldBe false
        }
    }

    @Nested inner class
    `obtain a 'Language' by file extension` {

        @Test
        fun `for known languages`() {
            Language.of(File("File.java")) shouldBe Java
            Language.of(File("File.kt")) shouldBe Kotlin
            Language.of(File("file.js")) shouldBe JavaScript
            Language.of(File("file.ts")) shouldBe TypeScript
            Language.of(File("vader.dart")) shouldBe Dart
            Language.of(File("file.proto")) shouldBe Protobuf
        }

        @Test
        fun `returning 'AnyLanguage' for unsupported languages`() {
            Language.of(Path("main.cpp")) shouldBe AnyLanguage
            Language.of(Path("file.h")) shouldBe AnyLanguage
            Language.of(Path("file.")) shouldBe AnyLanguage
            Language.of(Path("file")) shouldBe AnyLanguage
        }

        @Test
        fun `disallowing passing a directory`(@TempDir dir: Path) {
            assertThrows<IllegalArgumentException> {
                Language.of(dir)
            }
            assertThrows<IllegalArgumentException> {
                Language.of(dir.toFile())
            }
        }
    }
}

/**
 * [Brainfuck](https://en.wikipedia.org/wiki/Brainfuck) is an esoteric programming language
 * created in 1993 by Urban Müller.
 */
private object Brainfuck: Language("Brainfuck", listOf(".b", ".bf")) {
    override fun comment(line: String): String = "[ $line ]"
}
