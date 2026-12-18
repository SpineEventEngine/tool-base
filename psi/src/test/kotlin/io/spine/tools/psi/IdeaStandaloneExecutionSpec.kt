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

package io.spine.tools.psi

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow

@DisplayName("`IdeaStandaloneExecution` should")
internal class IdeaStandaloneExecutionSpec {

    @Test
    fun `set up the system properties for the standalone PSI execution`() {
        // The headless flag is forced on only when it was undefined, so capture
        // its prior value to assert that exact contract below.
        val headlessBefore = System.getProperty("java.awt.headless")

        IdeaStandaloneExecution.setUp()

        System.getProperty("idea.io.use.nio2") shouldBe "true"
        System.getProperty("project.structure.add.tools.jar.to.new.jdk") shouldBe "false"
        System.getProperty("psi.track.invalidation") shouldBe "true"
        System.getProperty("psi.incremental.reparse.depth.limit") shouldBe "1000"
        System.getProperty("ide.hide.excluded.files") shouldBe "false"
        System.getProperty("ast.loading.filter") shouldBe "false"
        System.getProperty("idea.ignore.disabled.plugins") shouldBe "true"
        System.getProperty("idea.plugins.compatible.build") shouldBe "999.SNAPSHOT"

        // `java.awt.headless` is set to `"true"` only if it was previously
        // undefined; an environment-provided value is left untouched.
        val headlessAfter = System.getProperty("java.awt.headless")
        if (headlessBefore == null) {
            headlessAfter shouldBe "true"
        } else {
            headlessAfter shouldBe headlessBefore
        }
    }

    @Test
    fun `be idempotent across repeated calls`() {
        IdeaStandaloneExecution.setUp()
        assertDoesNotThrow {
            // The second call must short-circuit on the `configured` flag.
            IdeaStandaloneExecution.setUp()
        }
    }
}
