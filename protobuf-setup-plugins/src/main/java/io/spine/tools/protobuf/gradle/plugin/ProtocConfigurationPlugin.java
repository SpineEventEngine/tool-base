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

package io.spine.tools.protobuf.gradle.plugin;

import com.google.common.collect.ImmutableList;
import com.google.protobuf.gradle.ExecutableLocator;
import com.google.protobuf.gradle.GenerateProtoTask;
import com.google.protobuf.gradle.ProtobufExtension;
import com.google.protobuf.gradle.ProtobufExtension.GenerateProtoTaskCollection;
import org.gradle.api.NamedDomainObjectContainer;
import org.gradle.api.Plugin;
import org.gradle.api.Project;

import static io.spine.tools.protobuf.gradle.Projects.getProtobufExtension;
import static io.spine.tools.protobuf.gradle.ProtobufDependencies.gradlePlugin;
import static io.spine.tools.protobuf.gradle.Tasks.getDescriptorSetFile;
import static java.lang.String.format;
import static java.util.Objects.requireNonNull;

/**
 * An abstract base for Gradle plugins that configure Protobuf compilation.
 *
 * <p>Any extending plugin requires {@code com.google.protobuf} plugin. If it is not applied,
 * no action is performed.
 */
@SuppressWarnings("AbstractClassNeverImplemented")
// Implemented in language-specific parts of Model Compiler.
public abstract class ProtocConfigurationPlugin implements Plugin<Project> {

    @Override
    public void apply(Project project) {
        project.getPluginManager()
               .withPlugin(gradlePlugin.id(), plugin -> applyTo(project));
    }

    private void applyTo(Project project) {
        var protobuf = getProtobufExtension(project);
        requireNonNull(protobuf, () ->
                format("Protobuf extension not found in the project `%s`.", project.getName())
        );
        var helper = new Helper(this, project, protobuf);
        helper.configure();
    }

    /**
     * Adds plugins related to the {@code protoc}.
     *
     * @param plugins
     *         container of all plugins
     * @param project
     *         the target project in which the codegen occurs
     * @apiNote overriding methods must invoke super to add the {@code spineProtoc} plugin,
     *         which
     *         is a required plugin
     */
    protected abstract void
    configureProtocPlugins(NamedDomainObjectContainer<ExecutableLocator> plugins, Project project);

    /**
     * Allows subclasses to specify additional generation task settings.
     *
     * @param protocTask
     *         code generation task
     */
    @SuppressWarnings({"NoopMethodInAbstractClass", "unused" /* parameter in no-op impl. */})
    protected void customizeTask(GenerateProtoTask protocTask) {
        // NO-OP by default.
    }

    /**
     * Configures Protobuf Gradle plugin invoking configuration callbacks — such as
     * {@link #configureProtocPlugins(NamedDomainObjectContainer, Project) configureProtocPlugins()}
     * or {@link #customizeTask(GenerateProtoTask) customizeTask()} — provided by the classes
     * derived from {@link ProtocConfigurationPlugin}.
     */
    private static class Helper {

        private final ProtocConfigurationPlugin plugin;
        private final Project project;
        private final ProtobufExtension protobuf;

        private Helper(ProtocConfigurationPlugin plugin,
                       Project project,
                       ProtobufExtension protobuf) {
            this.plugin = plugin;
            this.project = project;
            this.protobuf = protobuf;
        }

        private void configure() {
            configurePlugins();
            protobuf.generateProtoTasks(this::configureProtocTasks);
        }

        private void configurePlugins() {
            protobuf.plugins(plugins -> plugin.configureProtocPlugins(plugins, project));
        }

        /**
         * {@linkplain ProtocConfigurationPlugin#customizeTask Customizes} the Protoc tasks in the
         * given collection.
         *
         * <p>This method copies all the tasks from the given collection into a separate list,
         * iterates over the list, and applies the plugin-implementation-specific customization
         * to each task. The method does the extra copying in order to allow the plugin
         * implementations to add new tasks to the project.
         * Since the {@code GenerateProtoTaskCollection} is a live collection, adding new tasks
         * to the project may cause concurrent modification issues, which are hard to debug.
         *
         * @param tasks Protobuf code generation tasks from {@code protobuf.generateProtoTasks}.
         */
        private void configureProtocTasks(GenerateProtoTaskCollection tasks) {
            var protocTasks = ImmutableList.copyOf(tasks.all());
            protocTasks.forEach(t -> {
                configureDescriptorSetGeneration(t);
                plugin.customizeTask(t);
            });
        }

        private static void configureDescriptorSetGeneration(GenerateProtoTask protocTask) {
            protocTask.setGenerateDescriptorSet(true);
            var options = protocTask.getDescriptorSetOptions();
            var descriptorSetFile = getDescriptorSetFile(protocTask);
            options.setPath(descriptorSetFile.getPath());
            options.setIncludeImports(true);
            options.setIncludeSourceInfo(true);
        }
    }
}
