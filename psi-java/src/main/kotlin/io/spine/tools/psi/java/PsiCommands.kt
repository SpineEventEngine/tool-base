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

package io.spine.tools.psi.java

import com.intellij.openapi.command.CommandProcessor
import io.spine.tools.psi.java.Environment.commandProcessor
import io.spine.tools.psi.java.Environment.project

/**
 * Executes the given [runnable] as a PSI modification [command][CommandProcessor.executeCommand],
 * ensuring any errors thrown by the [runnable] are handled using the provided [errorHandler].
 *
 * By default, the [CoreCommandProcessor][com.intellij.openapi.command.impl.CoreCommandProcessor]
 * used for PSI command processing
 * [suppresses][com.intellij.openapi.command.impl.CoreCommandProcessor.executeCommand]
 * any [Throwable] thrown by the command, making it difficult for PSI users to detect
 * and handle errors.
 *
 * To address this, the given [runnable] is wrapped in a try-catch block.
 * Any thrown errors or exceptions are passed to the provided [errorHandler].
 *
 * If no custom [errorHandler] is provided, the default behavior simply
 * rethrows anything thrown by [runnable].
 *
 * @param runnable The [Runnable] to execute as a PSI modification.
 * @param errorHandler A lambda to handle any [Throwable] thrown by the [runnable].
 */
@JvmOverloads
@JvmName("execute")
@Suppress("TooGenericExceptionCaught") // We need everything, including `java.lang.Error`.
public fun execute(errorHandler: (Throwable) -> Unit = { throw it }, runnable: Runnable) {
    var caught: Throwable? = null
    val withHandledErrors = Runnable {
        try {
            runnable.run()
        } catch (t: Throwable) {
            caught = t
        }
    }
    commandProcessor.executeCommand(project, withHandledErrors, null, null)
    if (caught != null) {
        errorHandler(caught)
    }
}
