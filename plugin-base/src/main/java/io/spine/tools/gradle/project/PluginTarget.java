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

package io.spine.tools.gradle.project;

import io.spine.tools.gradle.GradlePlugin;
import io.spine.tools.gradle.PluginScript;
import org.gradle.api.Plugin;
import org.gradle.api.Project;

import java.util.function.Consumer;

/**
 * A target of a Gradle plugin application.
 *
 * <p>Typically, represented by a Gradle {@link org.gradle.api.Project}.
 */
public interface PluginTarget {

    /**
     * Executes the given {@code action} if the given plugin is applied.
     *
     * <p>If the plugin is already applied, the action is executed at once.
     * If the plugin is NOT applied, the action is only executed when, and
     * only when, the plugin is applied.
     *
     * @param plugin
     *         the trigger plugin
     * @param action
     *         the action to execute
     */
    <P extends Plugin<Project>> void with(GradlePlugin<P> plugin, Consumer<P> action);

    /**
     * Applies the given plugin.
     */
    void apply(GradlePlugin<?> plugin);

    /**
     * Applies the given plugin script.
     */
    void apply(PluginScript pluginScript);

    /**
     * Checks if the given plugin is already applied.
     */
    boolean isApplied(GradlePlugin<?> plugin);

    /**
     * Checks if the given plugin is not applied yet.
     */
    default boolean isNotApplied(GradlePlugin<?> plugin) {
        return !isApplied(plugin);
    }
}
