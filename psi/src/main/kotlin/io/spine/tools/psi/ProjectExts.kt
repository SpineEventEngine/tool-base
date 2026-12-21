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

import com.intellij.application.options.CodeStyle
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.codeStyle.CodeStyleManager
import com.intellij.psi.codeStyle.CodeStyleSettings
import com.intellij.psi.codeStyle.CustomCodeStyleSettings

/**
 * Obtains [CodeStyleManager] for this project.
 */
public val Project.codeStyleManager: CodeStyleManager
    get() = CodeStyleManager.getInstance(this)

/**
 * Obtains code settings for this project.
 */
public val Project.codeStyleSettings: CodeStyleSettings
    get() = CodeStyle.getSettings(this)

/**
 * Obtains custom code settings of the type [T] from this [CodeStyleSettings].
 */
public inline fun <reified T: CustomCodeStyleSettings> CodeStyleSettings.get(): T {
    return getCustomSettings(T::class.java)
}

/**
 * Assigns main project-wide code settings to be used instead of application-wide.
 *
 * @see CodeStyle.setMainProjectSettings
 */
public fun Project.force(settings: CodeStyleSettings) {
    CodeStyle.setMainProjectSettings(this, settings)
}

/**
 * Obtains a document manager for this project.
 */
public val Project.documentManager: PsiDocumentManager
    get() = PsiDocumentManager.getInstance(this)
