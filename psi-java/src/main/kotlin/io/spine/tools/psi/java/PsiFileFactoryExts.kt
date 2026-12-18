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

import com.intellij.ide.highlighter.JavaFileType
import com.intellij.psi.PsiFileFactory
import com.intellij.psi.PsiJavaFile
import io.spine.string.containsAny
import java.time.Instant

/**
 * Creates a Java file with the top-level class with the given name.
 *
 * @param packageName The package to which the class belongs. Can be an empty string.
 * @param className The simple name of the class.
 */
public fun PsiFileFactory.createJavaFile(
    packageName: String,
    className: String,
    publicClass: Boolean = false,
    finalClass: Boolean = false,
    modificationStamp: Instant = Instant.now()
): PsiJavaFile {
    require(className.isNotBlank()) {
        "The class name must not be blank. Encountered: `$className`."
    }
    require(className.containsAny('.', '$').not()) {
        "The class name must be simple. Encountered: `$className`."
    }
    val packageBlock =
        if (packageName.isBlank()) "" else "package $packageName;\n\n"
    val modifiers =
        (if (publicClass) "public " else "") + (if (finalClass) "final " else "")
    val code =
        packageBlock +
        """
        ${modifiers}class $className {
        }    
        """.trimIndent()
    val psiFile = createFileFromText(
        "$className.java",
        JavaFileType.INSTANCE,
        code,
        modificationStamp.toEpochMilli(),
        true /* `eventSystemEnabled` */
    ) as PsiJavaFile
    return psiFile
}
