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

package io.spine.tools.gradle.jvm.plugin

import io.spine.tools.meta.ArtifactMeta
import io.spine.tools.meta.Dependencies
import io.spine.tools.meta.MavenArtifact
import io.spine.tools.meta.Module
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

/**
 * A task that writes artifact [meta-data][ArtifactMeta] of a Gradle project to a file.
 *
 * The file is created as a resource file.
 */
@DisableCachingByDefault(because = "Dependencies or the artifact coordinates may change.")
public abstract class WriteArtifactMeta : DefaultTask() {

    /**
     * The task that writes dependencies to a file.
     */
    public companion object {

        /**
         * The name of the task added by the plugin.
         */
        public const val TASK_NAME: String = "writeArtifactMeta"
    }

    /**
     * The directory that hosts the generated file.
     */
    @get:OutputDirectory
    public abstract val outputDirectory: DirectoryProperty

    /**
     * The Maven group of the project being described.
     */
    @get:Input
    public abstract val artifactGroup: Property<String>

    /**
     * The artifact ID of the project being described.
     *
     * Defaults to the project name unless overridden via the
     * [`artifactMeta`][ArtifactMetaExtension] extension.
     */
    @get:Input
    public abstract val artifactId: Property<String>

    /**
     * The version of the project being described.
     */
    @get:Input
    public abstract val artifactVersion: Property<String>

    /**
     * Maven coordinates of the dependencies to be written into the metadata.
     *
     * These are collected from the project configurations and the explicitly
     * declared dependencies at configuration time by [ArtifactMetaPlugin], so
     * that the task action does not access the project during execution.
     */
    @get:Input
    public abstract val dependencyCoordinates: SetProperty<String>

    /**
     * Writes the metadata of the project to a file.
     */
    @TaskAction
    public fun writeFile() {
        outputDirectory.finalizeValue()

        val group = artifactGroup.get()
        val id = artifactId.get()
        val artifact = MavenArtifact(group, id, artifactVersion.get())

        val dependencies = collectDependencies()
        val artifactMeta = ArtifactMeta(artifact, dependencies)

        val outputDir = outputDirectory.get().asFile
        outputDir.mkdirs()

        val module = Module(group, id)
        val fileName = ArtifactMeta.resourcePath(module)
        val file = outputDir.resolve(fileName)

        artifactMeta.store(file)
    }

    /**
     * Rebuilds the collected dependencies from their [coordinates][dependencyCoordinates],
     * keeping one artifact per module and sorting the result.
     */
    private fun collectDependencies(): Dependencies {
        val artifacts = dependencyCoordinates.get()
            .map { MavenArtifact.withCoordinates(it) }

        // Deduplicate by module keeping the artifact with the highest sorting order.
        val deduplicated = artifacts
            .groupBy { it.module }
            .values
            .mapNotNull { perModule -> perModule.maxWithOrNull(mavenArtifactComparator) }
            .sortedWith(mavenArtifactComparator)
        return Dependencies(deduplicated)
    }
}

/**
 * Compares [MavenArtifact] by its attributes.
 *
 * Even though [MavenArtifact] is [Comparable] in the latest versions,
 * the transition to the newer code faces the older, non-`Comparable` class
 * in a build classpath.
 *
 * This comparator needs to be removed once CoreJvm Compiler migrates to
 * the build which uses CoreJvm Compiler based on the `Comparable` `MavenArtifact.
 */
private val mavenArtifactComparator: Comparator<MavenArtifact> =
    compareBy<MavenArtifact> { it.group }
        .thenBy { it.name }
        .thenBy { it.version }
        .thenBy { it.classifier }
        .thenBy { it.extension }
