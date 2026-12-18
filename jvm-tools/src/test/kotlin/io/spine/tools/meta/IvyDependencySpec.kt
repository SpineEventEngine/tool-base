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
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

internal class IvyDependencySpec {

    private lateinit var org: String
    private lateinit var name: String
    private lateinit var rev: String

    private lateinit var strForm: String

    @BeforeEach
    fun generateParts() {
        org = randomString()
        name = randomString()
        rev = randomString()
        strForm = "${IvyDependency.PREFIX} org=\"$org\" name=\"$name\" rev=\"$rev\""
    }

    @Test
    fun `provide string form with all components`() {
        val idep = IvyDependency(org, name, rev)

        idep.toString() shouldBe strForm
    }

    @Test
    fun `parse string representation`() {
        val idep = IvyDependency.parse(strForm)

        idep shouldBe IvyDependency(org, name, rev)
    }
}
