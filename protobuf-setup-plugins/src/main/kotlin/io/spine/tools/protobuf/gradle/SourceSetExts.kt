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

package io.spine.tools.protobuf.gradle

import io.spine.tools.protobuf.gradle.ProtobufDependencies.sourceSetExtensionName
import org.gradle.api.file.SourceDirectorySet
import org.gradle.api.tasks.SourceSet

/**
 * Tells if this [SourceSet] contains `.proto` files.
 *
 * @return true if there is [protoDirectorySet] available in this source set, _and_ the set has
 *         at least one file. Otherwise, false.
 */
public fun SourceSet.containsProtoFiles(): Boolean {
    val protoDirectorySet = findProtoDirectorySet()
        ?: return false // no `proto` extension at all.
    val isEmpty = protoDirectorySet.files.isEmpty()
    return !isEmpty
}

/**
 * Obtains a [SourceDirectorySet] containing `.proto` files in this [SourceSet].
 *
 * @return the directory set or `null`, if there is no `proto` extension added to this `SourceSet`
 *         by the Protobuf Gradle Plugin.
 * @see ProtobufDependencies.sourceSetExtensionName
 */
public fun SourceSet.findProtoDirectorySet(): SourceDirectorySet? =
    extensions.findByName(sourceSetExtensionName) as? SourceDirectorySet
