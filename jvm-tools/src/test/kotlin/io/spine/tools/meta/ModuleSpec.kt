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

package io.spine.tools.meta

import io.kotest.matchers.shouldBe
import io.spine.testing.TestValues.randomString
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("`Module` should")
class ModuleSpec {

    @Test
    fun `expose properties`() {
        val group = "io.spine"
        val name = "tool-base"

        val module = Module(group, name)

        module.group shouldBe group
        module.name shouldBe name
    }

    @Test
    fun `have identifier in the format 'group-name'`() {
        val group = randomString()
        val name = randomString()

        val module = Module(group, name)

        module.identifier shouldBe "$group:$name"
    }

    @Test
    fun `have string form equal to identifier`() {
        val group = randomString()
        val name = randomString()

        val module = Module(group, name)
        val identifier = "$group:$name"

        module.toString() shouldBe identifier
    }

    @Test
    fun `require non-empty group`() {
        val name = randomString()

        assertThrows<IllegalArgumentException> {
            Module("", name)
        }
    }

    @Test
    fun `require non-empty name`() {
        val group = randomString()

        assertThrows<IllegalArgumentException> {
            Module(group, "")
        }
    }

    @Test
    fun `have file-safe ID in the format 'group_name'`() {
        val group = randomString()
        val name = randomString()

        val module = Module(group, name)

        module.fileSafeId shouldBe "${group}_${name}"
    }
}
