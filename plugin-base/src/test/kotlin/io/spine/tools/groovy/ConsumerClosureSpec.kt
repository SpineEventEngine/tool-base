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

package io.spine.tools.groovy

import io.kotest.matchers.shouldBe
import io.spine.tools.groovy.ConsumerClosure.Action
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`ConsumerClosure` should")
internal class ConsumerClosureSpec {

    @Test
    fun `invoke the wrapped action upon a call`() {
        var received: String? = null
        val closure = ConsumerClosure.closure(Action<String> { received = it })

        closure.call("payload")

        received shouldBe "payload"
    }
}
