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

package io.spine.tools.jvm.resource

import java.net.URL
import java.util.*

/**
 * Abstract base for objects stored in program resources.
 *
 *
 * Such a resource is represented by a string path relative to the `"resources"` directory
 * of a project, and is loaded by a specified [ClassLoader] on runtime.
 */
public abstract class ResourceObject internal constructor(
    protected val path: String,
    protected val classLoader: ClassLoader
) {

    private fun findUrl(): URL? {
        val url = classLoader.getResource(path)
        return url
    }

    /**
     * Checks if the resource with such a name exists in the classpath.
     *
     * @return `true` if the resource is present, `false` otherwise.
     */
    public fun exists(): Boolean {
        val resource = findUrl()
        return resource != null
    }

    /**
     * Obtains a [URL] of the resolved resource.
     *
     * If the resource cannot be resolved (i.e., the file does not exist),
     * throws an `IllegalStateException`.
     *
     * @return the resource URL
     */
    public fun locate(): URL {
        val url: URL? = findUrl()
        if (url == null) {
            throw cannotFind()
        }
        return url
    }

    /** Obtains the resource path of this resource object as passed on creation.  */
    public fun path(): String = path

    /**
     * Crate an exception stating that the resource cannot be found.
     */
    public fun cannotFind(): IllegalStateException {
        return IllegalStateException("Unable to find `$this`.")
    }

    /**
     * Enumerates all resources with the given path.
     */
    public fun resources(): Enumeration<URL> {
        return classLoader.getResources(path)
    }

    override fun hashCode(): Int {
        return path.hashCode()
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is ResourceObject) {
            return false
        }
        return path == other.path
    }

    override fun toString(): String =
        "`$path` via `ClassLoader` `$classLoader`"
}
