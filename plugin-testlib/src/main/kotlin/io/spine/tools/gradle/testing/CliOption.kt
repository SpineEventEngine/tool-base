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

import io.spine.annotation.VisibleForTesting
import org.gradle.api.logging.LogLevel

/**
 * A command line option passed to a Gradle runner.
 */
internal data class CliOption(val name: String) {

    init {
        require(name.isNotBlank())
    }

    companion object {

        internal const val prefix = "--"

        @JvmField
        val stacktrace: CliOption = CliOption("stacktrace")

        @JvmField
        @Deprecated("Please use `GradleProjectSetup.withLogging(LogLevel)`.")
        @Suppress("unused")
        val debug: CliOption = CliOption("debug")

        @JvmField
        val noDaemon: CliOption = CliOption("no-daemon")
    }

    /**
     * Obtains the name of this option prefixed with `--` to be used as command line argument.
     */
    fun argument(): String = prefix + name

    /**
     * Obtains the value for passing in a command line.
     *
     * @see [argument]
     */
    override fun toString(): String = argument()
}

/**
 * Turns this [LogLevel] into a command line option passed to the Gradle process.
 */
@VisibleForTesting
internal fun LogLevel.toCliOption() = CliOption(name.lowercase())
