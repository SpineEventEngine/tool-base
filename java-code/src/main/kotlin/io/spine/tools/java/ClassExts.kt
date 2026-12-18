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

package io.spine.tools.java

import java.io.File
import java.net.URL
import java.net.URLClassLoader

/**
 * Obtains the URL of the [java.security.CodeSource] from where the class is loaded.
 */
private val Class<*>.codeSourceLocation: URL
    get() = protectionDomain.codeSource.location

/**
 * Obtains an instance of [URLClassLoader] for this class.
 */
public fun Class<*>.urlClassLoader(): URLClassLoader =
    URLClassLoader(arrayOf(codeSourceLocation), null)

/**
 * Obtains a JAR file or directory in which this Java class is placed.
 */
public fun Class<*>.classpathElement(): File = File(codeSourceLocation.file)
