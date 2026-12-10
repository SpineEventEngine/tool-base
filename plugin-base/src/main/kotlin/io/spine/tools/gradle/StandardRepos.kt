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

@file:JvmName("StandardRepos")

package io.spine.tools.gradle

import java.net.URI
import org.gradle.api.artifacts.dsl.RepositoryHandler
import org.gradle.api.artifacts.repositories.ArtifactRepository

/**
 * Adds the standard Maven repositories to the receiver [RepositoryHandler].
 *
 * This is analogous to the eponymous method in the build scripts with
 * the exception that this method is available at runtime, not only when
 * a build script is evaluated.
 *
 * The set is smaller than the one the build scripts declare: it holds only
 * the repositories that serve Spine SDK and its dependencies. It is not kept
 * in exact sync with the build scripts.
 *
 * The repositories are added in this order:
 *
 *  1. Maven Local, which serves the artifacts built on this machine.
 *  2. The releases and snapshots repositories of the Spine Artifact Registry,
 *     which are asked for the `io.spine` modules only.
 *  3. Maven Central, which is never asked for the `io.spine` modules.
 *
 * Spine modules are not published to Maven Central, so asking it for them is
 * wasted, and it is risky: Maven Central rate-limits the network addresses that
 * send it the most requests, and Gradle fails a resolution on an error from any
 * repository it asks, even if a later repository has the module.
 */
public fun RepositoryHandler.applyStandard() {
    mavenLocal()
    maven {
        it.url = URI("$REGISTRY_BASE_URL/releases")
        it.includeSpineOnly()
    }
    maven {
        it.url = URI("$REGISTRY_BASE_URL/snapshots")
        it.includeSpineOnly()
    }
    mavenCentral {
        it.excludeSpine()
    }
}

/**
 * The base URL of the Spine Artifact Registry.
 */
private const val REGISTRY_BASE_URL = "https://europe-maven.pkg.dev/spine-event-engine"

/**
 * The regular expression matching the groups of the Spine modules.
 */
private const val SPINE_GROUPS = "io\\.spine.*"

/**
 * Narrows down the search in this repository to the groups of the Spine modules.
 */
private fun ArtifactRepository.includeSpineOnly() {
    content {
        it.includeGroupByRegex(SPINE_GROUPS)
    }
}

/**
 * Excludes the groups of the Spine modules from the search in this repository.
 */
private fun ArtifactRepository.excludeSpine() {
    content {
        it.excludeGroupByRegex(SPINE_GROUPS)
    }
}
