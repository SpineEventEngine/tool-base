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

import io.spine.tools.meta.Module
import org.gradle.api.artifacts.Configuration
import org.gradle.api.artifacts.ModuleDependency
import org.gradle.api.attributes.Category

/**
 * Obtains the dependencies on the library that is the given [module], declared in
 * this configuration and those it extends.
 *
 * Dependencies with the same group and name that do not bring the library itself are skipped.
 *
 * The name is compared first because reading the group of a dependency on a project
 * of the same build accesses that project.
 */
internal fun Configuration.declarationsOf(module: Module): Sequence<ModuleDependency> =
    allDependencies.asSequence()
        .filterIsInstance<ModuleDependency>()
        .filter { it.name == module.name && it.group == module.group }
        .filterNot { it.isPlatform() || it.isVariant() }

/**
 * Tells if this dependency imports a platform, which has only versions of other modules.
 */
private fun ModuleDependency.isPlatform(): Boolean {
    val category = attributes.getAttribute(Category.CATEGORY_ATTRIBUTE)?.name
    return category == Category.REGULAR_PLATFORM || category == Category.ENFORCED_PLATFORM
}

/**
 * Tells if this dependency is only on artifacts with classifiers or on other capabilities of
 * the module, such as its test fixtures, rather than on the library itself.
 *
 * A dependency that does not list artifacts or capabilities is on the library.
 */
private fun ModuleDependency.isVariant(): Boolean {
    val onlyClassifiers = artifacts.isNotEmpty() &&
            artifacts.none { it.classifier.isNullOrEmpty() }
    val onlyOtherCapabilities = requestedCapabilities.isNotEmpty() &&
            requestedCapabilities.none { it.group == group && it.name == name }
    return onlyClassifiers || onlyOtherCapabilities
}
