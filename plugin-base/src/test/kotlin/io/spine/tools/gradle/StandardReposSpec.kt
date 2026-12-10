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

package io.spine.tools.gradle

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import java.io.File
import java.net.URI
import org.gradle.api.Project
import org.gradle.api.artifacts.ArtifactRepositoryContainer.DEFAULT_MAVEN_CENTRAL_REPO_NAME
import org.gradle.api.artifacts.ArtifactRepositoryContainer.DEFAULT_MAVEN_LOCAL_REPO_NAME
import org.gradle.api.artifacts.repositories.MavenArtifactRepository
import org.gradle.api.artifacts.result.ResolvedDependencyResult
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`StandardRepos` should")
internal class StandardReposSpec {

    /**
     * The directory holding the local repositories of a test.
     *
     * The project is not created here: `ProjectBuilder` keeps files of its Gradle user
     * home, which it places in the project directory, open until the JVM exits. Windows
     * does not delete open files, so JUnit could not delete this directory.
     */
    @TempDir
    private lateinit var tempDir: File

    private lateinit var project: Project

    @BeforeEach
    fun applyStandardRepositories() {
        project = ProjectBuilder.builder().build()
        project.repositories.applyStandard()
    }

    @Test
    fun `add Maven Local, the Spine Artifact Registry, and Maven Central, in this order`() {
        val repositories = project.repositories.withType(MavenArtifactRepository::class.java)
        repositories.map { it.kind() } shouldContainExactly listOf(
            LOCAL,
            RELEASES,
            SNAPSHOTS,
            CENTRAL
        )
    }

    @Test
    fun `resolve Spine modules from the releases of the Spine Artifact Registry`() {
        servedByLocalDirectories()
        publish(SPINE_MODULE, to = RELEASES)

        resolves(SPINE_MODULE) shouldBe true
    }

    @Test
    fun `resolve Spine modules from the snapshots of the Spine Artifact Registry`() {
        servedByLocalDirectories()
        publish(SPINE_MODULE, to = SNAPSHOTS)

        resolves(SPINE_MODULE) shouldBe true
    }

    @Test
    fun `not ask Maven Central for Spine modules`() {
        servedByLocalDirectories()
        publish(SPINE_MODULE, to = CENTRAL)

        resolves(SPINE_MODULE) shouldBe false
    }

    @Test
    fun `resolve other modules from Maven Central`() {
        servedByLocalDirectories()
        publish(OTHER_MODULE, to = CENTRAL)

        resolves(OTHER_MODULE) shouldBe true
    }

    @Test
    fun `not ask the Spine Artifact Registry for other modules`() {
        servedByLocalDirectories()
        publish(OTHER_MODULE, to = RELEASES)
        publish(OTHER_MODULE, to = SNAPSHOTS)

        resolves(OTHER_MODULE) shouldBe false
    }

    /**
     * Points each of the standard repositories at a directory of its own,
     * keeping its content filter, so that the tests resolve modules without
     * the network and can observe which repository a module is looked up in.
     */
    private fun servedByLocalDirectories() {
        project.repositories.withType(MavenArtifactRepository::class.java).forEach {
            it.url = repositoryDir(it.kind()).toURI()
        }
    }

    private fun repositoryDir(kind: String): File = tempDir.resolve("repositories/$kind")

    /**
     * Writes the POM of the module with the given [coordinates] into the repository
     * of the given kind.
     */
    private fun publish(coordinates: String, to: String) {
        val (group, artifact, version) = coordinates.split(':')
        val pom = repositoryDir(to)
            .resolve("${group.replace('.', '/')}/$artifact/$version/$artifact-$version.pom")
        pom.parentFile.mkdirs()
        pom.writeText(
            """
            <project>
                <modelVersion>4.0.0</modelVersion>
                <groupId>$group</groupId>
                <artifactId>$artifact</artifactId>
                <version>$version</version>
                <packaging>pom</packaging>
            </project>
            """.trimIndent()
        )
    }

    private fun resolves(coordinates: String): Boolean {
        val configuration = project.configurations.detachedConfiguration(
            project.dependencies.create(coordinates)
        )
        return configuration.incoming.resolutionResult.allDependencies
            .all { it is ResolvedDependencyResult }
    }

    private companion object {
        const val LOCAL = "local"
        const val RELEASES = "releases"
        const val SNAPSHOTS = "snapshots"
        const val CENTRAL = "central"

        const val SPINE_MODULE = "io.spine.tools:probe:1.0.0"
        const val OTHER_MODULE = "org.example:probe:1.0.0"

        const val REGISTRY = "https://europe-maven.pkg.dev/spine-event-engine"

        /**
         * Returns the kind of the standard repository this is.
         */
        fun MavenArtifactRepository.kind(): String = when {
            name == DEFAULT_MAVEN_LOCAL_REPO_NAME -> LOCAL
            name == DEFAULT_MAVEN_CENTRAL_REPO_NAME -> CENTRAL
            url == URI("$REGISTRY/releases") -> RELEASES
            url == URI("$REGISTRY/snapshots") -> SNAPSHOTS
            else -> error("Unexpected repository `$name` at `$url`.")
        }
    }
}
