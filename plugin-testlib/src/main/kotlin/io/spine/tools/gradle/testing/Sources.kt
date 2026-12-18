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

package io.spine.tools.gradle.testing

import io.spine.io.ResourceDirectory
import io.spine.util.Exceptions.illegalStateWithCauseOf
import java.io.IOException
import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.Files.createDirectories
import java.nio.file.Files.write
import java.nio.file.Path

/**
 * Handles writing all source code for a new [GradleProject].
 */
internal class Sources(private val setup: GradleProjectSetup) {

    private val projectDir: Path =  setup.projectDir.toPath()

    /** Creates source code files for a new [GradleProject].  */
    fun write() {
        copyBuildSrc()
        createTestEnv()
        copyFromResources()
        createFiles()
    }

    private fun copyBuildSrc() {
        setup.buildSrcCopy?.writeTo(projectDir)
    }

    private fun createTestEnv() {
        val testEnvGradle = TestEnvGradle(projectDir)
        testEnvGradle.createFile()
    }

    private fun copyFromResources() {
        if (resourceOriginAssigned()) {
            val classLoader = javaClass.classLoader
            val directory = ResourceDirectory.get(origin(), classLoader)
            directory.copyContentTo(projectDir, setup.matching)
        }
    }

    private fun resourceOriginAssigned(): Boolean = setup.resourceDir != null

    private fun origin(): String {
        check(resourceOriginAssigned()) {
            "The project is not configured to load files from resources." +
                    " Please call `${GradleProjectSetup::class.java.simpleName}.setOrigin(String)`."
        }
        return setup.resourceDir!!
    }

    private fun createFiles() {
        setup.filesToCreate
            .forEach { (path: String, lines: Iterable<String>) -> createFile(path, lines) }
    }

    private fun createFile(path: String, lines: Iterable<String>) {
        val sourcePath = resolve(path)
        try {
            createDirectories(sourcePath.parent)
            write(sourcePath, lines, UTF_8)
        } catch (e: IOException) {
            throw illegalStateWithCauseOf(e)
        }
    }

    private fun resolve(path: String): Path = projectDir.resolve(path)
}
