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

package io.spine.tools.gradle.root

import org.gradle.api.Project
import org.gradle.api.file.Directory
import org.gradle.kotlin.dsl.findByType
import org.gradle.kotlin.dsl.getByType

/**
 * Tells if the project already has the [spine][RootExtension] extension.
 *
 * @returns `true` if the project already has the [extension][RootExtension] applied,
 *  `false` otherwise.
 * @see rootExtension
 */
public val Project.hasRootExtension: Boolean
    get() = extensions.findByType<RootExtension>() != null

/**
 * Obtains the instance of the [spine][RootExtension] extension of the project.
 *
 * @throws org.gradle.api.UnknownDomainObjectException if the extension is not found.
 * @see hasRootExtension
 */
public val Project.rootExtension: RootExtension
    get() = extensions.getByType<RootExtension>()

/**
 * Obtains the root working directory which serves all Spine project plugins.
 *
 * It is expected that plugins would create subdirectories under the root using their IDs.
 *
 * Conventionally, the path to this directory is `$projectDir/build/spine`.
 */
public val Project.rootWorkingDir: Directory
    get() = layout.buildDirectory.dir(RootExtension.NAME).get()
