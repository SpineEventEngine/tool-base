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

import org.gradle.api.Action;
import org.gradle.api.Project;

import java.util.Collection;
import java.util.Deque;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.collect.Lists.newLinkedList;

/**
 * A utility class for working with the Gradle project hierarchy.
 */
public final class ProjectHierarchy {

    /** Prevents instantiation of this utility class. */
    private ProjectHierarchy() {
    }

    /**
     * Applies the given action to all the available projects in the hierarchy defined by the given
     * root project.
     *
     * <p>The action is applied in the breadth-first order from the root project to the subprojects.
     *
     * @param rootProject
     *         {@linkplain Project#getRootProject() the root project} of a Gradle project hierarchy
     * @param action
     *         the action to apply to each project in the hierarchy
     */
    public static void applyToAll(Project rootProject, Action<Project> action) {
        checkNotNull(rootProject);
        checkNotNull(action);
        checkArgument(rootProject.equals(rootProject.getRootProject()),
                      "The passed project `%s` is not a root project.",
                      rootProject.getPath());
        action.execute(rootProject);
        Deque<Project> subprojects = newLinkedList(directChildren(rootProject));
        while (!subprojects.isEmpty()) {
            var current = subprojects.poll();
            checkNotNull(current);
            action.execute(current);
            subprojects.addAll(directChildren(current));
        }
    }

    /**
     * Obtains the direct children of the given project.
     */
    private static Collection<Project> directChildren(Project project) {
        return project.getChildProjects()
                      .values();
    }
}
