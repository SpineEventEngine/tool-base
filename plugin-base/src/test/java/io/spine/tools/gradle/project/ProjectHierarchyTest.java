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

import com.google.common.testing.NullPointerTester;
import io.spine.testing.UtilityClassTest;
import io.spine.tools.gradle.testing.NoOp;
import org.gradle.api.Action;
import org.gradle.api.Project;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static com.google.common.collect.Sets.newHashSet;
import static com.google.common.truth.Truth.assertThat;
import static io.spine.testing.Assertions.assertIllegalArgument;
import static io.spine.tools.gradle.project.ProjectHierarchy.applyToAll;
import static io.spine.tools.gradle.testing.NoOp.action;

@DisplayName("`ProjectHierarchy` should")
class ProjectHierarchyTest extends UtilityClassTest<ProjectHierarchy> {

    ProjectHierarchyTest() {
        super(ProjectHierarchy.class);
    }

    @Override
    protected void configure(NullPointerTester tester) {
        super.configure(tester);
        tester.setDefault(Project.class, newProject("some-name"))
              .setDefault(Action.class, NoOp.action());
    }

    @Test
    @DisplayName("traverse hierarchy in bf ordering")
    void traverseHierarchyInBfOrdering() {
        var root = newProject("root");

        var sub1 = withParent(root, "sub1");
        var sub2 = withParent(root, "sub2");

        var subsub1 = withParent(sub1, "subsub1");
        var subsub2 = withParent(sub1, "subsub2");

        Set<Project> visited = newHashSet();
        ProjectHierarchy.applyToAll(root, project -> {
            assertThat(visited).doesNotContain(project);
            for (var child : project.getSubprojects()) {
                assertThat(visited).doesNotContain(child);
            }
            visited.add(project);
        });

        assertThat(visited).containsExactly(root, sub1, sub2, subsub1, subsub2);
        assertThat(visited).hasSize(5);
    }

    @Test
    @DisplayName("not accept non root projects")
    void notAcceptNonRootProjects() {
        var project = newProject("root");
        var sub = withParent(project, "sub");
        assertIllegalArgument(() -> applyToAll(sub, action()));
    }

    private static Project newProject(String name) {
        return ProjectBuilder.builder()
                .withName(name)
                .build();
    }

    private static Project withParent(Project parent, String name) {
        return ProjectBuilder.builder()
                .withName(name)
                .withParent(parent)
                .build();
    }
}
