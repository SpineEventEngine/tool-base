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

import com.intellij.DynamicBundle.LanguageBundleEP
import com.intellij.codeInsight.ContainerProvider
import com.intellij.codeInsight.runner.JavaMainMethodProvider
import com.intellij.core.CoreApplicationEnvironment
import com.intellij.core.JavaCoreApplicationEnvironment
import com.intellij.ide.highlighter.JavaClassFileType
import com.intellij.lang.MetaLanguage
import com.intellij.mock.MockFileDocumentManagerImpl
import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.impl.DocumentImpl
import com.intellij.openapi.editor.impl.DocumentWriteAccessGuard
import com.intellij.openapi.extensions.ExtensionPointName
import com.intellij.openapi.extensions.ExtensionsArea
import com.intellij.openapi.extensions.ProjectExtensionPointName
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.vfs.VirtualFileSystem
import com.intellij.psi.FileContextProvider
import com.intellij.psi.JavaModuleSystem
import com.intellij.psi.augment.PsiAugmentProvider
import com.intellij.psi.impl.PsiTreeChangePreprocessor
import com.intellij.psi.impl.compiled.ClsCustomNavigationPolicy
import com.intellij.psi.impl.smartPointers.SmartPointerAnchorProvider
import com.intellij.psi.impl.source.tree.TreeCopyHandler
import com.intellij.psi.meta.MetaDataContributor
import io.spine.tools.psi.java.IdeaExtensionPoints.registerVersionSpecificAppExtensionPoints

/**
 * An application environment for working with IntelliJ PSI.
 */
public class PsiJavaAppEnvironment private constructor(
    parentDisposable: Disposable
) : JavaCoreApplicationEnvironment(parentDisposable, false) {

    init {
        registerFileType(JavaClassFileType.INSTANCE, "sig")
        replaceFileDocumentManager()
    }

    private fun replaceFileDocumentManager() {
        // Remove the registration of `MockFileDocumentManagerImpl`.
        application.picoContainer.unregisterComponent(FileDocumentManager::class.java.name)
        registerApplicationService(
            FileDocumentManager::class.java,
            UncachingDocumentManager()
        )
    }

    override fun createJrtFileSystem(): VirtualFileSystem {
        return JrtFileSystem()
    }

    public companion object {

        /**
         * Creates a new instance of the application environment.
         */
        public fun create(parentDisposable: Disposable): PsiJavaAppEnvironment {
            val environment = PsiJavaAppEnvironment(parentDisposable)
            return environment
        }

        internal fun registerExtensionPoints() {
            registerAppExtensionPoints()
            registerVersionSpecificAppExtensionPoints()
            registerDynamicPoints()
        }

        private fun registerAppExtensionPoints() {
            @Suppress("UnstableApiUsage")
            register(LanguageBundleEP.EP_NAME)
            register(FileContextProvider.EP_NAME)
            @Suppress("UnstableApiUsage")
            register(MetaDataContributor.EP_NAME)
            register(PsiAugmentProvider.EP_NAME)
            register(JavaMainMethodProvider.EP_NAME)
            register(ContainerProvider.EP_NAME)
            register(MetaLanguage.EP_NAME)
            register(SmartPointerAnchorProvider.EP_NAME)
        }

        private fun registerDynamicPoints() {
            registerDynamic(TreeCopyHandler.EP_NAME)
            registerDynamic(PsiTreeChangePreprocessor.EP)
            registerDynamic(DocumentWriteAccessGuard.EP_NAME)
        }

        private inline fun <reified T : Any> register(name: ExtensionPointName<T>) =
            CoreApplicationEnvironment.registerApplicationExtensionPoint(name, T::class.java)
    }
}

private object IdeaExtensionPoints {

    fun registerVersionSpecificAppExtensionPoints() {
        val area = ApplicationManager.getApplication().extensionArea
        with(area) {
            register(ClsCustomNavigationPolicy.EP_NAME)
            register(JavaModuleSystem.EP_NAME)
        }
    }

    private inline fun <reified T : Any> ExtensionsArea.register(name: ExtensionPointName<T>) =
        CoreApplicationEnvironment.registerExtensionPoint(this, name, T::class.java)
}

/**
 * A hack around [MockFileDocumentManagerImpl] which makes [getCachedDocument]
 * delegate to [getDocument] to force creation of the document in a modified
 * `VirtualFile`, to handle the update to a `VirtualFile` which corresponds to
 * [dynamically created][Parser.parse] `PsiJavaFile`.
 */
private class UncachingDocumentManager : MockFileDocumentManagerImpl(null, { DocumentImpl(it) }) {

    override fun getCachedDocument(file: VirtualFile): Document? {
        return super.getDocument(file)
    }
}

internal inline fun <reified T : Any> registerWithName(pointName: String) {
    CoreApplicationEnvironment.registerApplicationDynamicExtensionPoint(pointName, T::class.java)
}

internal inline fun <reified T : Any> registerDynamic(point: ExtensionPointName<T>) =
    registerWithName<T>(point.name)

internal inline fun <reified T : Any> registerDynamic(point: ProjectExtensionPointName<T>) =
    registerWithName<T>(point.name)

