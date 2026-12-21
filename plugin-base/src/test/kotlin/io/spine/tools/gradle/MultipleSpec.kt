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

package io.spine.tools.gradle

import io.kotest.matchers.collections.shouldContainExactly
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`Multiple` should")
internal class MultipleSpec {

    private val project = ProjectBuilder.builder().build()

    @Test
    fun `be created using Kotlin class`() {
        val m = Multiple(project, String::class)
        val expected = setOf("1", "2", "3")
        m.set(expected)
        m.get() shouldContainExactly expected
    }

    @Test
    fun `be created using Java class`() {
        val m = Multiple(project, String::class.java)
        val expected = setOf("um", "dois", "três")
        m.set(expected)
        m.get() shouldContainExactly expected
    }

    @Test
    fun `run transformation`() {
        val m = Multiple(project, Int::class)
        m.set(setOf(1, 2, 3))
        m.transform { it * 2 } shouldContainExactly setOf(2, 4, 6)
    }
}
