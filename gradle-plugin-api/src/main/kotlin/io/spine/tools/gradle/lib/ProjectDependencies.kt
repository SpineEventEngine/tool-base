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

import io.spine.tools.meta.MavenArtifact
import io.spine.tools.meta.Module
import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration
import org.gradle.api.artifacts.ExternalDependency
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.kotlin.dsl.findByType

/**
 * Runs the given [action], which adds the dependencies of a plugin to this project,
 * unless [DependencyOptions.addDependencies] is turned off in the [options] of the plugin.
 *
 * Call this function when the plugin is applied. The [action] runs after the project
 * is evaluated, when the values of the options and the dependencies declared in
 * the build script are known:
 *
 * ```kotlin
 * override fun apply(project: Project) {
 *     super.apply(project)
 *     val options = project.spineExtension<MyLibraryExtension>()
 *     project.addDependencies(options) {
 *         addDependencyIfMissing(MyLibrary.runtime, "implementation")
 *         if (options.useTestLib.get()) {
 *             addDependencyIfMissing(MyLibrary.testLib, "testImplementation")
 *         }
 *     }
 * }
 * ```
 *
 * ### Limitations
 *
 * Dependencies declared in an `afterEvaluate` block that runs later than
 * the [action] are not taken into account.
 *
 * Looking for the declared dependencies makes Gradle compute those declared lazily, for example,
 * via a `Provider` or in the `dependencies` block of a JVM test suite. They cannot be changed
 * after that, so an `afterEvaluate` block that adds a dependency to a test suite fails
 * if it runs later than the [action].
 *
 * @see addDependencyIfMissing
 */
public fun Project.addDependencies(options: DependencyOptions, action: Project.() -> Unit) {
    afterEvaluate { project ->
        if (options.addDependencies.get()) {
            project.action()
        }
    }
}

/**
 * Adds a dependency on the [artifact] to the [configuration], respecting the version
 * that this project declares.
 *
 * The function does the following:
 *
 *  1. If the dependency is declared in the [configuration], in the one named [availableIn],
 *     or in a configuration that one of them extends, does nothing.
 *     The declaration may have no version, for example, if a BOM provides it.
 *
 *  2. Otherwise, if the dependency is declared with a version for the compile or runtime
 *     classpath of a source set, adds it with the same version constraint, including the strict,
 *     preferred, and rejected versions. Other details of the declaration, such as exclusions,
 *     are not copied. If the versions differ, the source set of the [configuration] takes
 *     precedence, and then the others go in the order of their names. In each source set,
 *     the compile classpath goes before the runtime one.
 *     A declaration without a version is skipped, because the BOM that provides the version
 *     may be unavailable in the [configuration].
 *
 *  3. Otherwise, adds the dependency with the version of the [artifact].
 *
 * Call this function when the project is evaluated, for example, in the action passed to
 * [addDependencies]. Otherwise, it may miss the declarations in the build script.
 *
 * ### What is a declaration
 *
 * A declaration is a dependency on the module with the group and the name of the [artifact].
 * A project of the same build counts too, if its group is already set when this function
 * is called, for example, by the root project. The version of such a project is not used
 * in step 2 because it does not tell which published version to use.
 *
 * The following do not count as declarations:
 *  - A platform, a dependency constraint, or a transitive dependency.
 *  - A dependency only on artifacts with classifiers, or only on other capabilities of
 *    the module, such as its test fixtures.
 *  - A dependency in a configuration that serves the build tools, such as `ksp`,
 *    unless this function is given that configuration.
 *
 * @param artifact The artifact to depend on. Its classifier and extension are not used.
 * @param configuration The name of the configuration to which the dependency is added.
 * @param availableIn The name of the configuration that tells if the dependency is already
 *   available to the code. It differs from the [configuration] if the latter is extended.
 *   For example, a dependency to be added to `api` is also available to the code
 *   when it is declared in `implementation`.
 * @throws IllegalStateException if the project does not have one of the configurations.
 */
public fun Project.addDependencyIfMissing(
    artifact: MavenArtifact,
    configuration: String,
    availableIn: String = configuration
) {
    val module = artifact.module
    val target = existingConfiguration(configuration)
    val available = target.declarationsOf(module) +
            existingConfiguration(availableIn).declarationsOf(module)
    if (available.any()) {
        return
    }
    val declared = findVersionedDeclaration(module, target)
    val dependency = if (declared != null) {
        createDependency(module.identifier).also { it.copyVersionConstraint(declared) }
    } else {
        createDependency("$module:${artifact.version}")
    }
    target.dependencies.add(dependency)
}

/**
 * Finds the version of the [module] that this project declares.
 *
 * Looks in the given [configuration] and those it extends, and then in the classpaths of
 * the source sets in the same order as [addDependencyIfMissing] does. The same dependencies
 * count as declarations.
 *
 * Use this function if the version of one module depends on the version of another:
 *
 * ```kotlin
 * val version = findDeclaredVersion(MyLibrary.runtime.module, "implementation")
 *     ?: MyLibrary.extensions.version
 * addDependencyIfMissing(MyLibrary.extensions.copy(version = version), "implementation")
 * ```
 *
 * Call this function when the project is evaluated. Otherwise, it may miss
 * the declarations in the build script.
 *
 * @return the required or strict version of the first declaration that has a version,
 *   or the preferred one if there is no other. The version may be a range.
 *   Returns `null` if the project does not declare the module, declares it without a version,
 *   or declares only a project of the same build.
 * @throws IllegalStateException if the project does not have the [configuration].
 */
public fun Project.findDeclaredVersion(module: Module, configuration: String): String? =
    findVersionedDeclaration(module, existingConfiguration(configuration))?.version

private fun Project.existingConfiguration(name: String): Configuration =
    configurations.findByName(name) ?: error(
        "The configuration `$name` is not found in the project `$path`." +
                " Please apply the plugin that creates it, such as `java-library`" +
                " or a Kotlin plugin."
    )

/**
 * Finds the first declaration of the [module] with a version, starting with
 * the [target] configuration.
 *
 * Accepts only external dependencies because the version of a project of the same build
 * does not tell which published version to use.
 */
private fun Project.findVersionedDeclaration(
    module: Module,
    target: Configuration
): ExternalDependency? =
    (sequenceOf(target) + classpathsStartingFrom(target))
        .flatMap { it.declarationsOf(module) }
        .filterIsInstance<ExternalDependency>()
        .firstOrNull { !it.version.isNullOrEmpty() }

/**
 * Obtains the compile and runtime classpaths of the source sets of this project.
 *
 * The source set to which the [target] configuration belongs goes first.
 * The others go in the order of their names.
 */
private fun Project.classpathsStartingFrom(target: Configuration): Sequence<Configuration> {
    val sourceSets = extensions.findByType<SourceSetContainer>() ?: return emptySequence()
    return sourceSets
        .sortedWith(compareByDescending<SourceSet> { it.owns(target) }.thenBy { it.name })
        .asSequence()
        .flatMap {
            sequenceOf(it.compileClasspathConfigurationName, it.runtimeClasspathConfigurationName)
        }
        .map { configurations.getByName(it) }
}

/**
 * Tells if the [configuration] is one of those in which the dependencies of
 * this source set are declared.
 *
 * The classpaths do not tell this, because the classpath of the `test` source set
 * includes the dependencies of the `main` one.
 */
private fun SourceSet.owns(configuration: Configuration): Boolean =
    configuration.name in setOf(
        apiConfigurationName,
        implementationConfigurationName,
        compileOnlyApiConfigurationName,
        compileOnlyConfigurationName,
        runtimeOnlyConfigurationName
    )

private fun Project.createDependency(notation: String): ExternalDependency =
    dependencies.create(notation) as ExternalDependency

/**
 * Makes this dependency have the same version constraint as the [source].
 */
@Suppress("SpreadOperator") // Each call to `reject` replaces the versions rejected before.
private fun ExternalDependency.copyVersionConstraint(source: ExternalDependency) {
    val constraint = source.versionConstraint
    version { target ->
        // `reject` goes last because the other calls clear the rejected versions.
        if (constraint.strictVersion.isNotEmpty()) {
            target.strictly(constraint.strictVersion)
        } else {
            target.require(constraint.requiredVersion)
        }
        if (constraint.preferredVersion.isNotEmpty()) {
            target.prefer(constraint.preferredVersion)
        }
        target.reject(*constraint.rejectedVersions.toTypedArray())
    }
}
