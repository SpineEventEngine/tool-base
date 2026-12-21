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

import org.gradle.api.logging.Logger

/**
 * Prints a lazily evaluated message, if `debug` logging is enabled.
 */
public inline fun Logger.debug(message: () -> String) {
    if (isDebugEnabled) {
        debug(message())
    }
}

/**
 * Prints a lazily evaluated message, if `info` logging is enabled.
 */
public inline fun Logger.info(message: () -> String) {
    if (isInfoEnabled) {
        info(message())
    }
}

/**
 * Prints a lazily evaluated message, if `warn` logging is enabled.
 */
public inline fun Logger.warn(message: () -> String) {
    if (isWarnEnabled) {
        warn(message())
    }
}

/**
 * Prints a lazily evaluated message, if `error` logging is enabled.
 */
public inline fun Logger.error(message: () -> String) {
    if (isErrorEnabled) {
        error(message())
    }
}

/**
 * Executes the function [fn] and logs the amount of time in milliseconds it took.
 *
 * The logging level for the message is `debug`. If `debug` logging is not enabled,
 * the function is still executed.
 *
 * @param action The name of the action to invoke.
 * @param fn The action.
 * @return the result of invoking the action.
 */
@Suppress("ImplicitDefaultLocale", "MagicNumber") // intended in `String.format()` below.
public inline fun <T> Logger.logTime(action: String, fn: () -> T): T {
    val startNs = System.nanoTime()
    val result = fn()
    val endNs = System.nanoTime()

    val timeNs = endNs - startNs
    val timeMs = timeNs.toDouble() / 1_000_000

    debug { String.format("`%s` took %.2f ms.", action, timeMs) }

    return result
}
