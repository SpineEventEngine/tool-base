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

package io.spine.tools.gradle.testing

import com.google.common.truth.Truth.assertThat
import io.spine.tools.gradle.testing.CliOption.Companion.prefix
import io.spine.tools.gradle.testing.CliOption.Companion.stacktrace
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("`CliOption` should")
class CliOptionSpec {

    @Test
    fun `prohibit empty or blank values`() {
        assertThrows<IllegalArgumentException> {  CliOption("") }
        assertThrows<IllegalArgumentException> {  CliOption(" ") }
    }

    @Test
    fun `have prefix in string form`() {
        assertThat(stacktrace.toString()).startsWith(prefix)
    }

}
