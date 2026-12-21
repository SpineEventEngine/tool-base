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

package io.spine.tools.kotlin

import kotlin.reflect.KClass

/**
 * The packages imported by default to every Kotlin file.
 *
 * @see <a href="https://kotlinlang.org/docs/packages.html#default-imports">Default imports</a>
 */
public val defaultPackages: List<String> by lazy {
    listOf(
        "kotlin",
        "kotlin.annotation",
        "kotlin.collections",
        "kotlin.comparisons",
        "kotlin.io",
        "kotlin.ranges",
        "kotlin.sequences",
        "kotlin.text",
        "kotlin.jvm",
        "java.lang"
    )
}

/**
 * Obtains the code which is used for referencing this Kotlin class in the _Kotlin_ code.
 *
 * For referencing a Kotlin class from the Java code, please use
 * `io.spine.tools.java.reference` of the `java-code` module.
 *
 * @return [KClass.simpleName] for the class belonging to [defaultPackages].
 *         Otherwise, [KClass.qualifiedName] is returned.
 */
public val <T: Any> KClass<T>.reference: String
    get() {
        return if (packageName in defaultPackages) {
            simpleName ?: "$this"
        } else {
            qualifiedName ?: "$this"
        }
    }

/*
 * This is the shortcut for obtaining a package for the Kotlin class.
 *
 * At the time of writing, there's now a reliable way known to the authors
 * to obtain a package in cross-platform way in Kotlin without resorting to
 * `expect/actual` mechanism for platform detection.
 *
 * We assume that classes using this extension would be mostly from the platform
 * or, even if they are nested inside other classes, their references would
 * be fully qualified anyway.
 *
 * The value returns a substring before the last '.' in the [qualifiedName] of the class or
 * an empty string if the [qualifiedName] is not available.
 */
private val <T: Any> KClass<T>.packageName: String
    get() = qualifiedName?.substringBeforeLast('.') ?: ""
