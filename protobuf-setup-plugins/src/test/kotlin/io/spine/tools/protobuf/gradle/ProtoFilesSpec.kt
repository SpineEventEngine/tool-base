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

package io.spine.tools.protobuf.gradle

import io.kotest.matchers.nulls.shouldNotBeNull
import io.spine.tools.code.SourceSetName.Companion.main
import org.gradle.api.plugins.JavaPlugin
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`ProtoFiles` should")
internal class ProtoFilesSpec {

    @Test
    fun `supply a merged file set for a source set with no dependencies`() {
        val project = ProjectBuilder.builder().build()
        with(project) {
            pluginManager.apply(JavaPlugin::class.java)
            group = "io.spine.tests"
            version = "1.0.0"
        }

        val supplier = ProtoFiles.collect(project, main)

        // Evaluating the supplier merges the (empty) descriptor sets and produces a `FileSet`.
        val fileSet = supplier.get()
        fileSet.shouldNotBeNull()
    }
}
