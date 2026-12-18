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

package io.spine.tools.psi

import io.spine.io.Resource

/**
 * Reads a text file from resources of this module by the given name.
 *
 * Line separators of the loaded text are converted to `\n` to be compatible with PSI.
 */
internal fun readResource(fileName: String): String {
    val resource = Resource.file(fileName, object{}.javaClass.classLoader)
    val loaded = resource.read()
    val code = loaded.convertLineSeparators()
    return code
}

/**
 * A signature of [com.google.protobuf.Message.Builder.mergeFrom] method.
 */
internal val MERGE_FROM_SIGNATURE = """
        public Builder mergeFrom(
        com.google.protobuf.CodedInputStream input,
        com.google.protobuf.ExtensionRegistryLite extensionRegistry)
""".trimIndent()
