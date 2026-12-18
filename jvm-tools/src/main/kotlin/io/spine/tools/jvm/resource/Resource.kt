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

import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.io.Reader
import java.net.URL
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets
import java.util.*

/**
 * A resource file in the classpath.
 *
 * @see file
 */
public class Resource private constructor(
    path: String,
    classLoader: ClassLoader
) : ResourceObject(path, classLoader) {

    /**
     * Obtains all the resource files by this path.
     *
     * The order in which the URLs are obtained is not defined.
     * If there are no such files, throws an `IllegalStateException`.
     *
     * @return the URLs to the resolved resource files
     */
    public fun locateAll(): MutableList<URL> {
        val resources = resourceEnumeration()
        val result = Collections.list(resources)
        if (result.isEmpty()) {
            throw cannotFind()
        }
        return result
    }

    private fun resourceEnumeration(): Enumeration<URL> {
        try {
            val resources = resources()
            return resources
        } catch (e: IOException) {
            throw IllegalStateException(e)
        }
    }

    /**
     * Obtains a new [InputStream] to the resource.
     *
     * The caller is responsible for closing the stream and handling I/O errors.
     * Throws an `IllegalStateException` if the resource cannot be resolved.
     *
     * @return new [InputStream]
     */
    public fun open(): InputStream {
        val resource = locate()
        try {
            return resource.openStream()
        } catch (e: IOException) {
            throw IllegalStateException(e)
        }
    }

    /**
     * Reads this resource as text.
     *
     *
     * Behaves similarly to [.open] but works with a character stream,
     * not with a byte stream.
     */
    private fun openAsText(charset: Charset): Reader {
        return InputStreamReader(open(), charset)
    }

    /**
     * Reads this resource as UTF-8 text.
     *
     *
     * Behaves similarly to [.open] but works with a character stream,
     * not with a byte stream.
     *
     * @see .openAsText
     */
    public fun openAsText(): Reader {
        return openAsText(StandardCharsets.UTF_8)
    }

    /**
     * Loads the whole resource file as a UTF-8 text file.
     *
     * @return the content of the resource file
     * @throws IllegalStateException
     * on a failure of opening the file, e.g., if the file does not exist
     */
    public fun read(): String {
        val stream = openAsText()
        val result = stream.readText()
        return result
    }

    override fun hashCode(): Int {
        return path.hashCode()
    }

    override fun equals(other: Any?): Boolean {
        return (other is Resource) && super.equals(other)
    }

    public companion object {

        /**
         * Creates a new reference to a resource at the context of the given class loader.
         *
         * @param path The path to the resource file.
         * @param classLoader The class loader relative to which the resource is referenced.
         */
        public fun file(path: String, classLoader: ClassLoader): Resource {
            require(path.isNotBlank()) {
                "The path to the resource file cannot be blank. Encountered: `$path`."
            }
            return Resource(path, classLoader)
        }
    }
}
