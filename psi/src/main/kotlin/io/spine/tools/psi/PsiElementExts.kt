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
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiElement

/**
 * Obtains the virtual file to which this element belongs.
 */
public val PsiElement.virtualFile: VirtualFile
    get() {
        val vf = containingFile.virtualFile
        check(vf != null) {
            "Unable to obtain a virtual file for `${containingFile.name}`."
        }
        return vf
    }

/**
 * Obtains the document to which this element belongs.
 */
public val PsiElement.document: Document
    get() {
        val doc = containingFile.document
        check(doc != null) {
            "Unable to obtain a document for `${virtualFile.name}`."
        }
        return doc
    }

/**
 * Adds the given [element] before the current
 * [firstChild][com.intellij.psi.PsiElement.getFirstChild].
 *
 * @return the added element, which could be the given instance or its copy.
 */
public fun PsiElement.addFirst(element: PsiElement): PsiElement {
    return addBefore(element, firstChild)
}
