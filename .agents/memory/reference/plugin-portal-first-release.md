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
a non-snapshot version. Gradle documents the flag as validating without
an upload; whether it reports a forbidden tag is not verified here. The Portal
rejects a second upload of a version. The owner can delete a version from the
page of the plugin within 7 days of its publication.
