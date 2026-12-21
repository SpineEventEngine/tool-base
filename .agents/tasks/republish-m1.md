---
slug: republish-m1
branch: claude/gifted-sinoussi-af7842
owner: claude
status: in-progress
started: 2026-12-21
related-memories:
  - plugin-portal-first-release
---

## Goal
`2.0.0-M1` is published from one commit of `master` to Artifact Registry, GitHub
Packages and the Gradle Plugin Portal, and is attested. `master` keeps the version
`2.0.0-M1`, and the cause of the failed publication is fixed.

## Context
- [Run 50878291830][run] published `2.0.0-M1` from `57f51c25`. All 22 publications
  reached both Maven repositories. The Plugin Portal accepted `io.spine.root` and
  `io.spine.settings`, and rejected `io.spine.artifact-meta`,
  `io.spine.descriptor-set-file` and `io.spine.generated-sources`: "The provided
  tag(s) 'gradle' are forbidden. All forbidden tags are: 'gradle', 'plugin'."
  The failed `publish` job skipped the attestation.
- The Portal checks the tags only on upload, and `publishPlugins` is disabled for
  snapshots, so `2.0.0-M1` was the first upload these modules ever made.
- A fix that keeps the version is locked out three times:
  `publicationState` fails on a version published from another commit;
  `checkVersionIncrement` fails on a version that is published, and on one that does
  not increment the base; the Portal rejects a second upload of the root plugins.
- Decided with the owner (2026-12-21): no version bump; remove `2.0.0-M1` from the
  Maven repositories and publish it anew; keep the two plugins the Portal already
  has, and skip their upload. Their Portal JARs then differ from the Maven ones by
  the `Build-Timestamp` of the manifest, so the attestation does not cover them.
- The jars are not reproducible, hence every file of the version changes its bytes.

[run]: https://github.com/SpineEventEngine/tool-base/actions/runs/50878291830

## Plan
- [x] Drop the `gradle` tag from `jvm-tool-plugins` and `protobuf-setup-plugins`.
- [x] Stop the description of `io.spine.generated-sources` from expanding
      `$projectDir` into the path on the build machine.
- [x] Skip `:gradle-root-plugin:publishPlugins` for exactly `2.0.0-M1`.
- [x] Temporary, in the `buildSrc` copy of this repository: let the base comparison
      of `checkVersionIncrement` accept an unchanged `2.0.0-M1`. The next
      `./config/pull` removes it.
- [x] Add `checkPluginTags` to `module.gradle.kts`, required by `check`.
- [x] Owner: remove `2.0.0-M1` of the 22 publications from Artifact Registry
      (`releases`) and from GitHub Packages, before the CI of the pull request runs.
- [x] Owner: `publishPlugins --validate-only` for the two fixed modules, with
      the Portal credentials.
- [ ] Merge; the `Publish` run uploads and attests the version.
- [ ] Follow-up in `config`: validate the Portal publication before any upload.

## Log
- 2026-12-21 — analysed the run; plan agreed with the owner; implementation started.
- 2026-12-21 — implemented. Verified: `IncrementGuardTest` green in
  `buildSrc`; `check` of the three plugin modules green (55 tests); `checkPluginTags`
  fails on an injected `gradle` tag; `:gradle-root-plugin:publishPlugins` is disabled
  and the other two are enabled; a simulated `Version Guard` run passes the base
  comparison and fails only on "already published", in 17 modules.
- 2026-12-21 — not run locally: the full `./gradlew build`. The `publish-version-gate`
  hook blocks it on a branch that keeps the version of the base, by design. The
  required `Build on Ubuntu` and `Build on Windows` checks run it on the pull request.
- 2026-12-21 — `Ensure license reports are updated` will be red on the pull request:
  with the version unchanged, `docs/dependencies/pom.xml` does not change. The check
  is not required for the merge.
- 2026-12-21 — pull request #210 opened by the owner.
- 2026-12-21 — the owner's dry run on this branch, with the keys of CI:
  `publishPlugins --validate-only` passes for `jvm-tool-plugins` and for
  `protobuf-setup-plugins`. For `jvm-tool-plugins` it fails with the `gradle` tag
  put back, so the validation covers tags. Nothing was uploaded: the Portal still
  has no version of the three plugins. An earlier run in a checkout at
  `2.0.0-SNAPSHOT.460` passed with the task disabled, and proved nothing.
- 2026-12-21 — the owner's probe of `:gradle-root-plugin:publishPlugins
  --validate-only`, with the skip for `2.0.0-M1` taken out for the run: the Portal
  answers "Plugin: 'io.spine.root', version: '2.0.0-M1' exists already". The skip is
  needed: without it, the `Publish` run would fail at this task.
- 2026-12-21 — the owner removed `2.0.0-M1` from both Maven repositories. Confirmed:
  none of the 22 publications has the version in Artifact Registry or in GitHub
  Packages. Until the `Publish` run, the version resolves from neither. The
  `Check version increment` job of the pull request, run anew, passes: the three
  required checks are green on `9960836e`.
