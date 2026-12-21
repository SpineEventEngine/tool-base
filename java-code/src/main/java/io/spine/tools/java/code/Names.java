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

import io.spine.annotation.Internal;

import static com.google.common.base.Preconditions.checkNotNull;
import static io.spine.util.Preconditions2.checkNotEmptyOrBlank;

/**
 * Utilities for creating name objects of the {@code io.spine.tools.protoc} package.
 */
@Internal
public final class Names {

    /**
     * Prevents the utility class instantiation.
     */
    private Names() {
    }

    /**
     * Obtains a {@code JavaClassName} with the given value.
     */
    public static JavaClassName className(String canonicalName) {
        checkNotEmptyOrBlank(canonicalName, "Class name must not be `null` or empty.");
        return JavaClassName.newBuilder()
                .setCanonical(canonicalName)
                .build();
    }

    /**
     * Obtains a {@code JavaClassName} for the given class.
     */
    public static JavaClassName className(Class<?> cls) {
        checkNotNull(cls, "Class must not be `null`.");
        return className(cls.getCanonicalName());
    }
}
