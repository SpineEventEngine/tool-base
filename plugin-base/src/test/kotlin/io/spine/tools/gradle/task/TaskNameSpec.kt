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

package io.spine.tools.gradle.task

import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`TaskName` should")
internal class TaskNameSpec {

    @Test
    fun `obtain a name from an enum member`() {
        StubName.fiz.toString() shouldBe "fiz"
        StubName.buz.toString() shouldBe "buz"
    }

    @Test
    fun `obtain task path`() {
        StubName.fiz.path() shouldStartWith ":"
    }

    @Test
    fun `create dynamic task name`() {
        val expected = "dynamo"
        TaskName.of(expected).name() shouldBe expected
    }

    @Test
    fun `provide 'value' as an alias of 'name'`() {
        StubName.fiz.value() shouldBe "fiz"
    }
}
