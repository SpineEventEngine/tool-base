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

package io.spine.tools.psi

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.local.CoreLocalFileSystem
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiManager
import java.io.File
import java.nio.file.Path

/**
 * An abstract base for classes implementing file operations.
 *
 * @param F The type of the [PsiFile] objects implementing classed deal with.
 * @param project The project to which files belong.
 * @param suffix The extension of files managed by this file system, or
 *        an empty string if all kinds of files can be handled.
 *        The suffix should match the type `F` of `PsiFile` objects.
 *        For example, `PsiJavaFile` deals with `.java` files.
 */
public abstract class AbstractFileSystem<F: PsiFile>(
    protected val project: Project,
    suffix: String,
) {

    private val psiManager by lazy {
        PsiManager.getInstance(project)
    }

    private val localFileSystem by lazy {
        CoreLocalFileSystem()
    }

    /**
     * The extensions of files
     */
    public val suffix: String = suffix.ensurePrefix(".")

    /**
     * Locates the file on the local file system and creates
     * corresponding [PsiFile] instance cast to [F].
     *
     * @throws IllegalArgumentException
     *         — If the file has an extension other than ".java".
     *         — If the file does not exist.
     * @throws IllegalStateException
     *          — If [CoreLocalFileSystem] could not obtain [VirtualFile].
     *          — If [PsiManager] could not find the virtual file.
     */
    public fun load(file: File): F {
        if (suffix.isNotEmpty()) {
            require(file.toString().endsWith(suffix)) {
                "The file `$file` must have the `$suffix` extension."
            }
        }
        require(file.exists()) {
            "The file `$file` does not exist."
        }
        val found = localFileSystem.findFileByIoFile(file)
        check(found != null) {
            "Unable to locate the file `$file` in the local file system."
        }
        psiManager.findFile(found)?.let {
            @Suppress("UNCHECKED_CAST")
            return it as F
        }
        error("Unable to load the file `$file`.")
    }

    /**
     * Same as [load], but accepting [Path] instead of [File].
     */
    public fun load(file: Path): F = load(file.toFile())
}

private fun String.ensurePrefix(prefix: String): String {
    if (isEmpty() || startsWith(prefix)) {
        return this
    }
    return prefix + this
}
