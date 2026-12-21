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

@file:JvmName("Classpaths")

package io.spine.tools.java.code

import java.io.File.pathSeparator
import java.lang.System.lineSeparator

/**
 * Creates a new instance of [Classpath] parsing its items
 * from the given string.
 */
public fun parseClasspath(cp: String): Classpath {
    val items = cp.split(pathSeparator)
    return classpath {
        item.addAll(items)
    }
}

/**
 * Prints classpath to a text block putting each item on a separate line
 * finished with [pathSeparator].
 */
public fun Classpath.printItems(): String {
    return itemList.joinToString(pathSeparator + lineSeparator())
}

/**
 * Obtains all items of this classpath.
 *
 * This method is a shortcut for [Classpath.getItemList].
 *
 * @see [jars]
 */
public fun Classpath.items(): List<String> = itemList

/**
 * Obtains [items] of the classpath which are JAR files.
 *
 * @see [items]
 */
public fun Classpath.jars(): List<String> {
    return itemList.filter { it.endsWith(".jar") }
}
