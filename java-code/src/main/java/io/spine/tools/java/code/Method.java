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

package io.spine.tools.java.code;

import com.google.errorprone.annotations.Immutable;
import io.spine.annotation.Internal;
import io.spine.value.StringTypeValue;

import java.io.Serial;

/**
 * A generated Java method source code.
 *
 * <p>SPI users are responsible for checking that the content of the method is properly formatted
 * and contains all the required modifiers, comments, and Javadoc.
 *
 * <p>The actual compilation of the generated method is performed as a part of the compilation
 * of other Protobuf-generated sources.
 */
@Internal
@Immutable
public class Method extends StringTypeValue {

    @Serial
    private static final long serialVersionUID = 0L;

    /**
     * Creates a new instance with the passed code block.
     */
    public Method(String code) {
        super(code);
    }
}
