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

import com.intellij.core.CoreApplicationEnvironment
import com.intellij.mock.MockComponentManager

import com.intellij.openapi.extensions.ExtensionPointName
import com.intellij.openapi.extensions.ExtensionsArea
import com.intellij.openapi.extensions.ProjectExtensionPointName
import kotlin.reflect.KClass

/**
 * Registers the extension point with this extension area.
 *
 * @param T
 *         the type of the extension point implementation.
 * @param epName
 *         the name of the extension point.
 */
public inline fun <reified T: Any> ExtensionsArea.register(epName: ExtensionPointName<T>) {
    CoreApplicationEnvironment.registerExtensionPoint(this, epName, T::class.java)
}

/**
 * Registers the extension point and its implementation with this extension area.
 *
 * @param T
 *         the type of the extension point.
 * @param epName
 *         the name of the extension point.
 * @param impl
 *         the type of the extension point implementation.
 */
public inline fun <reified T: Any> ExtensionsArea.register(
    epName: ExtensionPointName<T>,
    impl: Class<out T>
) {
    CoreApplicationEnvironment.registerExtensionPoint(this, epName, impl)
}

/**
 * Registers the implementation of the services with this `MockComponentManager`.
 *
 * @param T
 *         the type of the service.
 * @param impl
 *         the class of the service implementation.
 */
public inline fun <reified T : Any> MockComponentManager.registerServiceImpl(impl: Class<out T>) {
    registerService(T::class.java, impl)
}

/**
 * Registers the implementation of the services with this `MockComponentManager`.
 *
 * @param T
 *         the type of the service.
 * @param impl
 *         the Kotlin class of the service implementation, Java instance of which will be used.
 */
public inline fun <reified T : Any> MockComponentManager.registerServiceImpl(impl: KClass<out T>) {
    registerService(T::class.java, impl.java)
}

/**
 * Replaces the implementation of the service.
 *
 * @param T
 *         the type of the service.
 * @param newImpl
 *         the class of the new service implementation to be used.
 */
public inline fun <reified T : Any> MockComponentManager.replaceServiceImpl(newImpl: Class<out T>) {
    picoContainer.unregisterComponent(T::class.java.name)
    registerServiceImpl(newImpl)
}

/**
 * Replaces the implementation of the service.
 *
 * @param T
 *         the type of the service.
 * @param newImpl
 *         the class of the new service implementation to be used.
 */
public inline fun <reified T : Any> MockComponentManager.replaceServiceImpl(
    newImpl: KClass<out T>
) {
    replaceServiceImpl(newImpl.java)
}

/**
 * Registers the given project extension point.
 *
 * @param T
 *         the type of the project extension point.
 * @param point
 *         the name of the project extension point.
 */
public inline fun <reified T : Any> MockComponentManager.registerPoint(
    point: ProjectExtensionPointName<T>
) {
    CoreApplicationEnvironment.registerExtensionPoint(extensionArea, point.name, T::class.java)
}
