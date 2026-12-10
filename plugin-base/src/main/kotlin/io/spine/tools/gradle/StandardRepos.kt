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
 * the exception that this method is available at runtime: to the Gradle plugins
 * of Spine SDK, which add these repositories to the projects of their users
 * (see `RootPlugin`), and to the test projects of the modules.
 *
 * Note that not all the Maven repositories may be added to
 * the test projects, but only those that are required for tests.
 * We are not trying to keep these repositories in perfect synchrony with
 * the ones defined in build scripts.
 *
 * The repositories are added in this order:
 *
 *  1. Maven Local, which serves the artifacts built on this machine.
 *  2. The Spine Artifact Registry, releases and snapshots, which is asked for
 *     the `io.spine` modules only.
 *  3. Maven Central, which is never asked for the `io.spine` modules.
 *
 * Spine modules are not published to Maven Central, so asking it for them only adds
 * requests. Those requests are not harmless: Maven Central blocks the network addresses
 * that send it the most requests, and Gradle fails a resolution on an error from any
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
