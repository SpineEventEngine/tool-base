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

import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.spine.tools.code.SourceSetName
import io.spine.tools.code.SourceSetName.Companion.main
import io.spine.tools.code.SourceSetName.Companion.test
import io.spine.tools.protobuf.gradle.ProtobufDependencies
import io.spine.tools.protobuf.gradle.descriptorSetFile
import io.spine.tools.protobuf.gradle.protoDirectorySet
import java.nio.file.Path
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.tasks.SourceSet.MAIN_SOURCE_SET_NAME
import org.gradle.api.tasks.SourceSet.TEST_SOURCE_SET_NAME
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Tests for extensions of [org.gradle.api.Project] related to Protobuf.
 */
@DisplayName("`Project` extensions for Protobuf should")
class ProjectExtsSpec {

    lateinit var project: Project

    @BeforeEach
    fun setUp(@TempDir projectPath: Path) {
        project = ProjectBuilder.builder()
            .withName("protobuf-prj-ext")
            .withProjectDir(projectPath.toFile())
            .build()
        with(project) {
            pluginManager.apply(JavaPlugin::class.java)
            group = "io.spine.tests"
            version = "3.2.1"
        }
    }

    @Nested
    @DisplayName("obtain descriptor set file by source set name")
    inner class ObtainingDescriptorSetFile {

        @Test
        fun `without 'main' in the file name`() {
            project.descriptorSetFile(main).name shouldNotContain MAIN_SOURCE_SET_NAME
        }

        @Test
        fun `with source set name in the file name`() {
            project.descriptorSetFile(test).name shouldContain TEST_SOURCE_SET_NAME

            val customSourceSet = SourceSetName("integrationTest")
            project.descriptorSetFile(customSourceSet).name shouldContain
                    customSourceSet.value
        }
    }


    @Nested
    @DisplayName("obtain `protoDirectorySet`")
    inner class ObtainingProtoDirectorySet {

        @Test
        fun `equal to 'null' if no 'proto' extension added`() {
            project.protoDirectorySet(main) shouldBe null
        }

        @Test
        fun `from the 'proto' extension`() {
            project.plugins.apply(ProtobufDependencies.gradlePlugin.id)

            project.protoDirectorySet(main) shouldNotBe null
        }
    }
}
