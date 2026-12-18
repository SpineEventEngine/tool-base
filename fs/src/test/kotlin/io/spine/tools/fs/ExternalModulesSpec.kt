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

import com.google.common.testing.EqualsTester
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`ExternalModules` should")
internal class ExternalModulesSpec {

    private val moduleA = ExternalModule("a", DirectoryPattern.listOf("a/*"))
    private val moduleB = ExternalModule("b", DirectoryPattern.listOf("b/*"))

    @Test
    fun `be created from an 'Iterable'`() {
        val modules = ExternalModules(listOf(moduleA, moduleB))
        modules.asList() shouldContainExactly listOf(moduleA, moduleB)
    }

    @Test
    fun `be created from a vararg`() {
        val modules = ExternalModules(moduleA, moduleB)
        modules.asList() shouldContainExactly listOf(moduleA, moduleB)
    }

    @Test
    fun `be created from a raw map representation`() {
        val raw = mapOf(
            "a" to listOf("a/foo", "a/bar"),
            "b" to listOf("b/baz")
        )
        val modules = ExternalModules(raw)

        modules.asList() shouldHaveSize 2
        modules.asList().map { it.name() } shouldContainExactly listOf("a", "b")
    }

    @Test
    fun `combine with more modules`() {
        val combined = ExternalModules(moduleA).with(listOf(moduleB))
        combined.asList() shouldContainExactly listOf(moduleA, moduleB)
    }

    @Test
    fun `provide a string representation listing the modules`() {
        ExternalModules(moduleA).toString() shouldContain "modules"
    }

    @Test
    fun `support equality`() {
        EqualsTester()
            .addEqualityGroup(ExternalModules(moduleA), ExternalModules(moduleA))
            .addEqualityGroup(ExternalModules(moduleB))
            .addEqualityGroup(ExternalModules(moduleA, moduleB))
            .testEquals()
    }

    @Test
    fun `have a hash code consistent with the modules`() {
        ExternalModules(moduleA).hashCode() shouldBe ExternalModules(moduleA).hashCode()
    }
}
