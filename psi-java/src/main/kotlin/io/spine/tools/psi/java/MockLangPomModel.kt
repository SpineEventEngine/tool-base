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

import com.intellij.openapi.project.Project
import com.intellij.pom.PomModelAspect
import com.intellij.pom.core.impl.PomModelImpl
import com.intellij.pom.event.PomModelEvent
import com.intellij.psi.impl.source.PostprocessReformattingAspect

/**
 * The substitution for the class which is loaded via reflection
 * using nested class name from the resource file
 * `intellij-community/platform/code-style-impl/resources/META-INF/CodeStyle.xml`.
 *
 * Since the class is package-private, we cannot instantiate it for registering
 * the service implementation programmatically, as we do in [Environment].
 * We do not want to use the Java Reflection for this simple class.
 *
 * The original code is [com.intellij.psi.impl.source.PostprocessReformattingAspect.LangPomModel].
 *
 * @see <a href="https://github.com/JetBrains/intellij-community/blob/940f3845a0dbf74bc2f53c339fc09f7956fd5458/platform/code-style-impl/resources/META-INF/CodeStyle.xml#L56">Resource file entry</a>
 */
internal class MockLangPomModel(project: Project) : PomModelImpl(project) {

    private val myAspect = PostprocessReformattingAspect(project)

    override fun <T : PomModelAspect?> getModelAspect(aClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        val result =
            if (myAspect.javaClass == aClass) (myAspect as T)
            else super.getModelAspect(aClass)
        return result
    }

    override fun updateDependentAspects(event: PomModelEvent) {
        super.updateDependentAspects(event)
        myAspect.update(event)
    }

    companion object {
        @Suppress("ConstPropertyName")
        private const val serialVersionUID: Long = 0L
    }
}
