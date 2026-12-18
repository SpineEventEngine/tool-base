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

package io.spine.tools.proto.code

import com.google.protobuf.compiler.PluginProtos.CodeGeneratorRequest
import io.spine.io.replaceExtension
import io.spine.string.decodeBase64
import io.spine.type.parse
import io.spine.type.toJson
import java.io.File
import java.io.InputStream
import java.nio.file.StandardOpenOption.CREATE
import java.nio.file.StandardOpenOption.TRUNCATE_EXISTING
import kotlin.io.path.writeBytes

/**
 * Parses a [CodeGeneratorRequest] from given [input] and writes it into
 * files in [binary][writeBinary] and [JSON][writeJson] format.
 *
 * @param input The input stream containing binary version of the request.
 */
public class CodeGeneratorRequestWriter(
    private val input: InputStream
) {
    /**
     * Lazily evaluated [CodeGeneratorRequest] [parsed][parse] from [input] using
     * the extension registry with all known custom Protobuf options.
     */
    public val request: CodeGeneratorRequest by lazy {
        CodeGeneratorRequest::class.parse(input)
    }

    /**
     * The target file for writing the request in the binary form.
     *
     * The name of the request is passed as the [parameter][CodeGeneratorRequest.getParameter] of
     * the request as a Base64 encoded file path.
     */
    public val requestFile: File by lazy {
        File(request.parameter.decodeBase64())
    }

    /**
     * The path to the request file in JSON format.
     *
     * The file has the same name as [requestFile] and the extension of `".pb.json"`.
     */
    public val requestFileInJson: File by lazy {
        requestFile.replaceExtension("pb.json")
    }

    /**
     * Writes the request into the location specified in [requestFile].
     */
    public fun writeBinary() {
        ensureDirectory()
        requestFile.toPath().writeBytes(request.toByteArray(), CREATE, TRUNCATE_EXISTING)
    }

    /**
     * Writes the request in JSON format to the location specified in [requestFileInJson].
     */
    public fun writeJson() {
        val json = request.toJson()
        ensureDirectory()
        requestFileInJson.writeText(json)
    }

    private fun ensureDirectory() {
        // The parent directory is `null` when the request file is a bare file
        // name resolved against the current working directory.
        requestFile.parentFile?.mkdirs()
    }
}
