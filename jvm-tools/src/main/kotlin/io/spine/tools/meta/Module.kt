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

package io.spine.tools.meta

import io.spine.tools.util.requireNonEmpty

/**
 * A software module with a group and name.
 *
 * @param group The group to which the module belongs.
 * @param name The ID of the module within the group.
 */
public data class Module(
    public val group: String,
    public val name: String
) : Dependency {

    init {
        ::group.requireNonEmpty()
        ::name.requireNonEmpty()
    }

    /**
     * The module identifier in the format `"group:name"`.
     */
    public val identifier: String
        get() = "$group:$name"

    /**
     * This module's group and name joined on an underscore symbol (`_`) so
     * that the ID can be used in a file name.
     */
    public val fileSafeId: String
        get() = "${group}_$name"

    /**
     * Returns the [identifier] of the module.
     */
    override fun toString(): String = identifier
}
