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

package io.spine.tools.kotlin

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`kotlin.reflect` type extensions should")
internal class KotlinReflectExtsSpec {

    @Test
    @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN") // We do need `java.lang.String` in this test.
    fun `obtain class reference for Kotlin codegen`() {
        String::class.reference shouldBe "String"
        java.lang.String::class.reference shouldBe "String"
        List::class.reference shouldBe "List"
        Override::class.reference shouldBe "Override"
        FileTreeWalk::class.reference shouldBe "FileTreeWalk"
    }

    @Test
    fun `use the qualified name for a class outside the default packages`() {
        KotlinReflectExtsSpec::class.reference shouldBe
                "io.spine.tools.kotlin.KotlinReflectExtsSpec"
    }

    @Test
    fun `fall back to 'toString()' for a class without a qualified name`() {
        val anonymous = object {}
        // An anonymous object's class has no qualified name, so the reference
        // falls back to the class' `toString()` representation.
        anonymous::class.reference shouldBe "${anonymous::class}"
    }
}
