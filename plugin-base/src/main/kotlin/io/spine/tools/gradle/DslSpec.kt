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

import io.spine.string.simpleClassName
import kotlin.reflect.KClass
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.plugins.ExtensionContainer

/**
 * The specification of an extension added to an [ExtensionAware] instance.
 *
 * An instance of this class helps a Gradle plugin that need to
 * introduce a custom extension to a [project][org.gradle.api.Project] or
 * another [ExtensionAware] instance for providing DSL for tuning features
 * offered by the plugin.
 *
 * Authors of the Gradle plugin class should call the [findOrCreateIn] function
 * passing appropriate [ExtensionAware] under which the extension will be created.
 * Presumably, the call to [findOrCreateIn] should be made in
 * the [apply][org.gradle.api.Plugin.apply] function of the plugin or shortly
 * _after_ the plugin is applied.
 *
 * @param E The type of the extension.
 *
 * @param name The name of the extension as it appears under
 *   the [parent DSL][findOrCreateIn] element.
 * @param extensionClass The class of the extension.
 * @see findOrCreateIn
 */
public open class DslSpec<E : Any>(
    public val name: String,
    public val extensionClass: KClass<E>
) {
    /**
     * Obtains an instance of the extension from the given DSL parent object.
     *
     * If the extension is already [available][ExtensionContainer.findByName] by its [name],
     * it is returned.
     *
     * Otherwise, a new extension is [created][createIn], and its instance is returned.
     * 
     * @return the newly created extension, or the one that already exists.
     */
    public fun findOrCreateIn(parent: ExtensionAware): E {
        val container = parent.extensions
        @Suppress("UNCHECKED_CAST") // The type is ensured by the creation code below.
        val existing: E? = container.findByName(name) as E?
        val ext = existing ?: createIn(container)
        return ext
    }

    /**
     * Creates an extension in the given [container] using the [name] and the [extensionClass].
     *
     * The default implementation uses the [ExtensionContainer.create] method which accepts
     * the name and the Java counterpart of the [extensionClass].
     *
     * Overriding classes may use other methods offered by the [ExtensionContainer] interface
     * to tailor the extension creation for the needs of the served plugin.
     */
    protected open fun createIn(container: ExtensionContainer): E {
        return container.create(name, extensionClass.java)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DslSpec<*>) return false

        if (name != other.name) return false
        if (extensionClass != other.extensionClass) return false

        return true
    }

    override fun hashCode(): Int {
        var result = name.hashCode()
        result = 31 * result + extensionClass.hashCode()
        return result
    }

    /**
     * Obtains diagnostic representation of the DSL specification.
     */
    override fun toString(): String =
        "$simpleClassName(name='$name', extensionClass=$extensionClass)"
}
