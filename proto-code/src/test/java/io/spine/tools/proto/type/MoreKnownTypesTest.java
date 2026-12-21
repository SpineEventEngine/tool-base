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

package io.spine.tools.proto.type;

import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorSet;
import com.google.protobuf.DescriptorProtos.FileOptions;
import io.spine.option.OptionsProto;
import io.spine.testing.UtilityClassTest;
import io.spine.type.KnownTypes;
import io.spine.type.TypeUrl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import static com.google.protobuf.DescriptorProtos.FieldDescriptorProto.Type.TYPE_STRING;
import static io.spine.testing.Assertions.assertIllegalArgument;
import static io.spine.testing.TestValues.randomString;
import static io.spine.tools.proto.type.MoreKnownTypes.extendWith;
import static java.nio.file.Files.newOutputStream;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("`MoreKnownTypes` should")
class MoreKnownTypesTest extends UtilityClassTest<MoreKnownTypes> {

    private File descriptorFile;

    MoreKnownTypesTest() {
        super(MoreKnownTypes.class);
    }

    @BeforeEach
    void setUp(@TempDir Path tempdir) throws IOException {
        descriptorFile = tempdir.resolve("more_known_types.desc").toFile();
        descriptorFile.createNewFile();
        var field = FieldDescriptorProto.newBuilder()
                .setType(TYPE_STRING)
                .setName("string_value")
                .setNumber(1)
                .build();
        var newMessageType = DescriptorProto.newBuilder()
                .setName("TestDynamicType")
                .addField(field)
                .build();
        var options = FileOptions.newBuilder()
                .setExtension(OptionsProto.typeUrlPrefix, TypeUrl.Prefix.SPINE.value())
                .setJavaMultipleFiles(true)
                .build();
        var newProtoFile = FileDescriptorProto.newBuilder()
                .setName("test/test_dynamic_file.proto")
                .setPackage("spine.test")
                .addMessageType(newMessageType)
                .setOptions(options)
                .addDependency("spine/options.proto")
                .build();
        var set = FileDescriptorSet.newBuilder()
                .addFile(newProtoFile)
                .build();
        try (var stream = newOutputStream(descriptorFile.toPath())) {
            set.writeTo(stream);
        }
    }

    @Test
    @DisplayName("not allow non-existing files")
    void notAllowRandomFiles() {
        var nonExistingFile = new File(randomString());
        assertIllegalArgument(() -> extendWith(nonExistingFile));
    }

    @Test
    @DisplayName("extend known type set")
    void extendKnownTypes() {
        var dynamicType = TypeUrl.parse("type.spine.io/spine.test.TestDynamicType");
        assertFalse(KnownTypes.instance().contains(dynamicType));
        MoreKnownTypes.extendWith(descriptorFile);
        assertTrue(KnownTypes.instance().contains(dynamicType));
    }
}
