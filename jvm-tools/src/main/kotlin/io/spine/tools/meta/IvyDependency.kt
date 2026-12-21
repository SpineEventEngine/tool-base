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

package io.spine.tools.meta

/**
 * A test-only implementation of the [Dependency] interface that complements
 * the production [MavenArtifact] class which implements the same interface.
 *
 * The purpose of this class is to provide a quasi-production class with
 * a dependency string format that contains spaces and quotes.
 * This allows having meaningful tests for the [Dependencies] class
 * handing escaping of unusual characters.
 *
 * This class belongs to the production code because the [Dependencies] class
 * handles the `ivy:` format, delegating parsing to this class.
 *
 * @see Dependencies.parse
 */
internal data class IvyDependency(
    val org: String,
    val name: String,
    val rev: String
): Dependency {

    companion object {

        /**
         * The prefix of the dependency definition.
         */
        const val PREFIX: String = "ivy:"

        private val pattern = " org=\"(.+)\" name=\"(.+)\" rev=\"(.+)\"".toRegex()

        @Suppress("MagicNumber") // OK for regex group names.
        fun parse(value: String): IvyDependency {
            require(value.startsWith(PREFIX))
            val def = value.substring(PREFIX.length)
            val match = pattern.find(def)
            check(match != null) { "Unrecognized Ivy dependency format: `$def`." }
            val org = match.groupValues[1]
            val name = match.groupValues[2]
            val rev = match.groupValues[3]
            return IvyDependency(org, name, rev)
        }
    }

    override fun toString(): String = "$PREFIX org=\"$org\" name=\"$name\" rev=\"$rev\""
}
