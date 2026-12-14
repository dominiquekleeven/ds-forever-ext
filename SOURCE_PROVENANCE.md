# 1.0.0 Source Snapshot

## Ext.17 Polestar package pin

Polestar downloads from its official release at setup. It is not bundled in the APK.

| Field | Value |
| --- | --- |
| Repository | `fitzforge/polestar` |
| Tag | `v0.4.4.2` |
| Asset | `Polestar-0.4.4.2.zip` |
| Bytes | `96185201` |
| SHA-256 | `def673c031fddb5f36ef5943f252b413b8376e4a2375759114ad10c421aab9ec` |

The official release published this checksum on 1 December 2026. A local download matched it on 2 December 2026. The installer keeps the package's license files and SavedVariables. This record does not claim a hardware compatibility test.

## Original upstream snapshot

Prepared 2026-10-13 from the user's signed-off integration candidate
0be925c14f9c (MD5 d4e377b9ef7e667cb2a3d0f407140584, reported revision d7ed255f).
File-only export: no inherited Git objects, branches, reflogs or history.
The old private ds-forever repository is NOT this source or public history.
Public destination approved by the user: Jreese702/DS-Forever; this local tree
has no Git remote and does not create or publish that repository.

Companion and launcher Java/Kotlin production files are unchanged from the
accepted APK inputs. The changes for release preparation are build metadata,
repo-relative companion layout, explicit release signing, native bootstrap
portability, licence/README documentation, and DS-owned replacements for the
previous promotional banners/wallpaper. Native generator/runtime policy remains
the accepted 4M/ALGORITHM3 implementation.

CascLib source: 38a34665624b8775bb875274b36191b21c38d97b; included patch_casclib.py
and casc_jni.cpp. Rebuilt libcasc.so matches the accepted binary byte-for-byte.
Recast source: 6dc1667f580357e8a2154c28b7867bea7e8ad3a7; included generator/JNI.
Rebuilt libinteriors.so is identical to the accepted binary after excluding only
its build-ID note; the shipped binary is not rewritten to remove that note.

Original fetch_components.sh SHA-256:
78bfda279467f9f7f9c23d476c81cea9f1e3769ed3b26b47982170ca14143bd1.
Original components.sha256 SHA-256:
b2f139280749e08fdcf417820b06a36dcce764e30a4028528d892755ca0c163b.
Both remain unchanged. All four runtime archives are fetched/verified, ignored
from Git and inventoried in the APK; full-source/rights gaps are separately
listed in RELEASE_NOTICES.md and do not vanish because checksums match.

Private real-game fixtures, baseline images, review sheets, device logs,
credentials and extracted art are not included in this clean source snapshot.
The full D suite is run externally with a byte-matched private verification tree;
public builds need no game installation or private test corpus.

Public version 1.0.0/code 1000 is distinct from the accepted private 2.2.2/code 222
artifact. It requires its own exact-checksum installation/publication approval.
No main merge, push, publication or device operation is implied by this file.

## Third-party add-on pins (ThirdPartyAddons.kt), 2026-11-29

Not part of the source or the APK: downloaded on the device (and by DS Forever Desktop on the PC) from each
publisher's own release, pinned by tag, asset name, exact size and SHA-256 (GitHub's own asset digest, read from
api.github.com; QuestTrail's from the downloaded file, CurseForge publishes none). The Polestar 0.4.3.1, Spoken
3.13.2 (+ Quests 2.5.0 / Places 2.1.0 / Readables 2.3.0 / Bosses 1.0.0) and Manners 1.12.6 pins come from PR 628
by divinesitcom and were rechecked against the GitHub API on 2026-11-29. Manners moved to v1.15.6 on 2026-11-30 (test 1548); Polestar to v0.4.4.2 and Manners to v1.15.14 on 2026-12-03 (test 1573); Manners to v1.15.21 and Forever Loot Sparkles to v2.2.0 on 2026-12-06 (test 1604); Manners to v1.15.23 on 2026-12-07 (test 1606); Manners to v1.15.25 on 2026-12-08 (test 1610). Every pin is a plain release (no draft,
no prerelease); Forever Smart Graphics (test builds only) was the owner's pick of the prerelease v1.1.0-beta.3 until its plain v1.1.0 (2026-12-02). The release-time helper `tools/check_addon_pins.py` lists each pinned add-on's newest upstream
release (version, size, digest, licence) against the pin.

| Add-on | Version (tag) | Asset | Bytes | SHA-256 | Source | Licence |
|---|---|---|---|---|---|---|
| Polestar (was v0.4.3.1) | v0.4.4.2 | Polestar-0.4.4.2.zip | 96,185,201 | def673c031fddb5f36ef5943f252b413b8376e4a2375759114ad10c421aab9ec | github.com/fitzforge/polestar releases | GPL-3.0 (Polestar_Nav GPL-3.0-or-later), with its section 7 exceptions; its node spawn data MIT (Lvcid; Wuild), in its LICENSE-NODES.txt |
| Spoken | spoken/v3.13.2 | Spoken-3.13.2.zip | 72,638,495 | d3861be4c71648ed48de56e1bb62e127a3f140f4f7b275fa76c3182e398c4808 | github.com/rusty-key/spoken-wow releases | MIT (Rusty Key) |
| Spoken Quests | quests-audio/v2.5.0 | SpokenQuestsAudioAll-2.5.0.zip | 1,479,966,451 | bbe702b71f00f8c3586b6fd1c7d74ba67581449513b558627dfdc9787b0eb790 | github.com/rusty-key/spoken-wow releases | MIT (Rusty Key) |
| Spoken Places (was Zones) | places-audio/v2.1.0 | SpokenPlacesAudio-2.1.0.zip | 456,216,109 | dc61d74619f40d7f91fa2ab8e547046a43dadac82d6095e07dd82ea335196e4b | github.com/rusty-key/spoken-wow releases | MIT (Rusty Key) |
| Spoken Readables (was Books) | readables-audio/v2.3.0 | SpokenReadablesAudio-2.3.0.zip | 475,448,118 | 7ef8d681a54b8b36c3096763795d45ec85f086df1135a70668f9fe7695bebbfa | github.com/rusty-key/spoken-wow releases | MIT (Rusty Key) |
| Spoken Bosses (new, opt-in) | bosses-audio/v1.0.0 | SpokenBossesAudio-1.0.0.zip | 157,070,901 | 9d023d923bbf7894d0f92fec025ff99bbfb64cba42b86d1659874f422e1e71d6 | github.com/rusty-key/spoken-wow releases | MIT (Rusty Key) |
| Manners (was v1.15.23) | v1.15.25 | Manners-v1.15.25.zip | 20,661,874 | 212bc5e01c5baa97f912b3a338b33bcdf034535d83caba4c4cab42ab4b3470a5 | github.com/fpsacha/Manners releases (was CurseForge's CDN) | MIT (Sacha); bundled Ace3, LibStub, LibDataBroker, LibDBIcon, LibRangeCheck, LibSharedMedia (LGPL-2.1), and since 1.15.19 four fonts (Cinzel, Alegreya, MedievalSharp, IM Fell English; SIL OFL 1.1, each licence beside it in its Fonts folder), listed in its THIRD-PARTY-NOTICES.md |
| Forever Loot Sparkles (optional, off; was v2.1.0) | v2.2.0 | ForeverLootSparkles-v2.2.0-forever.zip | 28,288 | b546e46b0bc1c70c6bfd506678f1ac7e82fe1be8814e0aeba9d06d7fac437aec | github.com/svengabr/ForeverLootSparkles releases | GPL-3.0-or-later (Sven, "conoar" on CurseForge; LICENSE is the GPL-3.0 text) |
| Forever Smart Graphics (TEST BUILDS ONLY; was v1.1.0-beta.3) | v1.1.0 | ForeverSmartGraphics-v1.1.0.zip | 220,654 | c92a8a374c94d78d7aec61e018351fe27a5bfc626b2bb37bbd55984c1a8d7d7e | github.com/racha/forever-smart-graphics releases | MIT (HouseLegend) |
| QuestTrail (unchanged) | 3.2.1 | QuestTrail-3.2.1.zip | 7,656,314 | 3e1c72b7a159d2d895d8bee46c059d49c02fe0d54e3098b4abe5342fd98ad8b2 | CurseForge file CDN, file 9234965 | MIT (Krom) |

Forever Loot Sparkles (added 2026-11-30; CurseForge project 1729017, its .toc's X-Curse-Project-ID; the repo's README
names the author's CurseForge account, conoar): off until the player presses Install. It sets the game's CVar
outlineModeShowLootEffectWhenDisabled to 1 at login and after a graphics preset change; the game keeps that setting
after the add-on is removed (its card says how to switch it back). DS Forever writes no CVar for it. The pin is 2.0 or
newer on purpose: 1.2.0 - 1.3.1 changed the soft-target / interact-key settings (self-cast and interact key issues);
2.0.0 removed that. The SHA-256 is GitHub's digest and was recomputed from one download of the pinned zip.

Forever Smart Graphics (added 2026-12-01; CurseForge project 1812448, its .toc's X-Curse-Project-ID; by HouseLegend, MIT):
installed for everyone ONLY in a test build (an APK built with `tools/build_release.py --test-build`, BuildConfig.TEST_BUILD);
a release build never installs it by itself (since 2026-12-03 its Settings > Add-ons card offers Install there). The owner pinned the prerelease v1.1.0-beta.3 to measure it, then its plain
release v1.1.0 (2026-12-02, "Review and pin 1.1.0"). It writes the
game's graphics CVars (hidden engine ones too), the Target FPS switch and, with its FPS cap option, maxFPS / useMaxFPS
(render scale up to 200 %; never in combat); it sends nothing off the device. While it is installed and switched on with
its smart mode on, DS Forever's own frame limit steps aside (render size and low-memory graphics never do, since 2026-12-03). The
SHA-256 is GitHub's digest and was recomputed from one download of the pinned zip (the review of its Lua:
C:/dsf-work/thirdparty-review/fsg-1.1.0b3/REVIEW.md, and of 1.1.0 against it:
C:/dsf-work/thirdparty-review/fsg-1.1.0/REVIEW.md, on the build PC).

## Browser login helper (wow-session-bridge.exe), 2026-11-18

Source: `tools/wow-session-bridge/` = WoW Forever for Android
(jaredgei/wow-forever-android) at v2.4.5, commit
aba66f9c54bf16b4b7440af2e452232f8fc2caea, every file byte-identical to
upstream's blob (git hash-object checked), plus DS Forever's `build_dsf.sh`
and `wow-session-bridge.sha256`. Upstream's prebuilt helper (8e7585fb, later
dropped by upstream in 1f2446b) is NOT used, run or copied.

Toolchain: LLVM-MinGW 20261104 (Clang 23.1.5, ARM64 Windows UCRT), official
release https://github.com/mstorsjo/llvm-mingw/releases/tag/20261104:
- llvm-mingw-20261104-ucrt-x86_64.zip (Windows host, used by build_dsf.sh
  under Git Bash): SHA-256
  552191b5754c49a5a20723276a6fc56541ea1922c4c50b7b669022333fc1b40f
  (matches GitHub's published asset digest).
- llvm-mingw-20261104-ucrt-ubuntu-22.04-x86_64.tar.xz (upstream's pin in its
  release workflow): SHA-256
  919380403de87dca3c581c2053230cd298af5e891286628ba0613b7fed370926
  (matches upstream's pin and GitHub's digest); cross-check build in WSL.

Output: `app/src/main/assets/wow-session-bridge.exe` (git-ignored, as
upstream), 0098d642a594d5a541537c3c1a96b5bc317227efb961267d5c3b8cc740d3af51.
The Windows build, a repeat Windows build and the Linux/WSL build with
upstream's pinned toolchain are byte-identical, and equal to the hash
upstream's own v2.4.5 release CI printed for this source (run 44308379224,
head aba66f9c). The portable C protocol tests (`test.sh`) pass. The app build
refuses any helper with other bytes (`checkSessionBridge`, app/build.gradle.kts).
Rebuild: `sh tools/wow-session-bridge/build_dsf.sh` (Git Bash).

## DNS shim (libgamenative_dns_v4mapped.so), 2026-11-20

Source: `app/src/main/cpp/gamenative_dns_v4mapped.c`. The prebuilt
`app/src/main/jniLibs/arm64-v8a/libgamenative_dns_v4mapped.so` is committed
(not built by Gradle). The gethostbyname()/gethostbyname_r() overrides are
from WoW Forever for Android v2.4.3, commit
17c46d533d88e4bb7567a70e196e6be40b862635 (from jaredgei/wow-forever-android#85
by @Demineo04), adapted to DS Forever's WOWFOREVER_HOSTNAME.

Rebuild (Git Bash, NDK 27.2.12479018; the same command reproduces the
previous committed .so byte-for-byte from its source,
af9a7fd5dd986e26beb41903e075623b57afe57a3048831862b49e7e7b3f9e49):

    T=$LOCALAPPDATA/Android/Sdk/ndk/27.2.12479018/toolchains/llvm/prebuilt/windows-x86_64/bin
    O=app/src/main/jniLibs/arm64-v8a/libgamenative_dns_v4mapped.so
    $T/aarch64-linux-android26-clang -shared -O2 -fPIC -Wl,-z,max-page-size=16384 \
        -o $O app/src/main/cpp/gamenative_dns_v4mapped.c -ldl
    $T/llvm-strip --strip-unneeded $O

Output: fe752fbd6a2584c37920698719f70c8c3f0f74566025da4ba4d781d88079a00e.
Host test: `wsl -e sh tools/dns-shim/test.sh` (Linux/glibc, LD_PRELOAD).

## Idle-memory page-out (libdsf-pageout.so, NativeHeap.pageOutSelf), 2026-11-23

Sources: `dsforever/src/main/jni/dsf/dsf_pageout.h`, `dsf_pageout_hook.c` and the
page-out half of `dsf_heap.c`; `companion/.../PageOut.kt`. DS Forever's own
code, written from the Linux man pages madvise(2) (MADV_PAGEOUT), mincore(2) and
proc(5). The idea (a process paging out its own idle memory into the device's
existing zram on request) was seen in DroidDeck (GPL-3.0); none of DroidDeck's
code or text is used. A few design choices match its published description
(SIGURG installed only while at its default, 1 MiB chunks, 32 MiB per request,
chunks that come straight back skipped for a while); the code differs throughout
(sigqueue with our own value, mincore instead of pagemap, no worker thread, an
allow list of Wine helpers, our own request and answer files). Built from source by the dsforever ndkBuild
(no prebuilt binary is committed). Host tests: `wsl -e bash tools/pageout/test.sh`.

The game client's cold-only mode (the user's pick 2026-11-23, "Yes, carefully"; `dsf_pageout.h` po_g_run,
`dsf_pageout_hook.c` po_gserve, `dsf_heap.c` pageOutSignalGame, `companion/.../GamePageOut.kt`) is DS Forever's own
code from the same man pages plus rt_tgsigqueueinfo(2). DroidDeck's published description also trims the game's cold
memory with a cap per pass (256 MiB), a critical level at half its floor and a 10 s spacing; those numbers match
(and unlike DroidDeck, ours never drops the cold-only check when memory is critical), the rest differs (a two-step probe-and-commit idle check with mincore instead of a single trim, our own request file and
answer line, the request sent to an idle thread of the game, the character select trigger from DS Forever's own
signals). No DroidDeck code or text is used.

WHAT THE LIBRARY DOES INSIDE THE GAME'S PROCESS (the ToS note): it reads `/proc/self/maps` (address ranges and their
kinds), `/proc/self/cmdline` and `/proc/self/comm` (to know it is the game client), asks mincore(2) which of its own
pages are resident and calls madvise(MADV_PAGEOUT) on its own private anonymous ranges, then writes one answer line to
DS Forever's private folder. It never reads or writes the game's memory contents, never hooks, patches or calls a game
function and looks up no game symbol; its only entry points are its constructor and a SIGURG handler that serves only
DS Forever's own signal value. The kernel brings every paged-out page back unchanged on its next touch.

## Proton without its 32-bit Windows files, 2026-11-20

The shipped `proton-11.0-90624-arm64ec.wcp` is the pinned original (tools/components.sha256, unchanged, still fetched and
checked by the unchanged tools/fetch_components.sh) rewritten by `tools/trim_proton_i386.py`, a port of WoW Forever for
Android v2.4.4 commit 55b0bd234c3af27f9c157936589c999f4805025a (issue #89). It drops the 1012 files of
lib/wine/i386-windows (the directory entry stays) and the 49 32-bit PE files of prefixPack.txz; every other entry is copied
with the same order, permissions and links. 125,790,679 B -> 64,738,601 B.

Trimmed SHA-256, pinned in tools/components-trimmed.sha256 and checked by tools/build_release.py (which refuses the
untrimmed original): 4512cd6dd092e038d99a8856076a7a339dab81499135d85e74db3cad2ef4614a. Made on Windows with Python 3.13.3
and the zstandard module 0.25.0 (level 19, single-threaded); two runs were byte-identical. Another zstd/xz build may give
other bytes: the release check then fails and the pin must be renewed from a verified run.

## GNAudio sound path (gnaudio-guest-20261130.tzst), 2026-12-05

DS Forever rebuilt this payload on 14 December 2026 from unmodified public source at
`fae5e10ab9ca3983d982de4d0f89fe451577049e`, https://github.com/GameNative/gamenative-audio (LGPL-2.1-or-later).
This replaces the upstream prebuilt whose exact source revision was not verified.

Payload SHA-256: `292003acac2c89f6f5cb462c804e5185733e1e77685e5530c50b99f6e2d2e72a` (203,740 B).
The plugin is AArch64 bionic, with 16 KB-aligned LOAD segments and no TEXTREL.
Its SHA-256 is `4210c0559e11ce35ddfd62cd11269cb2cd351994003df9dd2888268bc628add6` (456,360 B).
The ALSA config is unchanged. Host tests and the upstream payload check passed.

The exact source archive, licence texts, and build receipt are in `licenses/gnaudio/`.
The release also attaches `gamenative-audio-fae5e10-source.tar.gz`.
See `licenses/gnaudio/BUILD-RECEIPT.txt` for commands, toolchains, and hashes.
