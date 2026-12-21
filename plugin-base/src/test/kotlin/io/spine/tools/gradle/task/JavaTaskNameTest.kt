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

package io.spine.tools.gradle.task

import io.kotest.matchers.shouldBe
import io.spine.tools.code.SourceSetName
import io.spine.tools.code.SourceSetName.Companion.main
import io.spine.tools.code.SourceSetName.Companion.test
import io.spine.tools.gradle.task.JavaTaskName.Companion.classes
import io.spine.tools.gradle.task.JavaTaskName.Companion.compileJava
import io.spine.tools.gradle.task.JavaTaskName.Companion.compileTestJava
import io.spine.tools.gradle.task.JavaTaskName.Companion.processResources
import io.spine.tools.gradle.task.JavaTaskName.Companion.processTestResources
import io.spine.tools.gradle.task.JavaTaskName.Companion.testClasses
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("`JavaTaskName` should")
class JavaTaskNameSpec {

    @Nested
    inner class `provide 'compileJava' task for` {

        @Test
        fun `'main' source set`() {
            compileJava(main).name() shouldBe "compileJava"
        }

        @Test
        fun `'test' source set`() {
            compileJava(test).name() shouldBe "compileTestJava"
        }

        @Test
        fun `custom source set`() {
            compileJava(SourceSetName("somethingSpecial")).name() shouldBe
                    "compileSomethingSpecialJava"
        }
    }

    @Nested
    inner class `provide 'classes' task for` {

        @Test
        fun `'main' source set`() {
            classes(main).name() shouldBe "classes"
        }

        @Test
        fun `'test' source set`() {
            classes(test).name() shouldBe "testClasses"
        }

        @Test
        fun `custom source set`() {
            classes(SourceSetName("blueWaterline")).name() shouldBe "blueWaterlineClasses"
        }
    }

    @Nested
    inner class `provide 'processResources' task for` {

        @Test
        fun `'main' source set`() {
            processResources(main).name() shouldBe "processResources"
        }

        @Test
        fun `'test' source set`() {
            processResources(test).name() shouldBe "processTestResources"
        }

        @Test
        fun `custom source set`() {
            processResources(SourceSetName("goldMine")).name() shouldBe "processGoldMineResources"
        }
    }

    @Test
    fun `expose properties for compatibility with the previous versions`() {
        compileJava shouldBe compileJava(main)
        compileTestJava shouldBe compileJava(test)
        classes shouldBe classes(main)
        testClasses shouldBe classes(test)
        processResources shouldBe processResources(main)
        processTestResources shouldBe processResources(test)
    }
}
