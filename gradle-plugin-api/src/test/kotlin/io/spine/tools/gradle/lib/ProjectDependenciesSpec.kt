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

package io.spine.tools.gradle.lib

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.spine.tools.gradle.project.sourceSets
import io.spine.tools.meta.MavenArtifact
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.artifacts.ExternalDependency
import org.gradle.api.artifacts.ModuleDependency
import org.gradle.api.artifacts.MutableVersionConstraint
import org.gradle.api.artifacts.VersionConstraint
import org.gradle.api.internal.project.ProjectInternal
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.NullAndEmptySource
import org.junit.jupiter.params.provider.ValueSource

@DisplayName("Extensions of `Project` for adding dependencies should")
internal class ProjectDependenciesSpec {

    private lateinit var project: Project

    @BeforeEach
    fun createProject() {
        project = ProjectBuilder.builder().build()
        project.pluginManager.apply("java-library")
    }

    @Test
    fun `add an undeclared dependency with the version of the artifact`() {
        declare("implementation", "com.example:another:1.0.0")
        declare("implementation", "org.example:lib:1.0.0")
        project.addDependencyIfMissing(artifact, "implementation")
        dependenciesOf("implementation") shouldContain "$MODULE:$OWN"
    }

    @Test
    fun `add the dependency once`() {
        repeat(2) {
            project.addDependencyIfMissing(artifact, "implementation")
        }
        dependenciesOf("implementation") shouldContainExactly listOf("$MODULE:$OWN")
    }

    @Test
    fun `add the dependency from an action nested in 'afterEvaluate'`() {
        project.afterEvaluate {
            it.afterEvaluate { evaluated ->
                evaluated.addDependencyIfMissing(artifact, "implementation")
            }
        }
        declare("compileOnly", "$MODULE:1.0.0")
        (project as ProjectInternal).evaluate()
        dependenciesOf("implementation") shouldContainExactly listOf("$MODULE:1.0.0")
    }

    @Test
    fun `work without source sets`() {
        val plain = ProjectBuilder.builder().build()
        plain.configurations.create("custom")
        plain.addDependencyIfMissing(artifact, "custom")
        plain.findDeclaredVersion(artifact.module, "custom") shouldBe OWN
    }

    @Nested inner class
    `not add the dependency` {

        @ParameterizedTest
        @ValueSource(strings = ["implementation", "api"])
        fun `declared in the target configuration or in the one it extends`(declaredIn: String) {
            declare(declaredIn, "$MODULE:1.0.0")
            project.addDependencyIfMissing(artifact, "implementation")
            dependenciesOf("implementation", "api") shouldContainExactly listOf("$MODULE:1.0.0")
        }

        @Test
        fun `declared without a version`() {
            declare("implementation", MODULE)
            project.addDependencyIfMissing(artifact, "implementation")
            dependenciesOf("implementation") shouldContainExactly listOf("$MODULE:null")
        }

        @ParameterizedTest
        @ValueSource(strings = ["implementation", "api"])
        fun `declared where it is available`(declaredIn: String) {
            declare(declaredIn, "$MODULE:1.0.0")
            project.addDependencyIfMissing(artifact, "api", availableIn = "implementation")
            dependenciesOf("implementation", "api") shouldContainExactly listOf("$MODULE:1.0.0")
        }

        @Test
        fun `declared in the target, if the target is not a part of 'availableIn'`() {
            // With a version, a repeated declaration would be the same, and Gradle would ignore it.
            declare("implementation", MODULE)
            project.addDependencyIfMissing(artifact, "implementation", availableIn = "api")
            dependenciesOf("implementation", "api") shouldContainExactly listOf("$MODULE:null")
        }

        @Test
        fun `which is a project of the same build`() {
            project.dependencies.add("implementation", createSiblingProject())
            project.addDependencyIfMissing(artifact, "implementation")
            dependenciesOf("implementation") shouldContainExactly listOf("$MODULE:unspecified")
        }

        @Test
        fun `declared with the extension of the artifact`() {
            declare("implementation", "$MODULE:1.0.0@jar")
            project.addDependencyIfMissing(artifact, "implementation")
            dependenciesOf("implementation") shouldContainExactly listOf("$MODULE:1.0.0")
        }

        @Test
        fun `declared with its own capability`() {
            val dependency = project.dependencies.create("$MODULE:1.0.0") as ModuleDependency
            dependency.capabilities { it.requireCapability(MODULE) }
            project.dependencies.add("implementation", dependency)
            project.addDependencyIfMissing(artifact, "implementation")
            dependenciesOf("implementation") shouldContainExactly listOf("$MODULE:1.0.0")
        }

        @Test
        fun `declared with its own capability and another one`() {
            val dependency = project.dependencies.create("$MODULE:1.0.0") as ModuleDependency
            dependency.capabilities { it.requireCapabilities(MODULE, "$MODULE-extras") }
            project.dependencies.add("implementation", dependency)
            project.addDependencyIfMissing(artifact, "implementation")
            dependenciesOf("implementation") shouldContainExactly listOf("$MODULE:1.0.0")
        }

        @ParameterizedTest
        @NullAndEmptySource
        fun `declared with both its JAR and an artifact with a classifier`(jarClassifier: String?) {
            val dependency = project.dependencies.create("$MODULE:1.0.0") as ModuleDependency
            listOf(jarClassifier, "sources").forEach { classifier ->
                dependency.artifact {
                    it.name = artifact.name
                    it.type = "jar"
                    it.classifier = classifier
                }
            }
            project.dependencies.add("implementation", dependency)
            project.addDependencyIfMissing(artifact, "implementation")
            dependenciesOf("implementation") shouldContainExactly listOf("$MODULE:1.0.0")
        }
    }

    @Nested inner class
    `use the version declared` {

        @ParameterizedTest
        @ValueSource(
            strings = ["compileOnly", "compileOnlyApi", "runtimeOnly", "testImplementation"]
        )
        fun `in another configuration`(declaredIn: String) {
            declare(declaredIn, "$MODULE:1.0.0")
            project.addDependencyIfMissing(artifact, "implementation")
            dependenciesOf("implementation") shouldContainExactly listOf("$MODULE:1.0.0")
        }

        /**
         * The name of the additional source set goes before both `main` and `test`
         * in alphabetical order.
         */
        @ParameterizedTest
        @CsvSource(
            "implementation, compileOnly",
            "api, runtimeOnly",
            "testImplementation, testCompileOnly"
        )
        fun `in the source set of the target configuration`(target: String, declaredIn: String) {
            project.sourceSets.create("additional")
            declare("additionalImplementation", "$MODULE:1.0.0")
            declare(declaredIn, "$MODULE:2.0.0")
            project.addDependencyIfMissing(artifact, target)
            dependenciesOf(target) shouldContainExactly listOf("$MODULE:2.0.0")
        }

        @Test
        fun `in the first of other source sets in the order of names`() {
            project.sourceSets.create("zeta")
            project.sourceSets.create("beta")
            declare("zetaImplementation", "$MODULE:1.0.0")
            declare("betaImplementation", "$MODULE:2.0.0")
            project.addDependencyIfMissing(artifact, "implementation")
            dependenciesOf("implementation") shouldContainExactly listOf("$MODULE:2.0.0")
        }

        @Test
        fun `after a declaration without a version`() {
            declare("compileOnly", MODULE)
            declare("testImplementation", "$MODULE:1.0.0")
            project.addDependencyIfMissing(artifact, "implementation")
            dependenciesOf("implementation") shouldContainExactly listOf("$MODULE:1.0.0")
        }
    }

    @Nested inner class
    `keep the declared` {

        @Test
        fun `strict version with preferred and rejected ones`() {
            val constraint = constraintCopiedFrom {
                it.strictly("[1.0, 2.0[")
                it.prefer("1.5.0")
                it.reject("1.6.0", "1.7.0")
            }
            constraint.strictVersion shouldBe "[1.0, 2.0["
            constraint.preferredVersion shouldBe "1.5.0"
            constraint.rejectedVersions shouldContainExactlyInAnyOrder listOf("1.6.0", "1.7.0")
        }

        @Test
        fun `required version with rejected ones`() {
            val constraint = constraintCopiedFrom {
                it.require("1.5.0")
                it.reject("1.6.0", "1.7.0")
            }
            constraint.requiredVersion shouldBe "1.5.0"
            constraint.strictVersion shouldBe ""
            constraint.rejectedVersions shouldContainExactlyInAnyOrder listOf("1.6.0", "1.7.0")
        }

        @Test
        fun `preferred version, if it is the only one`() {
            val constraint = constraintCopiedFrom { it.prefer("1.5.0") }
            constraint.preferredVersion shouldBe "1.5.0"
            constraint.requiredVersion shouldBe ""
            constraint.strictVersion shouldBe ""
        }

        private fun constraintCopiedFrom(
            version: Action<MutableVersionConstraint>
        ): VersionConstraint {
            val declared = project.dependencies.create(MODULE) as ExternalDependency
            declared.version(version)
            project.dependencies.add("compileOnly", declared)
            project.addDependencyIfMissing(artifact, "implementation")
            return project.configurations.getByName("implementation")
                .dependencies
                .filterIsInstance<ExternalDependency>()
                .single()
                .versionConstraint
        }
    }

    @Nested inner class
    `not take for a declaration of the module` {

        @ParameterizedTest
        @ValueSource(strings = ["implementation", "compileOnly"])
        fun `a platform`(declaredIn: String) {
            project.dependencies.run {
                add(declaredIn, platform("$MODULE:1.0.0"))
                add(declaredIn, enforcedPlatform("$MODULE:1.0.0"))
            }
            shouldAddWithOwnVersion()
        }

        @ParameterizedTest
        @ValueSource(strings = ["implementation", "compileOnly"])
        fun `an artifact with a classifier`(declaredIn: String) {
            declare(declaredIn, "$MODULE:1.0.0:sources")
            shouldAddWithOwnVersion()
        }

        @ParameterizedTest
        @ValueSource(strings = ["implementation", "compileOnly"])
        fun `its test fixtures`(declaredIn: String) {
            project.dependencies.run {
                add(declaredIn, testFixtures("$MODULE:1.0.0"))
            }
            shouldAddWithOwnVersion()
        }

        @ParameterizedTest
        @CsvSource(
            "implementation, com.example:lib-extras",
            "compileOnly, com.example:lib-extras",
            "implementation, org.example:lib"
        )
        fun `another capability`(declaredIn: String, capability: String) {
            val dependency = project.dependencies.create("$MODULE:1.0.0") as ModuleDependency
            dependency.capabilities { it.requireCapability(capability) }
            project.dependencies.add(declaredIn, dependency)
            shouldAddWithOwnVersion()
        }

        @Test
        fun `a constraint`() {
            project.dependencies.constraints.add("implementation", "$MODULE:1.0.0")
            shouldAddWithOwnVersion()
        }

        private fun shouldAddWithOwnVersion() {
            project.addDependencyIfMissing(artifact, "implementation")
            dependenciesOf("implementation") shouldContain "$MODULE:$OWN"
        }
    }

    @Nested inner class
    `not use the version of` {

        @Test
        fun `a declaration without a version`() {
            declare("testImplementation", MODULE)
            project.addDependencyIfMissing(artifact, "implementation")
            dependenciesOf("implementation") shouldContainExactly listOf("$MODULE:$OWN")
        }

        @Test
        fun `a project of the same build`() {
            val siblingProject = createSiblingProject()
            siblingProject.version = "1.0.0"
            project.dependencies.add("compileOnly", siblingProject)
            project.addDependencyIfMissing(artifact, "implementation")
            dependenciesOf("implementation") shouldContainExactly listOf("$MODULE:$OWN")
        }

        @Test
        fun `a project of the same build, if another configuration declares a published one`() {
            project.dependencies.add("compileOnly", createSiblingProject())
            declare("testImplementation", "$MODULE:1.0.0")
            project.addDependencyIfMissing(artifact, "implementation")
            dependenciesOf("implementation") shouldContainExactly listOf("$MODULE:1.0.0")
        }

        @ParameterizedTest
        @ValueSource(strings = ["ksp", "annotationProcessor"])
        fun `a build tool`(tool: String) {
            project.configurations.maybeCreate(tool)
            declare(tool, "$MODULE:1.0.0")
            project.addDependencyIfMissing(artifact, "implementation")
            dependenciesOf("implementation") shouldContainExactly listOf("$MODULE:$OWN")
        }
    }

    @Nested inner class
    `fail, naming the configuration and the project, if there is no` {

        private val plain = ProjectBuilder.builder().withName("plain").build()

        @Test
        fun `target configuration`() {
            val error = shouldThrow<IllegalStateException> {
                plain.addDependencyIfMissing(artifact, "implementation")
            }
            error.message shouldContain "`implementation`"
            error.message shouldContain "`${plain.path}`"
        }

        @Test
        fun `configuration in which the dependency may be available`() {
            plain.configurations.create("custom")
            val error = shouldThrow<IllegalStateException> {
                plain.addDependencyIfMissing(artifact, "custom", availableIn = "api")
            }
            error.message shouldContain "`api`"
            plain.configurations.getByName("custom").dependencies.shouldBeEmpty()
        }

        @Test
        fun `configuration to search for a version`() {
            shouldThrow<IllegalStateException> {
                plain.findDeclaredVersion(artifact.module, "implementation")
            }
        }
    }

    @Nested inner class
    `find the declared version` {

        @Test
        fun `in the given configuration first`() {
            declare("compileOnly", "$MODULE:1.0.0")
            declare("implementation", "$MODULE:2.0.0")
            findVersion("implementation") shouldBe "2.0.0"
        }

        @Test
        fun `in another configuration`() {
            declare("compileOnly", "$MODULE:1.0.0")
            findVersion("testImplementation") shouldBe "1.0.0"
        }

        @Test
        fun `or return 'null' if there is no declaration with a version`() {
            findVersion("implementation") shouldBe null
            declare("implementation", MODULE)
            findVersion("implementation") shouldBe null
        }

        private fun findVersion(configuration: String): String? =
            project.findDeclaredVersion(artifact.module, configuration)
    }

    private fun declare(configuration: String, notation: String) {
        project.dependencies.add(configuration, notation)
    }

    /**
     * Creates a subproject with the group and the name of the [artifact].
     */
    private fun createSiblingProject(): Project =
        ProjectBuilder.builder()
            .withParent(project)
            .withName(artifact.name)
            .build()
            .also { it.group = artifact.group }

    /**
     * Obtains the Maven coordinates of the dependencies declared directly in
     * the given [configurations].
     */
    private fun dependenciesOf(vararg configurations: String): List<String> =
        configurations
            .flatMap { project.configurations.getByName(it).dependencies }
            .map { "${it.group}:${it.name}:${it.version}" }
}

private const val MODULE = "com.example:lib"

/**
 * The version of the [artifact], used if the project does not declare one.
 */
private const val OWN = "3.0.0"

private val artifact = MavenArtifact.withCoordinates("$MODULE:$OWN")
