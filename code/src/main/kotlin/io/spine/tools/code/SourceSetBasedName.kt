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
 * A base for names of Gradle project objects that are based on a name of a source set.
 */
public open class SourceSetBasedName protected constructor(

    /**
     * A formatting string which refers the source set using [SourceSetName.toPrefix]
     * of the task name has it at the beginning of the name, or by [SourceSetName.toInfix]
     * if the name of the source set comes in the middle.
     */
    private val value: String,

    /**
     * The name of the source set to which this object belongs.
     */
    public val sourceSetName: SourceSetName
) {

    /** Obtains the string value of this name. */
    public fun name(): String = value

    /** Obtains the string value of this name. */
    override fun toString(): String = value

    override fun hashCode(): Int = value.hashCode()

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (javaClass != other?.javaClass) {
            return false
        }
        other as SourceSetBasedName
        return value == other.value
                // Just comparing values should be enough for equality because the `value` property
                // refers to a name of a source set.
                // This comparison is a safety measure for the cases similar to
                // the `SourceSetName.main` which returns empty string in prefix and infix forms.
                // Other cases for `SourceSetName` introduced in the future may break our
                // current assumptions for equality. Comparing both properties keeps us at the
                // safe side.
                && sourceSetName == other.sourceSetName
    }

    public companion object {

        /**
         * Obtains a suffix for a name, assuming that the passed name of a source set
         * is used in the prefix form.
         *
         * If the source set name prefix form is an empty string, the given [value] is returned.
         * If the prefix form of the source set name is not an empty string, the first
         * character of the `value` is [title-cased][String.titleCase] in
         * the returned value.
         */
        public fun suffix(ssnAsPrefix: SourceSetName, value: String): String =
            if (ssnAsPrefix.toPrefix().isEmpty())
                value
            else
                value.titleCase()
    }
}
