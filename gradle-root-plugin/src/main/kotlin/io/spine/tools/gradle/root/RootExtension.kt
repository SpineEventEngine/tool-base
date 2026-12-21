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

package io.spine.tools.gradle.root

import org.gradle.api.plugins.ExtensionAware

/**
 * The root extension added by [RootPlugin].
 *
 * This extension is used as a container for other extensions added by
 * Gradle plugins of Spine libraries for configuration of compilation and other features.
 *
 * ### API Note
 *
 * Even though Gradle automatically makes a class created after the abstract extension
 * class implement [ExtensionAware], we declare it explicitly to avoid the casts at
 * the use sites in our code.
 */
public abstract class RootExtension : ExtensionAware {

    public companion object {

        /**
         * The name of the project extension.
         *
         * This is the name that starts the `spine { }` configuration block
         * in a project to which [RootPlugin] is applied.
         */
        public const val NAME: String = "spine"
    }
}
