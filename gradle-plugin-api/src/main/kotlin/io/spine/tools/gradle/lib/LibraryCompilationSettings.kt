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

import com.google.protobuf.Message

/**
 * The base interface of compilation settings introduced by [LibraryPlugin]s.
 *
 * Implementing classes will be extensions for settings of a [LibraryPlugin].
 * As such, they will use Gradle API for properties and action blocks.
 * To be passed to a Spine Compiler Plugin of a library the settings need to be
 * converted to a Protobuf [Message].
 *
 * Implementing classes need to supply the conversion by implementing the [toProto] function.
 *
 * Compilation settings come under the same name [compile][EXTENSION_NAME].
 *
 * @param T The type of the Protobuf message which passes the settings to a Spine Compiler plugin.
 */
public interface LibraryCompilationSettings<T : Message> : ConvertableExtension<T> {

    public companion object {

        /**
         * The name of the extension created under the settings of a library for
         * tuning the compilation process of a Spine Compiler plugin of the library.
         */
        public const val EXTENSION_NAME: String = "compile"
    }
}
