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

package io.spine.tools.java.fs;

import com.google.errorprone.annotations.Immutable;
import com.google.protobuf.DescriptorProtos.DescriptorProto;
import com.google.protobuf.DescriptorProtos.EnumDescriptorProto;
import com.google.protobuf.DescriptorProtos.ServiceDescriptorProto;
import io.spine.annotation.Internal;
import io.spine.code.fs.AbstractFileName;
import io.spine.code.java.SimpleClassName;

import java.io.Serial;
import java.nio.file.Path;

import static com.google.common.base.Preconditions.checkNotNull;
import static io.spine.util.Preconditions2.checkNotEmptyOrBlank;

/**
 * A Java file name.
 */
@Internal
@Immutable
public final class FileName extends AbstractFileName<FileName> {

    @Serial
    private static final long serialVersionUID = 0L;
    private static final String GRPC_CLASSNAME_SUFFIX = "Grpc";
    private static final String EXTENSION = ".java";

    private FileName(String value) {
        super(value);
    }

    /**
     * Obtains the name for the passed type.
     */
    public static FileName forType(String typeName) {
        checkNotEmptyOrBlank(typeName);
        var result = new FileName(typeName + EXTENSION);
        return result;
    }

    /**
     * Obtains file name for the specified message.
     *
     * @param message
     *        a descriptor of the message
     * @return the name of the Java file
     */
    public static FileName forMessage(DescriptorProto message) {
        checkNotNull(message);
        var typeName = message.getName();
        var result = forType(typeName);
        return result;
    }

    /**
     * Obtains file name for the specified message {@code MessageOrBuilder} interface.
     *
     * @param message
     *        a descriptor of the message
     * @return the name of the Java file
     */
    public static FileName forMessageOrBuilder(DescriptorProto message) {
        checkNotNull(message);
        var typeName = message.getName();
        var javaType = SimpleClassName.messageOrBuilder(typeName).value();
        var result = forType(javaType);
        return result;
    }

    /**
     * Obtains file name for the passed enum.
     */
    public static FileName forEnum(EnumDescriptorProto enumType) {
        checkNotNull(enumType);
        return forType(enumType.getName());
    }

    /**
     * Obtains file name for the specified service.
     */
    public static FileName forService(ServiceDescriptorProto service) {
        checkNotNull(service);
        return forType(service.getName() + GRPC_CLASSNAME_SUFFIX);
    }

    /**
     * Checks the file path.
     *
     * @param path  the target file path
     * @return {@code true} in case if the file has the .java extension.
     */
    public static boolean isJava(Path path) {
        checkNotNull(path);
        return path.toString()
                   .endsWith(EXTENSION);
    }
}
