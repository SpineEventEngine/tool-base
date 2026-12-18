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

package io.spine.tools.java.code

import io.kotest.matchers.shouldBe
import io.spine.string.ti
import java.io.File
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Kotlin extension for `Classpath` should")
internal class ClasspathExtsSpec {

    @Test
    fun `print classpath string`() {
        val items = listOf(
            "/some/path/fiz.jar",
            "/another/path/buz.jar"
        )
        val cp = items.joinToString(File.pathSeparator)

        val classpath = parseClasspath(cp)

        classpath.printItems() shouldBe
        """
            ${items[0]}${File.pathSeparator}
            ${items[1]}
        """.ti()
    }

    @Test
    fun `filter JAR files`() {
        val items = listOf(
            "/some/path/fiz.jar",
            "/another/path/buz.jar",
            "/yet/another/path/baz.class"
        )
        val cp = items.joinToString(File.pathSeparator)

        val classpath = parseClasspath(cp)

        classpath.jars() shouldBe listOf(items[0], items[1])
    }

    @Test
    fun `provide shortcut for obtaining all items`() {
        val items = listOf(
            "/some/path/foo.jar",
            "/another/path/biz.jar",
            "/yet/another/path/bar.class"
        )
        val cp = items.joinToString(File.pathSeparator)

        val classpath = parseClasspath(cp)

        classpath.items() shouldBe items
    }
}
