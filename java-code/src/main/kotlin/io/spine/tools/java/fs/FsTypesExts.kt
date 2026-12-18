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

@file:JvmName("JavaFiles")

package io.spine.tools.java.fs

import io.spine.code.java.PackageName
import io.spine.code.java.PackageName.delimiterChar
import io.spine.tools.fs.SourceCodeDirectory
import java.io.File
import java.nio.file.Path
import java.nio.file.Paths

/**
 * Converts this package name to a relative directory path.
 */
public fun PackageName.toDirectory(): Path {
    val packagePath: String = value().replace(delimiterChar(), File.separatorChar)
    val path = Paths.get(packagePath)
    return path
}

/**
 * Obtains the source file with the given name.
 */
public fun Path.resolve(file: FileName): SourceFile {
    val filePath: Path = resolve(file.value())
    return SourceFile.of(filePath)
}

/**
 * Obtains the source code file for the passed name.
 */
public fun SourceCodeDirectory.resolve(file: FileName): SourceFile = path().resolve(file)

/**
 * Obtains the source code path for the passed file.
 */
public fun SourceCodeDirectory.resolve(file: Path): Path = path().resolve(file)
