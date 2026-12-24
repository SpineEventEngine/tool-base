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

import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.spine.code.proto.DescriptorSetReferenceFile
import io.spine.tools.gradle.testing.Gradle
import io.spine.tools.gradle.testing.Gradle.BUILD_SUCCESSFUL
import io.spine.tools.gradle.testing.runGradleBuild
import io.spine.tools.gradle.testing.under
import io.spine.tools.protobuf.gradle.ProtobufTaskName
import java.io.File
import java.util.zip.ZipFile
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.TaskOutcome.FROM_CACHE
import org.gradle.testkit.runner.TaskOutcome.SUCCESS
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Verifies that the plugins of this module work with the Gradle build cache
 * turned on and off.
 *
 * Both plugins do their work as side effects of the cacheable `generateProto`
 * task: [GeneratedSourcePlugin] copies the generated code into
 * `$projectDir/generated/<sourceSet>`, and [DescriptorSetFilePlugin] creates
 * the `desc.ref` file next to the descriptor set file. These files are declared
 * as task outputs so that the build cache stores and restores them. Without
 * the declarations, a `clean build` with the cache on restores `generateProto`
 * from the cache leaving the files missing, and the compilation fails for
 * the absent generated code.
 */
@DisplayName("Protobuf setup plugins, when the Gradle build cache is involved, should")
internal class BuildCacheSpec : ProtobufPluginTest() {

    override val group = "cache.test"
    override val version = "1.0.0"

    private val buildCacheArg = "--build-cache"
    private val generateProto = ProtobufTaskName.generateProto

    private val sampleJava: File
        get() = File(generatedJava, "sample/Sample.java")
    private val descriptorsDir: File
        get() = File(projectDir, "build/descriptors/main")
    private val descRef: File
        get() = File(descriptorsDir, DescriptorSetReferenceFile.NAME)
    private val resourcesDir: File
        get() = File(projectDir, "build/resources/main")
    private val expectedDescriptorName: String
        get() = descriptorName()

    private fun descriptorName(
        group: String = this.group,
        version: String = this.version
    ): String = "${group}_${projectDir.name}_${version}.desc"

    private fun jarFile(version: String): File =
        File(projectDir, "build/libs/${projectDir.name}-$version.jar")

    @Test
    fun `restore generated code and the reference file from the cache after 'clean'`() {
        setupProject()

        // Seed the build cache.
        assertCodegenComplete(build(buildCacheArg))

        // Delete `build/` along with the descriptor files, and the `generated/` directory.
        runGradleBuild(projectDir, listOf("clean", buildCacheArg))
        generatedJava.exists() shouldBe false
        descRef.exists() shouldBe false

        // The codegen task must be restored from the cache along with the files
        // it creates in its `doLast` actions.
        val result = build(buildCacheArg)
        result.task(generateProto.path())?.outcome shouldBe FROM_CACHE
        assertCodegenComplete(result)

        // The restored descriptor files must be packed as resources.
        File(projectDir, "build/resources/main/${DescriptorSetReferenceFile.NAME}")
            .exists() shouldBe true
        File(projectDir, "build/resources/main/$expectedDescriptorName")
            .exists() shouldBe true
    }

    @Test
    fun `regenerate code after 'clean' when the cache is off`() {
        setupProject()

        assertCodegenComplete(build())
        runGradleBuild(projectDir, listOf("clean"))
        generatedJava.exists() shouldBe false

        // Without the cache the task simply re-executes after `clean`.
        val result = build()
        result.task(generateProto.path())?.outcome shouldBe SUCCESS
        assertCodegenComplete(result)
    }

    @Test
    fun `regenerate the descriptor set after a version change with the cache on`() {
        setupProject()

        // Seed the build cache at the initial version.
        assertCodegenComplete(build(buildCacheArg))

        // Bump the project version, leaving the Proto sources unchanged.
        val newVersion = "1.0.1"
        bumpVersionTo(newVersion)

        // Drop the build outputs. The local build cache lives outside `build/`,
        // so it survives `clean` and could still serve the previous descriptor set.
        runGradleBuild(projectDir, listOf("clean", buildCacheArg))

        val result = build(buildCacheArg)

        // The descriptor set file name (which embeds the version) is a `generateProto`
        // input, so the task re-executes instead of restoring a descriptor set produced
        // for the previous version.
        result.task(generateProto.path())?.outcome shouldBe SUCCESS

        // The descriptor set and its reference file are regenerated for the new version
        // and stay consistent with each other.
        val newDescriptorName = descriptorName(version = newVersion)
        descRef.readText().trim() shouldBe newDescriptorName
        File(descriptorsDir, newDescriptorName).exists() shouldBe true
        File(projectDir, "build/resources/main/$newDescriptorName").exists() shouldBe true
        File(projectDir, "build/resources/main/${DescriptorSetReferenceFile.NAME}")
            .readText().trim() shouldBe newDescriptorName
    }

    @Test
    fun `regenerate the descriptor set after a group change with the cache on`() {
        setupProject()

        // Seed the build cache at the initial Maven coordinates.
        assertCodegenComplete(build(buildCacheArg))

        // Change the project group, leaving the version and the Proto sources unchanged.
        // The version alone is therefore not enough to distinguish the two builds.
        val newGroup = "cache.test.renamed"
        changeGroupTo(newGroup)

        runGradleBuild(projectDir, listOf("clean", buildCacheArg))

        val result = build(buildCacheArg)

        // The descriptor set file name embeds the group, so a coordinate change other than
        // the version still re-runs the task instead of restoring a stale descriptor set.
        result.task(generateProto.path())?.outcome shouldBe SUCCESS

        val newDescriptorName = descriptorName(group = newGroup)
        descRef.readText().trim() shouldBe newDescriptorName
        File(descriptorsDir, newDescriptorName).exists() shouldBe true
        File(projectDir, "build/resources/main/$newDescriptorName").exists() shouldBe true
    }

    @Test
    fun `package only the current descriptor set after a version change without 'clean'`() {
        setupProject()
        assertCodegenComplete(build())

        val newVersion = "1.0.1"
        bumpVersionTo(newVersion)
        val result = build()

        result.task(generateProto.path())?.outcome shouldBe SUCCESS
        // Make sure the leftover is there, so that the assertions below are not vacuous.
        File(descriptorsDir, expectedDescriptorName).exists() shouldBe true
        assertPackagedDescriptors(newVersion, descriptorName(version = newVersion))
    }

    @Test
    fun `package only the current descriptor set restored from the cache without 'clean'`() {
        setupProject()

        // Seed the build cache at the new version.
        val newVersion = "1.0.1"
        bumpVersionTo(newVersion)
        build(buildCacheArg)
        runGradleBuild(projectDir, listOf("clean", buildCacheArg))

        // Build at the old version, and return to the new one without `clean`.
        changeVersion(from = newVersion, to = version)
        assertCodegenComplete(build(buildCacheArg))
        bumpVersionTo(newVersion)
        val result = build(buildCacheArg)

        result.task(generateProto.path())?.outcome shouldBe FROM_CACHE
        // Make sure the leftover is there, so that the assertions below are not vacuous.
        File(descriptorsDir, expectedDescriptorName).exists() shouldBe true
        assertPackagedDescriptors(newVersion, descriptorName(version = newVersion))
    }

    @Test
    fun `package only the current descriptor set with the configuration cache enabled`() {
        setupProject()
        assertCodegenComplete(build())
        val newVersion = "1.0.1"
        bumpVersionTo(newVersion)
        val newDescriptorName = descriptorName(version = newVersion)
        val configurationCacheArg = "--configuration-cache"

        val stored = build(configurationCacheArg)
        stored.output shouldContain "Configuration cache entry stored"
        assertPackagedDescriptors(newVersion, newDescriptorName)

        // Make sure the leftover is there, so that the assertions below are not vacuous.
        File(descriptorsDir, expectedDescriptorName).exists() shouldBe true

        // Make the packaging run again with the filter loaded from the cache entry.
        resourcesDir.deleteRecursively() shouldBe true
        jarFile(newVersion).delete() shouldBe true

        val reused = build(configurationCacheArg)
        reused.output shouldContain "Configuration cache entry reused"
        assertPackagedDescriptors(newVersion, newDescriptorName)
    }

    @Test
    fun `package a descriptor set file from the resources of the user`() {
        setupProject()
        val userDescriptor = "custom.desc"
        val userResource = File(projectDir, "src/main/resources/$userDescriptor")
        userResource.parentFile.mkdirs()
        userResource.writeText("A resource of the user.")

        assertCodegenComplete(build())

        assertPackagedDescriptors(version, expectedDescriptorName, userDescriptor)
    }

    private fun build(vararg options: String): BuildResult =
        runGradleBuild(projectDir, listOf("build") + options)

    /**
     * Bumps the project version in the build file, leaving the rest of the project intact.
     */
    private fun bumpVersionTo(newVersion: String) {
        changeVersion(from = version, to = newVersion)
    }

    private fun changeVersion(from: String, to: String) {
        replaceInBuildFile("version = \"$from\"", "version = \"$to\"")
    }

    /**
     * Changes the project group in the build file, leaving the rest of the project intact.
     */
    private fun changeGroupTo(newGroup: String) {
        replaceInBuildFile("group = \"$group\"", "group = \"$newGroup\"")
    }

    private fun replaceInBuildFile(old: String, new: String) {
        val buildFile = Gradle.buildFile.under(projectDir)
        buildFile.writeText(buildFile.readText().replace(old, new))
    }

    /**
     * Asserts that the [result] is successful and all the files produced by
     * the plugins are in place.
     */
    private fun assertCodegenComplete(result: BuildResult) {
        result.output shouldContain BUILD_SUCCESSFUL
        sampleJava.exists() shouldBe true
        descRef.exists() shouldBe true
        descRef.readText().trim() shouldBe expectedDescriptorName
        File(descriptorsDir, expectedDescriptorName).exists() shouldBe true
    }

    /**
     * Asserts that both the processed resources and the JAR of the given project [version]
     * contain the descriptor set files with the [expected] names, and no others.
     */
    private fun assertPackagedDescriptors(version: String, vararg expected: String) {
        val resources = resourcesDir.walk().filter { it.isFile }.map { it.name }.toList()
        resources.descriptors() shouldContainExactlyInAnyOrder expected.toList()

        val jarEntries = ZipFile(jarFile(version)).use { jar ->
            jar.entries().asSequence().map { it.name }.toList()
        }
        jarEntries.descriptors() shouldContainExactlyInAnyOrder expected.toList()
    }

    private fun List<String>.descriptors(): List<String> = filter { it.endsWith(".desc") }

    /**
     * Creates a test project applying both plugins of this module.
     *
     * The project uses a build cache local to the project directory for hermeticity.
     * Its `clean` task deletes the `generated/` directory, mimicking the convention
     * of Spine SDK builds. A handwritten Java class refers to the generated code so
     * that the compilation fails if the generated code is missing.
     */
    private fun setupProject() {
        Gradle.settingsFile.under(projectDir).writeText(
            """
            buildCache {
                local {
                    directory = File(rootDir, "build-cache")
                }
            }
            """.trimIndent()
        )

        writeSampleProto()

        val javaDir = File(projectDir, "src/main/java/sample")
        javaDir.mkdirs()
        File(javaDir, "UsesMsg.java").writeText(
            """
            package sample;

            /**
             * Refers to the generated code so that the compilation fails
             * if the code is not generated.
             */
            public final class UsesMsg {

                private UsesMsg() {
                }

                public static Sample.Msg newMsg() {
                    return Sample.Msg.getDefaultInstance();
                }
            }
            """.trimIndent()
        )

        val protobufJava = ProtobufJava.artefact

        Gradle.buildFile.under(projectDir).writeText(
            """
            plugins {
                id("java")
                id("${ProtobufGradlePlugin.id}") version "${ProtobufGradlePlugin.version}"
                id("${DescriptorSetFilePlugin.id}")
                id("${GeneratedSourcePlugin.id}")
            }

            group = "$group"
            version = "$version"

            repositories {
                mavenCentral()
            }

            dependencies {
                implementation("$protobufJava")
            }

            protobuf {
                protoc { artifact = "${ProtobufProtoc.dependency.artifact.coordinates}" }
            }

            // Mimic the Spine SDK convention of deleting `generated/` on `clean`.
            tasks.named<Delete>("clean") {
                delete("generated")
            }
            """.trimIndent()
        )
    }
}
