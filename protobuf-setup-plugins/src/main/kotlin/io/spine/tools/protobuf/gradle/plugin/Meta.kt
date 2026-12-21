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

package io.spine.tools.protobuf.gradle.plugin

import io.spine.annotation.VisibleForTesting
import io.spine.tools.meta.LazyDependency
import io.spine.tools.meta.LazyMeta
import io.spine.tools.meta.Module

/**
 * A reference to the `artifactMeta` resource of this module.
 *
 * See `build.gradle.kts` for details.
 */
internal object Meta : LazyMeta(Module("io.spine.tools", "protobuf-setup-plugins"))

/**
 * A base class for Protobuf dependencies.
 */
internal abstract class ProtobufDependency {

    /**
     * The name of the Maven group to which all Protobuf dependencies belong.
     */
    val group = "com.google.protobuf"
}

/**
 * The dependency on Protobuf Gradle Plugin.
 */
internal object ProtobufGradlePlugin : ProtobufDependency() {

    /**
     * The ID of the plugin.
     */
    const val id: String = "com.google.protobuf"

    /**
     * This module is used when setting the version of the plugin in tests.
     */
    private val module = Module(group, "protobuf-gradle-plugin")
    val dependency: LazyDependency = LazyDependency(Meta, module)

    /**
     * The version of the plugin.
     */
    val version: String = dependency.artifact.version
}

/**
 * The dependency on the Protobuf compiler.
 */
internal object ProtobufProtoc : ProtobufDependency() {

    val module = Module(group, "protoc")
    val dependency: LazyDependency = LazyDependency(Meta, module)
}

/**
 * The dependency on the Protobuf Java runtime which we use in tests.
 */
@VisibleForTesting
internal object ProtobufJava : ProtobufDependency() {
    val artefact: String
        get() = "$group:protobuf-java:${ProtobufProtoc.dependency.artifact.version}"
}
