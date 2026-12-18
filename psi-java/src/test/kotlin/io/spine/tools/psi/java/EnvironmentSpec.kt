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

import com.intellij.openapi.fileTypes.FileTypeRegistry
import io.kotest.matchers.shouldNotBe
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`Environment` should")
internal class EnvironmentSpec {

    companion object {

        @BeforeAll
        @JvmStatic
        fun initEnvironment() {
            Environment.setUp()
        }
    }

    @Test
    fun `register 'FileTypeManager' service so that 'FileTypeRegistry' is available`() {
        val registry = FileTypeRegistry.getInstance()
        registry shouldNotBe null
    }

    @Test
    fun `expose the initialized application`() {
        Environment.application shouldNotBe null
    }

    @Test
    fun `expose the initialized project`() {
        Environment.project shouldNotBe null
    }
}
