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

import io.kotest.matchers.collections.shouldContainInOrder
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`Ordered` should")
internal class OrderedSpec {

    private val project = ProjectBuilder.builder().build()

    @Test
    fun `be created using Kotlin class`() {
        val m = Ordered(project, String::class)
        val expected = listOf("apple", "orange", "banana")
        m.set(expected)
        m.get() shouldContainInOrder expected
    }

    @Test
    fun `be created using Java class`() {
        val m = Ordered(project, String::class.java)
        val expected = listOf("Espresso", "Breve", "Cappuccino", "Latte")
        m.set(expected)
        m.get() shouldContainInOrder expected
    }

    @Test
    fun `run transformation`() {
        val m = Ordered(project, Int::class)
        m.set(listOf(1, 2, 3))
        m.transform { it * it } shouldContainInOrder listOf(1, 4, 9)
    }
}
