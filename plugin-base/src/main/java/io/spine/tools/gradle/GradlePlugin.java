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

package io.spine.tools.gradle;

import com.google.common.base.Objects;
import io.spine.code.java.ClassName;
import org.gradle.api.Plugin;
import org.gradle.api.Project;

import static com.google.common.base.Preconditions.checkNotNull;
import static java.lang.String.format;

/**
 * An identifier of a Gradle plugin.
 *
 * <p>A plugin is represented by the Java class which implements it. The class must implement
 * the {@link Plugin org.gradle.api.Plugin} interface.
 *
 * @param <P>
 *         the plugin implementation class
 */
public final class GradlePlugin<P extends Plugin<? extends Project>> {

    private final Class<P> implementationClass;

    private GradlePlugin(Class<P> pluginClass) {
        this.implementationClass = checkNotNull(pluginClass);
    }

    /**
     * Creates a new instance with the given implementation class.
     *
     * @param pluginClass
     *         the plugin implementation class
     * @return new instance
     */
    public static <P extends Plugin<? extends Project>> GradlePlugin<P>
    implementedIn(Class<P> pluginClass) {
        return new GradlePlugin<>(pluginClass);
    }

    /**
     * Obtains the implementation class of this plugin.
     */
    public Class<P> implementationClass() {
        return implementationClass;
    }

    /**
     * Obtains the fully qualified name of the implementation class.
     */
    public ClassName className() {
        return ClassName.of(implementationClass().getCanonicalName());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GradlePlugin)) {
            return false;
        }
        var plugin = (GradlePlugin<?>) o;
        return Objects.equal(implementationClass, plugin.implementationClass);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(implementationClass);
    }

    @Override
    public String toString() {
        return format("Plugin %s", className());
    }
}
