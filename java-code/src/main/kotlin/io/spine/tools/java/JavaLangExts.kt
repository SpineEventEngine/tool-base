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

@file:JvmName("JavaLangTypes")

package io.spine.tools.java

/**
 * Tells if this class belongs to the "java.lang" package.
 */
public val Class<*>.isJavaLang: Boolean
    get() = name.contains("java.lang")

/**
 * Tells if this annotation type is repeatable.
 *
 * Since the receiver is the Java class, we check the presence of
 * [java.lang.annotation.Repeatable] annotation, not [kotlin.annotation.Repeatable].
 */
public val <T: Annotation> Class<T>.isRepeatable: Boolean
    get() = isAnnotationPresent(java.lang.annotation.Repeatable::class.java)

/**
 * Obtains the code which is used for referencing this class in Java code.
 *
 * @return a simple class name for the class belonging to `java.lang` package.
 *         Otherwise, a canonical name is returned.
 */
public val <T: Any> Class<T>.reference: String
    get() = if (isJavaLang) simpleName else canonicalName
