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

import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`ExternalModule` should")
internal class ExternalModuleSpec {

    @Test
    fun `expose its name`() {
        ExternalModule("foo", DirectoryPattern.listOf("foo/*")).name() shouldBe "foo"
    }

    @Test
    fun `tell whether it provides a file`() {
        val module = ExternalModule("m", DirectoryPattern.listOf("d"))

        module.provides(FileReference.of("./../../d/f.js")) shouldBe true
        module.provides(FileReference.of("./../../other/f.js")) shouldBe false
    }

    @Test
    fun `provide the Spine Users module`() {
        ExternalModule.spineUsers().name() shouldBe "spine-users"
    }

    @Test
    fun `provide the Spine Web module`() {
        ExternalModule.spineWeb().name() shouldBe "spine-web"
    }

    @Test
    fun `list the predefined modules`() {
        ExternalModule.predefinedModules() shouldHaveSize 2
    }

    @Test
    fun `not be equal to an object of a different type`() {
        @Suppress("EqualsBetweenInconvertibleTypes")
        ExternalModule.spineWeb().equals("spine-web") shouldBe false
    }
}
