---
slug: shared-library-lookup
branch: claude/shared-library-lookup-ccaa55
owner: claude
status: in-review
started: 2026-12-24
---

## Goal

Give Spine Gradle plugins one function in `gradle-plugin-api` that adds a dependency to a project
while respecting the version the project declares. It replaces three separate copies of the logic.
Also give them a common `addDependencies` option, so that the opt-out has the same syntax
and behavior.

## Context

- A part of prerequisite 1 of https://github.com/SpineEventEngine/summit/issues/11: plugins must
  not put the versions they were built with into the POMs of projects that declare other versions.
- The existing copies:
  - `time`: `TimeGradlePlugin.kt`, https://github.com/SpineEventEngine/time/pull/207
  - `core-jvm-compiler`: `ModuleOptions.kt`,
    https://github.com/SpineEventEngine/core-jvm-compiler/pull/165
  - `validation`: `ValidationGradlePlugin.kt`, on `master`
- The work was planned to start after both PRs are merged. Both were merged
  on 2026-12-24.
- Only `tool-base` changes here. Each plugin moves to the function later, in its own repository.
- The rule that optional Time modules follow the version of `spine-time` stays in the Time plugin.
- Opt-out flags were to stay in the plugins too. On 2026-12-24 the user asked to share
  `addLibraries`. Time and CoreJvm define it separately, with the same name, type, and default.
  Validation does not have it.
- The agreed name of the option is `addDependencies`, because it also covers test dependencies,
  such as `testlib`. Time and CoreJvm have to rename their `addLibraries`. No release has it yet.

## Proposed API

New files `DependencyOptions.kt` and `ProjectDependencies.kt` in the package
`io.spine.tools.gradle.lib`, with the internal `DependencyDeclarations.kt`:

```kotlin
public abstract class DependencyOptions {
    public abstract val addDependencies: Property<Boolean>
    init {
        addDependencies.convention(true)
    }
}

public fun Project.addDependencies(options: DependencyOptions, action: Project.() -> Unit)

public fun Project.addDependencyIfMissing(
    artifact: MavenArtifact,
    configuration: String,
    availableIn: String = configuration
)

public fun Project.findDeclaredVersion(module: Module, configuration: String): String?
```

### `DependencyOptions` and `addDependencies`

`DependencyOptions` is the base class for the options of a plugin that adds dependencies. Gradle
implements the property when it creates the options object. An interface would be able to declare
the property, but not its default value, so each plugin would have to repeat it. The constructor
has no parameters, so the options classes keep their own.

`addDependencies` runs the `action` after the project is evaluated, unless the option is `false`:

```kotlin
public abstract class TimeGradleExtension
@Inject constructor(project: Project) : DependencyOptions()

addDependencies(timeExtension) {
    addDependencyIfMissing(TimeLibrary.runtime, "implementation")
}
```

In build scripts: `spine.time.addDependencies = false` and
`spine.coreJvm.module.addDependencies = false`. Each option affects only what its plugin adds to
the code and the tests of the project. It does not affect tool classpaths, such as that of
the Spine Compiler. The KDoc must say so, and that declared dependencies are not added again.

### `addDependencyIfMissing`

1. Does nothing if `configuration` or `availableIn` has or inherits a declaration of
   the dependency. The declaration may have no version, so that a BOM provides it.
2. Otherwise, adds the dependency with the version constraint of the first versioned declaration
   found on the classpaths of the source sets. The source set of `configuration` goes first,
   then the others by name. All of `strictly`, `require`, `prefer`, and `reject` are kept.
3. Otherwise, adds the dependency with `artifact.version`.

Fails with a message naming the configuration and the project if a configuration is missing.

### `findDeclaredVersion`

Searches `configuration` and those it extends, then the source sets in the same order.
Returns `null` if there is no versioned declaration. The Time plugin needs it for its own rule:

```kotlin
val version = findDeclaredVersion(TimeLibrary.runtime.module, target) ?: artifact.version
addDependencyIfMissing(artifact.copy(version = version), target)
```

### What is a declaration

- Not declarations: platforms, dependencies only on artifacts with classifiers, and those only on
  capabilities other than that of the module itself, such as test fixtures.
- A project of the same build counts as a declaration in step 1, but never gives a version.
- Tool configurations, such as `ksp` or `spineCompiler`, are not searched unless passed to
  the function.

### When to call

`addDependencyIfMissing` and `findDeclaredVersion` work immediately, so call them in the action
passed to `addDependencies`. The action may also read other options of the plugin, which are
final by then.

### Several plugins in one project

- The lookup sees only declared dependencies, one module at a time. It does not see transitive
  dependencies or versions coming from a BOM. A project that declares only `spine-server` still
  gets `spine-time` and the Validation runtime at the versions recorded in their plugins.
- CoreJvm applies Validation and Time, and each of the three adds different modules. If two plugins
  add the same module, the first one to run wins: Gradle does not tell who declared a dependency.
- `CoreJvmPlugin` runs `TimeGradlePlugin().apply(project)` directly, so Time may be applied twice.
  The second run finds the dependency and does nothing.
- CoreJvm applies Validation inside its `afterEvaluate`. An action registered there still runs,
  after those registered earlier. Checked with a script under Gradle 9.9.4, not with the plugins.

### Limitations

Both were reproduced under Gradle 9.9.4, and are described in the KDoc.

- The lookup makes Gradle finalize the dependencies declared lazily. An `afterEvaluate` block that
  adds a dependency to a JVM test suite fails if it runs after the lookup. The code already merged
  in `time` and `core-jvm-compiler` reads the same configurations.
- A project of the same build does not count as a declaration if it sets its `group` in its own
  build script, and is evaluated after the project that depends on it.

## Plan

- [x] Agree on the API and the names with the user.
- [x] Agree on when to start: now, before the PR in `core-jvm-compiler` is merged.
- [x] Compare the final code of both PRs with this plan after they are merged.
- [x] Bump the version: `2.0.0-M2-SNAPSHOT.001` -> `.002`.
- [x] Implement `DependencyOptions.kt` and `ProjectDependencies.kt` with KDoc.
- [x] Add `DependencyOptionsSpec`: the default; the action runs after evaluation; the option set
      after the call is respected; no action if the option is `false`.
- [x] Add `ProjectDependenciesSpec`, using `ProjectBuilder`:
  - [x] Declared in the target, in an extended configuration, or in `availableIn`; versionless.
  - [x] Version from other configurations; order of source sets; versionless ones skipped.
  - [x] Target configurations other than `implementation`, such as `api`, find their source set.
  - [x] `strictly`, `prefer`, and several rejected versions are kept.
  - [x] Platforms, classifiers, test fixtures, own capability, and projects of the same build.
  - [x] Repeated calls for the same module; a call from a nested `afterEvaluate`.
  - [x] Tool configurations; fallback version; missing configuration; no source sets.
- [x] Add a stub plugin to `gradle-plugin-api-test-fixtures`, and `ProjectDependenciesIgTest`
      which runs real builds and checks the version and the scope in the generated POM,
      also with `addDependencies = false`.
- [x] Run `./gradlew build dokkaGenerate`.
- [x] Show the diff, and ask before committing.

## Settled by tests

- Gradle creates options classes that extend `DependencyOptions`, including nested ones,
  and the default value set in `init` works.
- `requestedCapabilities` detects test fixtures under Gradle 9.9.4.

## Effect on the plugins when they adopt the function

- `time`: platforms, variants, and projects of the same build no longer give a version.
- `core-jvm-compiler`: version constraints are kept. For the test library, the `test` source set
  is searched before `main`.
- `validation`: must call the function in `afterEvaluate`. It no longer adds a second entry,
  reads tool configurations, or copies a whole foreign dependency. Extending `DependencyOptions`
  would add a new option to it. This is a separate decision, because the plugin adds the runtime
  on purpose even if code generation is disabled.
- `time` and `core-jvm-compiler`: the options classes extend `DependencyOptions` instead of defining
  `addLibraries`. This also renames the option, so no separate rename is needed, unless a release
  comes first.

## Log

- 2026-12-24 — drafted; both PRs are open and await review. Waiting for the user's decision.
- 2026-12-24 — added `LibraryOptions` and `addLibraries` at the request of the user.
- 2026-12-24 — checked that a declaration with only `prefer(...)` has a version in Gradle 9.9.4.
- 2026-12-24 — the user approved the names `addDependencies` and `addDependencyIfMissing`.
- 2026-12-24 — the PR in `time` is merged with no changes to the logic. The one in
  `core-jvm-compiler` got `master` merged in, also with no changes to the logic. It is open.
- 2026-12-24 — the user asked to start before the PR in `core-jvm-compiler` is merged.
  Implemented; `./gradlew build dokkaGenerate` passes. Nothing is committed.
- 2026-12-24 — the PR in `core-jvm-compiler` is merged. Its final code is the one compared with
  this plan, so the implementation needs no changes.
- 2026-12-24 — the user approved committing and opening a PR.
- 2026-12-24 — addressed the pre-PR review; two limitations are now in the KDoc.
- 2026-12-25 — replaced "library" with "dependency", "module", or "artifact" at the request of
  the user. "Library" now means only the product to which a plugin belongs.
