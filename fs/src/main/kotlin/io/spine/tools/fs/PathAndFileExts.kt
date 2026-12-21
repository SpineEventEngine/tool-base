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

@file:JvmName("Paths")

package io.spine.tools.fs

import io.spine.io.Files2
import java.io.File
import java.nio.file.Path
import java.util.function.Supplier

/** Resolves an absolute file name obtained from the supplier. */
public fun Supplier<String>.toAbsoluteFile(): File = Files2.toAbsolute(get())

/** Adds relative name to this directory. */
public fun File.resolve(dir: DirectoryName): File = resolve(dir.value())

/** Adds relative directory to this directory. */
public operator fun File.div(dir: DirectoryName): File = resolve(dir)

/** Adds relative name to this directory. */
public fun Path.resolve(dir: DirectoryName): Path = resolve(dir.value())

/** Adds relative name to this directory. */
public operator fun Path.div(dir: DirectoryName): Path = resolve(dir)

/** Tells if this is a Protobuf source code file. */
public fun File.isProtoSource(): Boolean = extension == "proto"
