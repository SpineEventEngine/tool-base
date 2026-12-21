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

@file:JvmName("Projects")

package io.spine.tools.protobuf.gradle

import com.google.protobuf.gradle.ProtobufExtension
import io.spine.code.proto.FileDescriptors.DESC_EXTENSION
import io.spine.tools.code.SourceSetName
import io.spine.tools.fs.DescriptorsDir
import io.spine.tools.gradle.project.artifact
import io.spine.tools.gradle.project.sourceSet
import io.spine.tools.java.fs.DefaultJavaPaths
import io.spine.tools.meta.MavenArtifact
import io.spine.tools.protobuf.gradle.ProtobufDependencies.sourceSetExtensionName
import java.io.File
import java.nio.file.Path
import org.gradle.api.Project
import org.gradle.api.file.SourceDirectorySet
import org.gradle.api.tasks.SourceSet

/**
 * Obtains the extension of Protobuf Gradle Plugin in the given project.
 */
public val Project.protobufExtension: ProtobufExtension?
    get() = extensions.findByType(ProtobufExtension::class.java)

/**
 * Attempts to find a source directory set named `proto` in the given source set.
 *
 * @return the found instance or `null` if the source set does not contain Protobuf code.
 */
public fun Project.protoDirectorySet(ssn: SourceSetName): SourceDirectorySet? {
    val sourceSet: SourceSet = sourceSet(ssn)
    val found = sourceSet.extensions.findByName(sourceSetExtensionName)
            as SourceDirectorySet?
    return found
}

/**
 * Obtains the directory into which descriptor set files are generated during the build.
 */
private val Project.descriptorsDir: DescriptorsDir
    get() = DefaultJavaPaths.at(projectDir.toPath()).buildRoot().descriptors()

/**
 * Obtains the descriptor set file for the specified source set of this project.
 */
public fun Project.descriptorSetFile(ssn: SourceSetName): File {
    val theArtifact = artifact(ssn)
    val descriptorSetFile = theArtifact.descriptorSetFile()
    val dir = descriptorsDir.forSourceSet(ssn.value)
    val path = descriptorSetFile.under(dir)
    return path.toFile()
}

/**
 * Obtains a descriptor set file of this artifact.
 */
private fun MavenArtifact.descriptorSetFile(): File =
    File(fileSafeId() + DESC_EXTENSION)

/**
 * Obtains the path to this file resolved under the passed directory.
 */
private fun File.under(dir: Path): Path = dir.resolve(toString())
