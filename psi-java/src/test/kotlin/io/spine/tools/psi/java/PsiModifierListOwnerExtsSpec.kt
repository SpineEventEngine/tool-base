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

package io.spine.tools.psi.java

import com.intellij.psi.PsiModifierListOwner
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("`PsiModifierListOwner` extensions should")
class PsiModifierListOwnerExtsSpec {

    private lateinit var cls: PsiModifierListOwner

    @BeforeEach
    fun createClass() {
        cls = Environment.elementFactory.createClass("Stub")
        execute {
            cls.removePublic()
        }
    }

    @Nested
    inner class
    `add modifiers` {

        @Test
        fun public() {
            cls.isPublic shouldBe false
            execute { cls.makePublic() }
            cls.isPublic shouldBe true
        }

        @Test
        fun final() {
            cls.isFinal shouldBe false
            execute { cls.makeFinal() }
            cls.isFinal shouldBe true
        }

        @Test
        fun static() {
            cls.isStatic shouldBe false
            execute { cls.makeStatic() }
            cls.isStatic shouldBe true
        }
    }
}
