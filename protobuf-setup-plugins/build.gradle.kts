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

import io.spine.dependency.lib.Kotlin
import io.spine.dependency.lib.Protobuf
import io.spine.dependency.local.Base
import io.spine.dependency.local.Logging
import io.spine.gradle.isSnapshot
import io.spine.gradle.publish.SpinePublishing
import io.spine.gradle.testing.enableTestKitCoverage
import org.gradle.plugin.devel.tasks.PluginUnderTestMetadata

plugins {
    module
    `plugin-publish`
    id("io.spine.artifact-meta")
}

// Credit coverage of the plugins executed in TestKit worker JVMs by the
// `*PluginSpec` tests. See `io.spine.gradle.testing.enableTestKitCoverage`.
enableTestKitCoverage()

val spinePublishing = rootProject.the<SpinePublishing>()

artifactMeta {
    artifactId.set(spinePublishing.artifactId(project))
    addDependencies(
        // Add `protoc` and Gradle Plugin as explicit dependencies as we use them
        // when configuring test projects.
        Protobuf.compiler,
        Protobuf.GradlePlugin.lib
    )
}

// As defined in `versions.gradle.kts`.
val versionToPublish = extra["versionToPublish"] as String

description = "Utilities for working with Protobuf projects under Gradle."

gradlePlugin {
    website.set("https://spine.io/")
    vcsUrl.set("https://github.com/SpineEventEngine/tool-base.git")
    plugins {
        val commonTags = listOf("protobuf")
        create("descriptorSetFilePlugin") {
            id = "io.spine.descriptor-set-file"
            implementationClass = "io.spine.tools.protobuf.gradle.plugin.DescriptorSetFilePlugin"
            displayName = "Descriptor Set File Plugin"
            description = "Configures `GenerateProtoTask`s to produce descriptor set files and load them as resources."
            tags.set(commonTags + listOf("descriptor", "resources"))
        }
        create("generatedSourcePlugin") {
            id = "io.spine.generated-sources"
            implementationClass = "io.spine.tools.protobuf.gradle.plugin.GeneratedSourcePlugin"
            displayName = "Generated Source Plugin"
            // The `$` is escaped: the description names the property, not the directory
            // of this module on the machine that builds it.
            description = "Redirects Protobuf compilation to `\$projectDir/generated`."
            tags.set(commonTags + listOf("java", "kotlin", "sources"))
        }
    }
}

// Do not publish to Gradle Plugin Portal snapshot versions.
// It is prohibited by their policy: https://plugins.gradle.org/docs/publish-plugin
val publishPlugins = tasks.getByName("publishPlugins") {
    enabled = !versionToPublish.isSnapshot()
}

tasks.getByName("publish") {
    dependsOn(publishPlugins)
}

dependencies {
    compileOnlyApi(gradleApi())
    compileOnly(gradleKotlinDsl())

    // The dependencies whose types appear in the public API are declared as `api`.
    api(Protobuf.GradlePlugin.lib)?.because(
        "The public API exposes `GenerateProtoTask` and `ProtobufExtension`."
    )
    api(Base.lib)?.because("`ProtoFiles.collect()` exposes `FileSet`.")
    api(project(":code"))?.because("The public API takes and returns `SourceSetName`.")
    api(project(":plugin-base"))?.because("`ProtobufTaskName` extends `TaskWithSourceSetName`.")

    implementation(project(":fs"))?.because("We need `DescriptorsDir` and `DirectoryName`.")
    implementation(project(":java-code"))?.because("We need `DefaultJavaPaths`.")
    implementation(project(":proto-code"))?.because(
        "We need `FileDescriptorSuperset`, `MoreKnownTypes`, and the proto `Directory`."
    )
    implementation(Logging.lib)?.because("`FileDescriptorSuperset` is `WithLogging`.")

    testImplementation(project(":plugin-testlib"))
}

// Put the Kotlin Gradle plugin on the plugin-under-test classpath so the TestKit
// spec that applies it shares a classloader with this plugin, which uses the Kotlin
// Gradle plugin API (`KotlinSourceSet.generatedKotlin`).
val kotlinGradlePlugin = configurations.detachedConfiguration(
    dependencies.create(Kotlin.GradlePlugin.lib)
)
tasks.withType<PluginUnderTestMetadata>().configureEach {
    pluginClasspath.from(kotlinGradlePlugin)
}
