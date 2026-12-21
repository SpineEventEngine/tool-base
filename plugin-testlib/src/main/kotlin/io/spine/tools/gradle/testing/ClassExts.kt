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

package io.spine.tools.gradle.testing

import java.io.File
import java.net.URL
import org.gradle.api.Plugin

/**
 * Obtains the directory or a JAR file containing the Gradle plugin
 * definition file for the given [pluginId].
 */
public fun Class<Plugin<*>>.resourceDir(pluginId: String): File {
    val pluginDescriptionUrl = classLoader.getResource(
        "META-INF/gradle-plugins/${pluginId}.properties"
    )!!
    // The below climbing up via `parentFile` ends in the directory containing `META-INF`.
    // This is what we need to pass to `GradleRunner.withPluginClasspath(...)` when
    // testing a plugin in a source set other than `main`.
    val pluginDir = File(pluginDescriptionUrl).parentFile.parentFile.parentFile
    return pluginDir
}

/**
 * Creates new [File] instance assuming that the given [url] refers to a file.
 */
private fun File(url: URL): File {
    val path = url.file.removeFileProtocolPrefix()
    return File(path)
}

/**
 * Removes the `file:/` and `file:\` prefixes in this string.
 *
 * The prefix is present in the results of [URL.getFile] method.
 * We need to remove the prefix when creating new [File] instance.
 */
private fun String.removeFileProtocolPrefix(): String {
    val protocol = "file:"
    return replace("$protocol/", "").replace("$protocol\\", "")
}
