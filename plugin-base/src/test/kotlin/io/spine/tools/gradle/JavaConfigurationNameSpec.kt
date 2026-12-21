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

package io.spine.tools.gradle

import io.kotest.matchers.shouldBe
import io.spine.tools.code.SourceSetName.Companion.test
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`JavaConfigurationName` should")
internal class JavaConfigurationNameSpec {

    @Test
    fun `provide names of the 'main' source set configurations`() {
        JavaConfigurationName.let {
            it.annotationProcessor.name() shouldBe "annotationProcessor"
            it.api.name() shouldBe "api"
            it.implementation.name() shouldBe "implementation"
            it.compileOnly.name() shouldBe "compileOnly"
            it.compileClasspath.name() shouldBe "compileClasspath"
            it.runtimeOnly.name() shouldBe "runtimeOnly"
            it.runtimeClasspath.name() shouldBe "runtimeClasspath"
        }
    }

    @Test
    fun `provide names of the 'test' source set configurations`() {
        JavaConfigurationName.let {
            it.testAnnotationProcessor.name() shouldBe "testAnnotationProcessor"
            it.testImplementation.name() shouldBe "testImplementation"
            it.testCompileClasspath.name() shouldBe "testCompileClasspath"
            it.testRuntimeOnly.name() shouldBe "testRuntimeOnly"
            it.testRuntimeClasspath.name() shouldBe "testRuntimeClasspath"
        }
    }

    @Test
    @Suppress("DEPRECATION") // Cover deprecated, but still declared, configurations.
    fun `provide names of standalone configurations`() {
        JavaConfigurationName.let {
            it.classpath.name() shouldBe "classpath"
            it.protobuf.name() shouldBe "protobuf"
            it.fetch.name() shouldBe "fetch"
            it.compile.name() shouldBe "compile"
        }
    }

    @Test
    fun `compose configuration names for an arbitrary source set`() {
        JavaConfigurationName.let {
            it.annotationProcessor(test).name() shouldBe "testAnnotationProcessor"
            it.implementation(test).name() shouldBe "testImplementation"
            it.compileClasspath(test).name() shouldBe "testCompileClasspath"
            it.runtimeOnly(test).name() shouldBe "testRuntimeOnly"
            it.runtimeClasspath(test).name() shouldBe "testRuntimeClasspath"
        }
    }

    @Test
    fun `expose 'value' as an alias of 'name'`() {
        JavaConfigurationName.api.value() shouldBe "api"
    }
}
