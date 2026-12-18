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

import com.intellij.openapi.editor.Document
import com.intellij.psi.PsiFile

/**
 * Obtains a document for this [PsiFile].
 *
 * @return the document instance of `null` if the file is binary, or
 *         the file has no associated document.
 */
public val PsiFile.document: Document?
    get() = project.documentManager.getDocument(this)

/**
 * Obtains the content of the file via a document of
 * its [viewProvider][com.intellij.psi.FileViewProvider].
 *
 * This method is safer than obtaining the content via the [text][PsiFile.getText] property
 * because it avoids the error of size miscalculation when the `PsiFile` was modified.
 */
public fun PsiFile.content(): String {
    val result = viewProvider.document.text
    return result
}
