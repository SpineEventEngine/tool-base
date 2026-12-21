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

package io.spine.tools.java

import given.annotation.Schedule
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`java.lang` type extensions should")
internal class JavaLangExtsSpec {

    @Test
    fun `tell if a class belongs to 'java-DOT-lang' package`() {
        String::class.java.isJavaLang shouldBe true
        List::class.java.isJavaLang shouldBe false
    }

    @Test
    fun `tell if annotation class is repeatable`() {
        Schedule::class.java.isRepeatable shouldBe true
        SuppressWarnings::class.java.isRepeatable shouldBe false
    }

    @Test
    fun `obtain class reference for Java codegen`() {
        String::class.java.reference shouldBe "String"
        List::class.java.reference shouldBe "java.util.List"
    }
}
