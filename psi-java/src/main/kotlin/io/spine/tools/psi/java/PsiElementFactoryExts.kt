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
import com.intellij.psi.PsiClassType
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementFactory
import com.intellij.psi.PsiJavaCodeReferenceElement
import com.intellij.psi.PsiMethod
import com.intellij.psi.javadoc.PsiDocComment
import io.spine.string.containsLineSeparators
import org.jetbrains.annotations.TestOnly

/**
 * Creates a private no-op constructor for the given class.
 *
 * The created constructor accepts no parameters.
 * This function could be useful for creating constructors of utility classes, or
 * for classes that should not be instantiated from outside the code of
 * the generated class.
 *
 * @param javadocLine Optional single-line text for Javadoc comment to be generated.
 *   If `null`, no Javadoc comment will be created.
 * @return The generated constructor.
 * @see PsiElementFactory.createMethodFromText
 */
public fun PsiElementFactory.createPrivateConstructor(
    cls: PsiClass,
    javadocLine: String? = null,
): PsiMethod {
    val ctor = createMethodFromText("""
        private ${cls.name}() {
        }            
        """.trimIndent(), cls
    )
    if (javadocLine != null) {
        val javadoc = createJavadoc(javadocLine)
        ctor.addBefore(javadoc, ctor.firstChild)
    }
    return ctor
}

/**
 * Creates a single-line Javadoc comment using the given text.
 *
 * @param line A non-empty one-line text of the Javadoc comment.
 * @return The generated Javadoc comment.
 * @throws IllegalArgumentException If the given line is empty or contains line separators.
 * @see PsiElementFactory.createDocCommentFromText
 */
public fun PsiElementFactory.createJavadoc(line: String): PsiDocComment {
    require(line.isNotEmpty()) {
        "Unable to create a Javadoc comment with an empty text."
    }
    require(!line.containsLineSeparators()) {
        "Please use `createDocCommentFromText()` for creating multi-line Javadoc comments."
    }
    val javadoc = createDocCommentFromText("""
        /** $line */    
        """.trimIndent()
    )
    return javadoc
}

/**
 * Creates a no-op method which returns `void`.
 *
 * Use this extension for creating stub instances of [PsiMethod] for code generation tests.
 */
@TestOnly
public fun PsiElementFactory.createStubMethod(name: String): PsiMethod {
    val method = createMethodFromText("""
        void $name() {}
        """.trimIndent(), null
    )
    return method
}

/**
 * Creates a class type which represents the Java class specified by the generic parameter [T].
 */
public inline fun <reified T: Any> PsiElementFactory.createClassType(): PsiClassType {
    val clsType = createTypeByFQClassName(T::class.java.canonicalName)
    return clsType
}

/**
 * Creates a reference to the class with the given name.
 *
 * @param context The PSI element used as the context for resolving the reference.
 * @param className The name of the class. It could be fully qualified or a simple name.
 * @param genericParams Optional generic parameters if the class is generic.
 * @return New class reference.
 * @see PsiElementFactory.createInterfaceReference
 */
@JvmName("createClassReference")
public fun PsiElementFactory.createClassReference(
    className: String,
    vararg genericParams: String,
    context: PsiElement? = null
): PsiJavaCodeReferenceElement = createClassReference(className, genericParams.toList(), context)

/**
 * Creates a reference to the class with the given name.
 *
 * @param className The name of the class. It could be fully qualified or a simple name.
 * @param genericParams Optional generic parameters if the class is generic.
 * @param context The PSI element used as the context for resolving the reference.
 * @return New class reference.
 * @see PsiElementFactory.createInterfaceReference
 */
@JvmName("createClassReference")
public fun PsiElementFactory.createClassReference(
    className: String,
    genericParams: Iterable<String> = emptyList(),
    context: PsiElement? = null,
): PsiJavaCodeReferenceElement {
    val params = genericParams.toList()
    return if (params.isEmpty()) {
        createReferenceFromText(className, context)
    } else {
        val paramsText = genericParams.joinToString(", ")
        val superClassRef = "$className<$paramsText>"
        createReferenceFromText(superClassRef, context)
    }
}

/**
 * Creates a reference to the interface with the given name.
 *
 * @param context The PSI element used as the context for resolving the reference.
 * @param interfaceName The name of the interface. It could be fully qualified or a simple name.
 * @param genericParams Optional generic parameters if the interface is generic.
 * @return New interface reference.
 * @see PsiElementFactory.createClassReference
 */
@JvmName("createInterfaceReference")
public fun PsiElementFactory.createInterfaceReference(
    interfaceName: String,
    vararg genericParams: String,
    context: PsiElement? = null
): PsiJavaCodeReferenceElement =
    createInterfaceReference(interfaceName, genericParams.toList(), context)

/**
 * Creates a reference to the interface with the given name.
 *
 * @param context The PSI element used as the context for resolving the reference.
 * @param interfaceName The name of the interface. It could be fully qualified or a simple name.
 * @param genericParams Optional generic parameters if the interface is generic.
 * @return New interface reference.
 * @see PsiElementFactory.createClassReference
 */
public fun PsiElementFactory.createInterfaceReference(
    interfaceName: String,
    genericParams: Iterable<String> = emptyList(),
    context: PsiElement? = null
): PsiJavaCodeReferenceElement = createClassReference(interfaceName, genericParams, context)
