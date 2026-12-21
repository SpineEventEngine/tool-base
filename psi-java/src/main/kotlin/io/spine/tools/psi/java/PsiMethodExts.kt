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

import com.intellij.psi.PsiMethod
import io.spine.tools.psi.addFirst
import io.spine.tools.psi.java.Environment.elementFactory

/**
 * Annotates this method using the given annotation code.
 */
public fun PsiMethod.annotate(annotationCode: String) {
    val annotation = elementFactory.createAnnotationFromText(annotationCode, containingClass)
    modifierList.addFirst(annotation)
}

/**
 * Creates Javadoc comment and adds it as the first element of this method.
 */
public fun PsiMethod.addJavadoc(text: String) {
    val doc = elementFactory.createDocCommentFromText(text)
    addFirst(doc)
}

/**
 * Annotates this method with `@Override`.
 */
public fun PsiMethod.annotateOverride() {
    annotate(Override::class.java)
}

/**
 * Tells if this method is annotated with the given annotation.
 */
public fun PsiMethod.isAnnotated(cls: Class<out Annotation>): Boolean {
    return modifierList.findAnnotation(cls.name) != null
            // If PSI is not supplied with JDK, annotations from `java.lang` are not resolved.
            // Double check using the simple class name.
            || modifierList.findAnnotation(cls.simpleName) != null
}

/**
 * Annotates this method with the given annotation if it's not yet added.
 */
public fun PsiMethod.annotate(cls: Class<out Annotation>) {
    if (!isAnnotated(cls)) {
        val annotation = elementFactory.createAnnotationFromText("@${cls.reference}", this)
        modifierList.addBefore(annotation, modifierList.firstChild)
    }
}

// We do have similar extensions in the `tool-base` module,
// but we don't want to add the dependency on it just because of these small bits.

private val <T : Annotation> Class<T>.isJavaLang: Boolean
    get() = name.contains("java.lang")

private val <T : Annotation> Class<T>.reference: String
    get() = if (isJavaLang) simpleName else canonicalName
