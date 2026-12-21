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

package io.spine.tools.code

import com.google.common.testing.EqualsTester
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`SourceSetBasedName` should")
internal class SourceSetBasedNameSpec {

    private class TaskName(value: String, ssn: SourceSetName) : SourceSetBasedName(value, ssn)

    @Test
    fun `expose its value via 'name()' and 'toString()'`() {
        val name = TaskName("generateMain", SourceSetName.main)

        name.name() shouldBe "generateMain"
        name.toString() shouldBe "generateMain"
        name.sourceSetName shouldBe SourceSetName.main
    }

    @Test
    fun `support equality`() {
        EqualsTester()
            .addEqualityGroup(
                TaskName("generate", SourceSetName.main),
                TaskName("generate", SourceSetName.main)
            )
            .addEqualityGroup(TaskName("generate", SourceSetName.test))
            .addEqualityGroup(TaskName("compile", SourceSetName.main))
            .testEquals()
    }

    @Test
    fun `compute a suffix taking the source set prefix form into account`() {
        SourceSetBasedName.suffix(SourceSetName.main, "value") shouldBe "value"
        SourceSetBasedName.suffix(SourceSetName.test, "value") shouldBe "Value"
    }
}
