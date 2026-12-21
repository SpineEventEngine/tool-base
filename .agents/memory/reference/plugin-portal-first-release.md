---
name: plugin-portal-first-release
description: The Gradle Plugin Portal validates a plugin only on upload, which snapshots skip, so the first milestone is its first test; the tags `gradle` and `plugin` are forbidden.
metadata:
  type: reference
  since: 2026-12-21
---

The Gradle Plugin Portal checks the metadata of a plugin on its server, and only
when a version is uploaded. The plugin modules disable `publishPlugins` for
snapshot versions, so nothing declared in a `gradlePlugin { }` block is checked
until the first milestone or release.

Confirmed 2026-12-21: the first publication of `2.0.0-M1` uploaded every Maven
publication, and then failed in `publishPlugins` of `jvm-tool-plugins` and
`protobuf-setup-plugins` with "The provided tag(s) 'gradle' are forbidden. All
forbidden tags are: 'gradle', 'plugin'." The tags had been declared for 18 months.
The same publication carried a plugin description in which `$projectDir` was
expanded to the path on the CI runner.

**Why:** the rejection arrives after the Maven uploads, which are immutable. The
version is then published, but not attested, and no re-run can complete it: it
has to be removed from the Maven repositories and published anew.

**How to apply:** `checkPluginTags` (see `module.gradle.kts`) fails `check` on
a forbidden tag. Before the first non-snapshot version, and after editing
a `gradlePlugin { }` block, read the descriptions the build would send, and run
`./gradlew publishPlugins --validate-only` with the Portal credentials under
a non-snapshot version. The flag asks the Portal to validate the plugins and
uploads nothing. It reports a forbidden tag: confirmed 2026-12-21, when it
accepted `io.spine.artifact-meta` at `2.0.0-M1` and rejected the same plugin
with the tag `gradle` put back. Two traps:

- Under a snapshot version `publishPlugins` is disabled, so the run passes
  having checked nothing. Add `--console=plain` and look for the task without
  `SKIPPED`.
- The flag applies only to the task named before it. Repeat it after each task
  path, or a task without it uploads for real.

The keys are those of CI: `.github/keys/gradle-plugin-portal.secret.properties.gpg`,
which `config` distributes, decrypted with the passphrase kept in the
organization secret `GRADLE_PORTAL_CREDENTIALS_KEY`. Without them the task fails
with "Missing publishing keys".

The Portal rejects a second upload of a version, and the validation reports
that too: for `io.spine.root` at `2.0.0-M1` it answered "Plugin: 'io.spine.root',
version: '2.0.0-M1' exists already" (2026-12-21). A repeated run of a version
therefore has to disable `publishPlugins` for the plugins the Portal already has.
The owner can delete a version from the page of the plugin within 7 days of its
publication.
