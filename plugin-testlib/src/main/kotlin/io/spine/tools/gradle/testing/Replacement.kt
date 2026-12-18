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

import java.io.File

/**
 * A replacement to be made in a text.
 *
 * Scans the text for the occurrences of the token, such as `@MY_TOKEN@`,
 * and replaces them with the passed text value.
 *
 * This type uses the token names as-is. It is a responsibility of callers to provide
 * the correct name for the token with the respect of the format they consider to be legit.
 *
 * @param token the name of the token
 * @param value the value to replace the token occurrences to; may be blank
 */
public data class Replacement(public val token: String, public val value: String) {

    init {
        require(token.isNotBlank())
    }

    /**
     * Replaces all occurrences of [token][token].
     *
     * The passed [file] must exist and must not be a folder.
     */
    public fun replaceIn(file: File) {
        ensureFileAndExists(file)
        val original = file.readText()
        val modified = original.replace(token, value)
        if (modified != original) {
            file.writeText(modified)
        }
    }

    private fun ensureFileAndExists(file: File) {
        require(file.exists()) {
            "`Replacement` requires an existing file, but none found at `${file.absolutePath}`."
        }
        require(!file.isDirectory) {
            "`Replacement` cannot be launched in a directory `${file.absolutePath}`. " +
                    "Please pass a single file instead."
        }
    }
}
