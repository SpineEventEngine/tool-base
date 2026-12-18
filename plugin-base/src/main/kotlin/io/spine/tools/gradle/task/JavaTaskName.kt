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

package io.spine.tools.gradle.task

import io.spine.tools.code.SourceSetName
import io.spine.tools.code.SourceSetName.Companion.main
import io.spine.tools.code.SourceSetName.Companion.test

/**
 * Names of Gradle tasks defined by the `java` plugin.
 *
 * @see <a href="https://docs.gradle.org/current/userguide/java_plugin.html.sec:java_tasks">
 *     The 'java' plugin documentation</a>
 */
public class JavaTaskName(value: String, ssn: SourceSetName) : TaskWithSourceSetName(value, ssn) {

    public companion object {

        /**
         * Obtains a name of the task which compiles Java source files of the specified
         * source set using the JDK compiler.
         */
        @JvmStatic
        public fun compileJava(ssn: SourceSetName): TaskName =
            JavaTaskName("${TaskName.COMPILE_PREFIX}${ssn.toInfix()}Java", ssn)

        /**
         * Obtains a name of the task which marks processing of all the classes and resources
         * of the specified source set.
         */
        @JvmStatic
        public fun classes(ssn: SourceSetName): TaskName =
            JavaTaskName("${ssn.toPrefix()}${suffix(ssn, "classes")}", ssn)

        /**
         * Obtains the name of the task which copies resources into the build resources directory
         * of the specified source set.
         */
        @JvmStatic
        public fun processResources(ssn: SourceSetName): TaskName =
            JavaTaskName("process${ssn.toInfix()}Resources", ssn)

        /** The name of the compilation task for the [main] source set. */
        @JvmField
        public val compileJava: TaskName = compileJava(main)

        /** The name of the compilation task for the [test] source set. */
        @JvmField
        public val compileTestJava: TaskName = compileJava(test)

        /** The name of the 'classes' task for the [main] source set. */
        @JvmField
        public val classes: TaskName = classes(main)

        /** The name of the 'classes' task for the [test] source set. */
        @JvmField
        public val testClasses: TaskName = classes(test)

        /** The name of the resource processing task from the [main] source set. */
        @JvmField
        public val processResources: TaskName = processResources(main)

        /** The name of the resource processing task from the [test] source set. */
        @JvmField
        public val processTestResources: TaskName = processResources(test)

        /**
         * The name of the `sourcesJar` task.
         */
        @JvmField
        public val sourcesJar: TaskName = TaskName.of("sourcesJar")
    }
}
