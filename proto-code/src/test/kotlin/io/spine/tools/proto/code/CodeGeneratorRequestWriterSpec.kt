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

import com.google.protobuf.TimestampProto
import com.google.protobuf.compiler.PluginProtos.CodeGeneratorRequest
import com.google.protobuf.compiler.codeGeneratorRequest
import com.google.protobuf.compiler.version
import io.kotest.matchers.shouldBe
import io.spine.io.replaceExtension
import io.spine.string.toBase64Encoded
import java.io.File
import java.io.InputStream
import java.nio.file.Path
import kotlin.io.path.inputStream
import kotlin.io.path.writeBytes
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("`CodeGeneratorRequestWriter` should")
internal class CodeGeneratorRequestWriterSpec {

    private lateinit var requestFile: File
    private lateinit var writer: CodeGeneratorRequestWriter
    private lateinit var input: InputStream

    @BeforeEach
    fun prepareInput(@TempDir dir: Path) {
        val inputFile = dir.resolve("input.stream")
        // Request the file in the directory which does not exist.
        requestFile = dir.resolve("nested/request.binbp").toFile()
        val request = constructRequest(requestFile.absolutePath.toBase64Encoded())
        inputFile.writeBytes(request.toByteArray())
        input = inputFile.inputStream()
        writer = CodeGeneratorRequestWriter(input)
    }

    @AfterEach
    fun closeInput() {
        input.close()
    }

    @Test
    fun `write binary version of the request`() {
        writer.writeBinary()
        requestFile.exists() shouldBe true
    }

    @Test
    fun `write JSON version of the request`() {
        writer.writeJson()
        requestFile.replaceExtension("pb.json").exists() shouldBe true
    }

    @Test
    fun `accept a request file given as a bare file name`() {
        // A bare file name resolves against the current working directory
        // and has no parent directory to create.
        val bareName = "bare-request.binpb"
        val request = constructRequest(bareName.toBase64Encoded())
        val file = File(bareName)
        try {
            request.toByteArray().inputStream().use {
                CodeGeneratorRequestWriter(it).writeBinary()
            }
            file.exists() shouldBe true
        } finally {
            file.delete()
        }
    }
}

/**
 * Creates a stub instance [CodeGeneratorRequest] initialized with data from [TimestampProto].
 *
 * @param parameterValue
 *         the value to be set to the `parameter` property of the request.
 */
private fun constructRequest(parameterValue: String): CodeGeneratorRequest =
    codeGeneratorRequest {
        val descr = TimestampProto.getDescriptor()
        protoFile += descr.toProto()
        fileToGenerate += descr.file.name
        compilerVersion = version {
            major = 42
            minor = 314
            patch = 271
        }
        parameter = parameterValue
    }
