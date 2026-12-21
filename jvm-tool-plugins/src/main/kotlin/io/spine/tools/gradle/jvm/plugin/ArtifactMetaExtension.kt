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

import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.Nested
import org.gradle.kotlin.dsl.property
import org.gradle.kotlin.dsl.setProperty

/**
 * An extension for configuring how artifact metadata is collected and written.
 *
 * Appears in a Gradle project as `artifactMeta`.
 */
public open class ArtifactMetaExtension(project: Project) {

    /**
     * Configuration exclusions specified via DSL.
     */
    @Nested
    public val excludeConfigurations: ExcludeConfigurations = ExcludeConfigurations(project)

    /**
     * A set of explicit Maven dependency notations to be added to the metadata.
     *
     * Each notation must be in the form "$group:$artifact:$version".
     */
    public val explicitDependencies: SetProperty<String> =
        project.objects.setProperty(String::class)

    /**
     * The artifact ID to use in the name of the written resource file and
     * for the coordinates of the module written into the file.
     *
     * If not specified, defaults to the `project.name`.
     */
    public val artifactId: Property<String> =
        project.objects.property(String::class).convention(project.name)

    /**
     * Configures [excludeConfigurations] via an action/closure.
     */
    public fun excludeConfigurations(action: Action<ExcludeConfigurations>) {
        action.execute(excludeConfigurations)
    }

    /**
     * Adds explicit Maven dependencies to be included into the artifact metadata.
     */
    public fun addDependencies(vararg notations: String) {
        explicitDependencies.addAll(*notations)
    }

    internal companion object {

        internal const val NAME = "artifactMeta"
    }
}

/**
 * Holder for configuration exclusion rules.
 */
public open class ExcludeConfigurations(project: Project) {

    /**
     * Names of configurations to be excluded exactly as named.
     */
    public val named: SetProperty<String> = project.objects.setProperty(String::class)

    /**
     * Substrings; any configuration whose name contains one of these substrings will be excluded.
     */
    public val containing: SetProperty<String> = project.objects.setProperty(String::class)

    /**
     * Adds exact configuration names to exclude.
     */
    public fun named(vararg names: String) {
        named.addAll(*names)
    }

    /**
     * Adds parts of names of configurations to be excluded.
     *
     * Any configuration whose name contains one of these will be excluded.
     */
    public fun containing(vararg parts: String) {
        containing.addAll(*parts)
    }

    /**
     * Clear all the exclusions; include all configurations.
     */
    public fun clear() {
        named.set(emptySet())
        containing.set(emptySet())
    }
}
