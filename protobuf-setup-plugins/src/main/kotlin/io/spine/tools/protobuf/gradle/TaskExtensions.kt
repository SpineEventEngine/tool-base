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

@file:JvmName("Tasks")

package io.spine.tools.protobuf.gradle

import com.google.protobuf.gradle.GenerateProtoTask
import io.spine.tools.code.SourceSetName
import io.spine.tools.gradle.named
import java.io.File

/**
 * Obtains the descriptor set file associated with this task.
 */
public val GenerateProtoTask.descriptorSetFile: File
    get() = project.descriptorSetFile(sourceSet.named)

/**
 * Obtains the name of the source set to which this task belongs.
 */
public val GenerateProtoTask.sourceSetName: SourceSetName
    get() = sourceSet.named
