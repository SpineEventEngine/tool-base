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

package io.spine.tools.code

import io.spine.string.titleCase

/**
 * A name of a Gradle project source set.
 */
public data class SourceSetName(val value: String) {

    init {
        require(value.isNotBlank())
    }

    public companion object {
        @JvmField
        public val main: SourceSetName = SourceSetName("main")

        @JvmField
        public val test: SourceSetName = SourceSetName("test")
    }

    /** Returns the [value] of the source set name. */
    override fun toString(): String {
        return value
    }

    /**
     * Obtains the name of the source set with the first character capitalized, if
     * it is not [main].
     *
     * For [main], an empty string is returned.
     */
    public fun toInfix(): String {
        if (this == main) {
            return ""
        }
        return value.titleCase()
    }

    /**
     * If this name is not [main], returns its value. For [main], returns an empty string.
     */
    public fun toPrefix(): String {
        if (this == main) {
            return ""
        }
        return value
    }
}
