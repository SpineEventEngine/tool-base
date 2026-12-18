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

package io.spine.tools.psi.java

import com.intellij.configurationStore.SchemeNameToFileName
import com.intellij.configurationStore.StreamProvider
import com.intellij.openapi.components.RoamingType
import com.intellij.openapi.options.EmptySchemesManager
import com.intellij.openapi.options.Scheme
import com.intellij.openapi.options.SchemeManager
import com.intellij.openapi.options.SchemeManagerFactory
import com.intellij.openapi.options.SchemeProcessor
import java.nio.file.Path

/**
 * A mock implementation of [SchemeManagerFactory] application service used by [Environment].
 *
 * The implementation returns [EmptySchemesManager], which fits our current needs
 * of integration with PSI.
 *
 * The source code of this class was copied from
 * [IntelliJUtils.java](https://github.com/openrewrite/rewrite-python/blob/46c390dcbb33d7b408e679462f38988f34b873fd/src/main/java/org/openrewrite/python/internal/IntelliJUtils.java#L193)
 * of the `rewrite-python` project.
 *
 * @see <a href="https://github.com/openrewrite/rewrite-python/blob/46c390dcbb33d7b408e679462f38988f34b873fd/src/main/java/org/openrewrite/python/internal/IntelliJUtils.java#L193">Original code</a>
 */
internal class MockSchemeManagerFactory : SchemeManagerFactory() {
    override fun <SCHEME : Scheme, MUTABLE_SCHEME : SCHEME> create(
        directoryName: String,
        processor: SchemeProcessor<SCHEME, MUTABLE_SCHEME>,
        presentableName: String?,
        roamingType: RoamingType,
        schemeNameToFileName: SchemeNameToFileName,
        streamProvider: StreamProvider?,
        directoryPath: Path?,
        isAutoSave: Boolean
    ): SchemeManager<SCHEME> {
        @Suppress("UNCHECKED_CAST")
        return EmptySchemesManager() as SchemeManager<SCHEME>
    }
}
