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

/**
 * A command line argument for properties passed to Gradle runner.
 */
internal data class CliProperty(val name: String, val value: String) {

    init {
        require(name.isNotBlank())
    }

    /**
     * Creates a property from a map entry.
     */
    constructor(entry: Map.Entry<String, String>): this(entry.key, entry.value)

    /**
     * Obtains the value passed as command line argument using the format `"-P${name}=${value}"`
     */
    fun argument(): String = "-P${name}=${value}"
}
