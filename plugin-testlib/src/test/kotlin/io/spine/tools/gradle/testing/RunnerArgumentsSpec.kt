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
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.spine.tools.gradle.task.JavaTaskName.Companion.compileJava
import io.spine.tools.gradle.testing.CliOption.Companion.noDaemon
import io.spine.tools.gradle.testing.CliOption.Companion.stacktrace
import org.gradle.api.logging.LogLevel
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`RunnerArguments` should")
class RunnerArgumentsSpec {

    @Test
    fun `contain task name`() {
        val args = RunnerArguments().forTask(compileJava)
        assertThat(args).containsExactly(
            compileJava.name(),
            stacktrace.argument()
        )
    }

    @Test
    fun `contain logging level flag`() {
        val level = LogLevel.INFO
        val args = RunnerArguments()
            .withLoggingLevel(level)
            .forTask(compileJava)
        assertThat(args).containsExactly(
            compileJava.name(),
            stacktrace.argument(),
            level.toCliOption().argument()
        )
    }

    @Test
    fun `contain Gradle properties`() {
        val args = RunnerArguments().withProperties(
            mapOf(
                "foo1" to "bar1",
                "foo2" to "bar2"
            )
        ).forTask(compileJava)

        assertThat(args).containsExactly(
            compileJava.name(),
            stacktrace.argument(),
            CliProperty("foo1", "bar1").argument(),
            CliProperty("foo2", "bar2").argument()
        )
    }

    @Test
    fun `turn off stacktrace output`() {
        val args = RunnerArguments().noStacktrace().forTask(compileJava)
        args shouldNotContain stacktrace.argument()
    }

    @Test
    fun `turn off daemons mode`() {
        val args = RunnerArguments().noDaemon().forTask(compileJava)
        args shouldContain noDaemon.argument()
    }
}
