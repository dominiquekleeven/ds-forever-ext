# Build DS Forever Ext

## GitHub Actions

Run **Android test release** from the Actions tab. A successful manual run produces the `ds-forever-ext-apk` artifact. The artifact holds the APK, `SHA256SUMS`, signing certificate details and a build receipt.

Select **publish** to publish the verified APK directly from Actions after all gates pass. This avoids a local download and re-upload of the large APK. Leave it off for an artifact-only test build.

A push of a tag such as `v1.0.37-ext.2` builds, tests and publishes a prerelease. Do these steps in order:

1. Update `versionName` in `app/build.gradle.kts`.
2. Increase `versionCode` in the same file.
3. Push the tag.

The tag and `versionName` must match. Keep the `DS-Forever-<version>.apk` asset name. The Ext updater uses it.

The workflow has three jobs:

- `tests` runs the JVM test suites and the Lua and manifest checks.
- `build` makes the signed candidate APK.
- `release` runs only for a tag or a manual run with **publish**. It needs `tests` and `build` to pass.

The `tests` and `build` jobs run in parallel. Publication requires both to pass.

The pending workflow dependency updates need a new CI run. The verified Ext.13 release uses commit `fb53fafb`.

The repository must have these Actions secrets:

| Secret | Value |
| --- | --- |
| `EXT_KEYSTORE_BASE64` | Base64-encoded fork PKCS12 signing keystore |
| `EXT_KEYSTORE_PASSWORD` | Keystore and key password |

The signing alias is `ds-forever-ext`. Preserve the existing signing key. A new key cannot update installed Ext builds. Never use the original DS Forever key. Do not commit keys or put passwords in workflow commands.

The release gate requires this public signing certificate SHA-256:

```text
2703b1fd09c7dc3fa45e9e8235771bb6bf78a10d0644d976c3cc8302573c1b3e
```

## Local build

New builds require Android 13 (API 33) or newer to install. The compile SDK and target SDK remain 36.

Use JDK 17, Python 3, Ninja and the Android SDK. Install SDK platform 36, build-tools 36.1.0, NDK 27.2.12479018 and SDK CMake 3.22.1. Set `ANDROID_HOME`.

```bash
bash tools/ci_bootstrap.sh
bash gradlew :app:assembleModernDebug
```

The bootstrap downloads the four hash-pinned upstream runtime archives. It builds CascLib, Recast, Whisper and the browser-login helper. It also restores the pinned Moonlight static dependencies. Game files and accounts are not build inputs.

### Debug versus signed builds

A local debug build uses the local debug key when `WC_KEY*` is unset. It needs no signing secret. Do not install a debug build over a signed release.

A signed release build needs the upstream `WC_KEY*` environment variables. Supply `WC_KEYSTORE`, `WC_KEYSTORE_PASS`, `WC_KEY_ALIAS` and `WC_KEY_PASS`. The CI `build` job sets them from the Actions secrets. It writes the keystore to `$RUNNER_TEMP` and removes it at job end.

### Bounded local JVM tests

Local unit tests run on the JVM. They do not need the Android toolchain beyond the SDK, and they do not need a signed build or the signing key.

Test classes can exhaust the memory of a build host. Limit them with the `tools/test-resources.gradle` init script. It sets `maxHeapSize '2g'` and `maxParallelForks 1` for every `Test` task. Android tests use a new process for each class. Pure JVM tests reuse one process. Use the script for a full test run and for a single filtered run:

```bash
bash gradlew --no-daemon --no-configuration-cache --max-workers=1 \
  --init-script tools/test-resources.gradle \
  -Dorg.gradle.parallel=false '-Dorg.gradle.jvmargs=-Xmx2560m -Dfile.encoding=UTF-8' \
  -Pkotlin.compiler.execution.strategy=in-process \
  :app:testModernDebugUnitTest --tests '*WowGpuDriversTest'
```

Give the `init` script to every test job. `tools/test_ci_workflow.py` asserts that the `build` job does not use it.

## Release checks

The workflow runs driver import and selection tests, independent FPS measurement and counter-action tests, Questie migration and menu tests, Ext version and update tests, Lua 5.1 compilation and the add-on manifest check. It also checks APK signing, package identity, runtime archive hashes, required native libraries, post-R8 native callbacks and the upstream game-art exclusion gate.

Ext.17 also checks the selected memory, installer, Bags, and mail fixes. The Polestar checks download the exact pinned official package and verify its SHA-256. `POLESTAR_SRC` points to its unpacked `Polestar` folder. `POLESTAR_BUNDLE_ZIP` points to its ZIP. These checks cover the guide API names and the bottom-screen settings bridge. The package is a test input, not an APK asset.

Ext.18 adds gates for Polestar Hide ownership, manual quest tracking, mailbox rows, player graphics choices, and corpse recovery. It keeps the Ext.17 package pins and release gates.

Ext.19 adds the reviewed upstream 1.0.53 feature gates and the loading cost check. The signed APK gate also checks the rebuilt renderer and Direct audio payload hashes. The release includes the matching GNAudio source archive.

### Ext.19 native inputs

`bash tools/build-vulkan-renderer.sh` builds the modern renderer with pinned public dependencies. Add `--install` to replace the tracked renderer binary after review. The script uses an out-of-tree source copy. It omits the unrelated inherited `winlator` target, whose source files are absent.

The Direct audio payload is built from unmodified public GNAudio revision `fae5e10ab9ca3983d982de4d0f89fe451577049e`. See `licenses/gnaudio/BUILD-RECEIPT.txt` for the toolchain and commands. The exact source archive is in the same directory. Release packaging checks its hash and attaches it beside the APK.

These checks do not prove that a driver or the game works on an AYN Thor. Test on hardware before treating a build as stable. See [test instructions](RELEASE_EXT.md).
