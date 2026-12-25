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

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.spine.tools.gradle.lib.given.StubLibrary
import io.spine.tools.gradle.task.TaskName
import io.spine.tools.gradle.testing.GradleProject
import io.spine.tools.meta.MavenArtifact
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.w3c.dom.Element

/**
 * Runs real builds with [StubLibraryPlugin][io.spine.tools.gradle.lib.given.StubLibraryPlugin],
 * and checks the entries for the dependencies it adds in the generated POM files.
 *
 * The builds do not resolve dependencies, so the declared artifacts may not exist.
 */
@DisplayName("A POM of a project with a plugin that adds dependencies should")
internal class ProjectDependenciesIgTest {

    @TempDir
    lateinit var projectDir: File

    private val runtime = StubLibrary.runtime
    private val module = runtime.module

    @Test
    fun `have the version recorded in the plugin, if the project declares nothing`() {
        val pom = generatePom("")
        pom.entriesOf(runtime) shouldContainExactly listOf(PomEntry(runtime.version, "runtime"))
        pom.entriesOf(StubLibrary.testLib).shouldBeEmpty()
    }

    @Test
    fun `have the declared version and scope`() {
        val pom = generatePom("""dependencies { api("$module:1.0.0") }""")
        pom.entriesOf(runtime) shouldContainExactly listOf(PomEntry("1.0.0", "compile"))
    }

    @Test
    fun `have the version declared before the plugin is applied`() {
        val pom = generatePom(
            beforePlugin = """dependencies { "implementation"("$module:1.0.0") }""",
            afterPlugin = ""
        )
        pom.entriesOf(runtime) shouldContainExactly listOf(PomEntry("1.0.0", "runtime"))
    }

    @Test
    fun `have the strict version declared in a configuration that is not published`() {
        val pom = generatePom("""
            dependencies {
                compileOnly("$module") {
                    version { strictly("1.0.0") }
                }
            }
            """)
        pom.entriesOf(runtime) shouldContainExactly listOf(PomEntry("1.0.0", "runtime"))
    }

    @Test
    fun `leave the version to a BOM, if the dependency is declared without a version`() {
        val pom = generatePom("""
            dependencies {
                implementation(platform("com.example:bom:1.0.0"))
                implementation("$module")
            }
            """)
        pom.entriesOf(runtime) shouldContainExactly listOf(PomEntry(null, "runtime"))
    }

    @Test
    fun `have only the declared dependencies, if adding them is turned off`() {
        val pom = generatePom("""
            spine {
                stubLibrary {
                    addDependencies = false
                }
            }
            dependencies { implementation("com.example:another:1.0.0") }
            """)
        pom.entriesOf(runtime).shouldBeEmpty()
        val another = MavenArtifact.withCoordinates("com.example:another:1.0.0")
        pom.entriesOf(another) shouldContainExactly listOf(PomEntry("1.0.0", "runtime"))
    }

    /**
     * Generates the POM of a project with the given fragments of the build script placed
     * before and after the plugin is applied.
     */
    private fun generatePom(afterPlugin: String, beforePlugin: String = ""): File {
        val script = buildScript(beforePlugin.trimIndent(), afterPlugin.trimIndent())
        GradleProject.setupAt(projectDir)
            .addFile("settings.gradle.kts", listOf("""rootProject.name = "sample""""))
            .addFile("build.gradle.kts", script.lines())
            .withPluginClasspath()
            .create()
            .executeTask(TaskName.of("generatePomFileForMavenPublication"))
        return projectDir.resolve("build/publications/maven/pom-default.xml")
    }
}

private const val PLUGIN_ID = "io.spine.test.stub-library"

/**
 * Composes the build script.
 *
 * The plugin is applied in the `plugins` block, unless there is a fragment to put before it.
 */
private fun buildScript(beforePlugin: String, afterPlugin: String): String {
    val applyLater = beforePlugin.isNotEmpty()
    return """
    |plugins {
    |    `java-library`
    |    `maven-publish`
    |    id("$PLUGIN_ID")${if (applyLater) " apply false" else ""}
    |}
    |group = "com.example"
    |version = "1.0.0"
    |
    |$beforePlugin
    |
    |${if (applyLater) "apply(plugin = \"$PLUGIN_ID\")" else ""}
    |
    |$afterPlugin
    |
    |publishing {
    |    publications {
    |        create<MavenPublication>("maven") {
    |            from(components["java"])
    |        }
    |    }
    |}
    """.trimMargin()
}

/**
 * The version and the scope of a dependency listed in a POM.
 */
private data class PomEntry(val version: String?, val scope: String?)

/**
 * Obtains all the entries for the given [artifact] in the dependencies of this POM file.
 *
 * The dependencies listed under `dependencyManagement` are not included.
 */
private fun File.entriesOf(artifact: MavenArtifact): List<PomEntry> {
    val project = DocumentBuilderFactory.newInstance()
        .newDocumentBuilder()
        .parse(this)
        .documentElement
    return project.children("dependencies")
        .flatMap { it.children("dependency") }
        .filter { it.text("groupId") == artifact.group && it.text("artifactId") == artifact.name }
        .map { PomEntry(it.text("version"), it.text("scope")) }
}

private fun Element.children(tag: String): List<Element> =
    (0 until childNodes.length)
        .map { childNodes.item(it) }
        .filterIsInstance<Element>()
        .filter { it.tagName == tag }

private fun Element.text(tag: String): String? = children(tag).firstOrNull()?.textContent
