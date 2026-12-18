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

package io.spine.tools.gradle

import com.google.common.collect.ImmutableList
import io.spine.annotation.Internal
import kotlin.reflect.KClass
import org.gradle.api.Project
import org.gradle.api.provider.ListProperty

/**
 * A Gradle [ListProperty] which is automatically instantiated by
 * the [ObjectFactory][org.gradle.api.model.ObjectFactory] of the associated project.
 *
 * @param E the type of the elements in the list.
 * @param project
 *         the project which provides an object factory for creating Gradle properties.
 * @param klass
 *         the class of the elements in the list.
 */
@Internal
public class Ordered<E : Any>(project: Project, klass: KClass<E>) :
    ListProperty<E> by project.objects.listProperty(klass.java) {

    /**
     * Creates a new `Ordered`.
     *
     * This is a Java-friendly constructor. Use the primary constructor in Kotlin.
     *
     * @param project
     *         the project which provides an object factory for creating Gradle properties.
     * @param cls
     *         the Java class of the elements in the list.
     */
    public constructor(project: Project, cls: Class<E>) : this(project, cls.kotlin)

    /**
     * Obtains the value of this property and applies the given mapping function to each element.
     *
     * @param T the target type of the transformation.
     */
    public fun <T : Any> transform(transformer: (E) -> T): ImmutableList<T> =
        get().map(transformer).toImmutableList()
}

private fun <T : Any> Iterable<T>.toImmutableList(): ImmutableList<T> = ImmutableList.copyOf(this)
