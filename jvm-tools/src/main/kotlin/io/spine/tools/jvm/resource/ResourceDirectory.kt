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

import io.spine.tools.io.Copy
import java.net.URISyntaxException
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.io.path.exists

/**
 * A directory with resources in the classpath.
 *
 * @see get
 * @see Resource.file
 */
public class ResourceDirectory private constructor(
    path: String,
    classLoader: ClassLoader
) : ResourceObject(path, classLoader) {

    /**
     * Obtains the path to this directory under resources.
     */
    public fun toPath(): Path {
        val url = locate()
        try {
            val result = Paths.get(url.toURI())
            return result
        } catch (e: URISyntaxException) {
            throw IllegalStateException(e)
        }
    }

    /**
     * Copies the content of the directory to the target directory.
     *
     * @param target The path to an existing directory on the file system.
     * @see copyContentTo
     */
    public fun copyContentTo(target: Path) {
        checkTarget(target)
        copyContentTo(target) { path: Path -> true }
    }

    /**
     * Copies the content of the directory matching the condition to the target directory.
     *
     * @param matching The condition for accepting the copied content.
     * @param target The path to an existing directory on the file system.
     * @see copyContentTo
     */
    public fun copyContentTo(target: Path, matching: (Path) -> Boolean) {
        checkTarget(target)
        val from = toPath()
        Copy.copyContent(from, target, matching)
    }

    /**
     * Copies this directory to the target directory.
     *
     * @param target The path to an existing directory on the file system.
     * @see copyContentTo
     */
    public fun copyTo(target: Path) {
        checkTarget(target)
        copyTo(target) { path: Path -> true }
    }

    /**
     * Copies this directory and its content matching the condition to another directory.
     *
     * @param target
     * the path to existing directory on the file system
     * @see .copyContentTo
     * @see Copy.copyDir
     */
    public fun copyTo(target: Path, matching: (Path) -> Boolean) {
        checkTarget(target)
        val from = toPath()
        Copy.copyDir(from, target, matching)
    }


    public override fun hashCode(): Int {
        return path().hashCode()
    }

    public override fun equals(other: Any?): Boolean {
        return (other is ResourceDirectory) && super.equals(other)
    }

    public companion object {
        /**
         * Creates a new reference to a resource directory at the context of the given class loader.
         *
         * @param path
         * the path to the resource directory
         * @param classLoader
         * the class loader relative to which the resource directory is referenced
         */
        public fun get(path: String, classLoader: ClassLoader): ResourceDirectory {
            require(path.isNotBlank())
            return ResourceDirectory(path, classLoader)
        }

        private fun checkTarget(target: Path) {
            checkNotNull(target)
            require(target.exists()) {
                "The target directory does not exist: `$target`."
            }
        }
    }
}
