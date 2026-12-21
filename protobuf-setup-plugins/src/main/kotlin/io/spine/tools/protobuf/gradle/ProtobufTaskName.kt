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

import io.spine.tools.code.SourceSetName
import io.spine.tools.gradle.task.TaskName
import io.spine.tools.gradle.task.TaskWithSourceSetName

/**
 * Names of Gradle tasks defined by the Protobuf Gradle plugin.
 *
 * @see <a href="https://github.com/google/protobuf-gradle-plugin">Protobuf Gradle plugin</a>
 */
public class ProtobufTaskName(value: String, ssn: SourceSetName) :
    TaskWithSourceSetName(value, ssn) {

    public companion object {

        /**
         * Obtains a name of the `generateProto` task for the specified source set.
         */
        @JvmStatic
        public fun generateProto(ssn: SourceSetName): TaskName =
            ProtobufTaskName("generate${ssn.toInfix()}Proto", ssn)

        /**
         * Generates production code from Protobuf.
         *
         * Note that this task is not a public API of the plugin.
         * Users should be conscious and cautious when depending on it.
         */
        @JvmField
        public val generateProto: TaskName = generateProto(SourceSetName.main)

        /**
         * Generates test code from Protobuf.
         *
         * Note that this task is not a public API of the plugin.
         * Users should be conscious and cautious when depending on it.
         */
        @JvmField
        public val generateTestProto: TaskName = generateProto(SourceSetName.test)
    }
}
