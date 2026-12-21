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

package io.spine.tools.meta

/**
 * Provides lazy loading of [ArtifactMeta] for a [Module].
 *
 * The metadata must be written into the resources of the module using
 * the Artifact Meta Gradle Plugin (ID: `io.spine.artifact-meta`).
 * Otherwise, accessing the [meta] property would result in an [IllegalStateException].
 *
 * @property module The module of the implementing class.
 * @property meta The lazily loaded metadata of the module to which the implementing class belongs.
 */
public abstract class LazyMeta(
    protected val module: Module,
) {
    /**
     * The meta-data of this artifact.
     */
    protected val meta: ArtifactMeta by lazy {
        ArtifactMeta.loadFromResource(module, this::class.java)
    }

    /**
     * Obtains the dependency of this artifact specified by the given [module]
     * as stored in the module [meta].
     *
     * The dependency must be previously written into the module resources using
     * the Artifact Meta (`io.spine.artifact-meta`) Gradle plugin.
     * @throws IllegalStateException if no dependency is found.
     */
    public fun dependency(module: Module): MavenArtifact {
        val found = meta.dependencies.find(module)
            ?: error("Unable to find the dependency `$module` in `$meta`.")
        return (found as? MavenArtifact)
            ?: error(
                "Dependency `$module` found in `$meta`, but is not a `MavenArtifact`: `$found`."
            )
    }
}

/**
 * A dependency stored in [meta] for the given [module].
 *
 * @property meta The metadata of the [module] lazily loaded from resources.
 * @property module The module of the dependency.
 * @property artifact The artifact with full coordinates of the dependency.
 */
public data class LazyDependency(
    private val meta: LazyMeta,
    private val module: Module
) {
    public val artifact: MavenArtifact by lazy { meta.dependency(module) }
}
