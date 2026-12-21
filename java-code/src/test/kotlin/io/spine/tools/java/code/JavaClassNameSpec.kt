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
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`JavaClassName` should")
internal class JavaClassNameSpec {

    @Test
    @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN") // We do need `java.lang.Object` in this test.
    fun `generated Kotlin proto DSL`() {
        val expected = Object::class.java.canonicalName
        val className = javaClassName {
            canonical = expected
        }

        className.canonical shouldBe expected
    }
}
