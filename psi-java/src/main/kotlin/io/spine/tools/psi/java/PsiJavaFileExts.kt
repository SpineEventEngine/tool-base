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

import com.intellij.psi.PsiClass
import com.intellij.psi.PsiJavaFile

/**
 * Obtains the top class declared in this Java file.
 */
public val PsiJavaFile.topLevelClass: PsiClass
    get() {
        check(classes.isNotEmpty()) {
            "The Java file `$this` has no classes."
        }
        return classes[0]
    }

/**
 * Locates a class by its simple name in the given Java file.
 *
 * If a class is nested, the simple name must include the names of all the enclosing classes
 * from outermost to innermost.
 */
public fun PsiJavaFile.locate(vararg simpleName: String): PsiClass? =
    locate(simpleName.asIterable())

/**
 * Locates a class by its simple name in the given Java file.
 *
 * If a class is nested, the simple name must include the names of all the enclosing classes
 * from outermost to innermost.
 */
@Suppress("ReturnCount")
public fun PsiJavaFile.locate(simpleName: Iterable<String>): PsiClass? {
    val names = simpleName.toMutableList()
    require(names.isNotEmpty()) {
        "The list of simple class names must not be empty."
    }
    // There's only one top-level class in a Java file.
    val topLevel = classes.first()
    if (topLevel.name != names[0]) {
        // The top-level class in the file does not match the first simple name.
        // No need to look further.
        return null
    }
    if (names.size == 1) {
        return topLevel
    }
    // Proceed to nested classes.
    names.removeAt(0)

    var currentClass = topLevel

    while(currentClass != null) {
        currentClass.innerClasses.firstOrNull { it.name == names[0] }?.let {
            if (names.size == 1) {
                return it
            }
            names.removeAt(0)
            currentClass = it
        } ?: return null // None of the nested classes matches the next simple name.
    }
    return null
}
