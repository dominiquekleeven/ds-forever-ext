"""Guard the parallel release boundary without adding a YAML dependency."""
from pathlib import Path
import re
import unittest


WORKFLOW = (Path(__file__).resolve().parents[1] /
            ".github/workflows/android-release.yml").read_text()
JOBS = dict(re.findall(r"^  (\w+):\n(.*?)(?=^  \w+:\n|\Z)",
                       WORKFLOW.split("\njobs:\n", 1)[1], re.M | re.S))


class ParallelReleaseTest(unittest.TestCase):
    def test_publication_requires_both_successful_parallel_jobs(self):
        self.assertEqual({"tests", "build", "release"}, set(JOBS))
        for job in ("tests", "build"):
            self.assertNotRegex(JOBS[job], re.compile(r"^    needs:", re.M))
            self.assertNotIn("continue-on-error:", JOBS[job])
        self.assertIn("    needs: [tests, build]\n", JOBS["release"])
        self.assertNotIn("always()", JOBS["release"])
        self.assertNotIn("!cancelled()", JOBS["release"])

    def test_tests_and_diagnostics_stay_out_of_signing_job(self):
        for command in (":app:testModernDebugUnitTest", ":dsforever:testDebugUnitTest",
                        "companion/tools/test_questie_replacement.py",
                        "companion/tools/test_navigation.py", "companion/tools/test_bottom_route.py",
                        "companion/tests/test_game_fps.py", "companion/tools/test_focus_menu.py",
                        "companion/tools/test_logout_save.py", "*NativeMenuOwnershipTest",
                        "*LogoutSavedVariablesTest"):
            self.assertIn(command, JOBS["tests"])
            self.assertNotIn(command, JOBS["build"])
        self.assertNotIn("secrets.", JOBS["tests"])
        for artifact in ("menu-ui-screenshots", "test-reports"):
            self.assertRegex(JOBS["tests"],
                             rf"if: always\(\)\n        with:\n          name: {artifact}\n")

    def test_candidate_keeps_pinned_bootstrap_and_signing_cleanup(self):
        for job in ("tests", "build"):
            self.assertIn("run: bash tools/ci_bootstrap.sh", JOBS[job])
        self.assertIn("WC_KEY_ALIAS: ds-forever-ext", JOBS["build"])
        self.assertIn(":app:assembleModernRelease", JOBS["build"])
        self.assertIn("run: python3 tools/ci_package.py", JOBS["build"])
        self.assertIn('if: always()\n        run: rm -f "$RUNNER_TEMP/ext-release.p12"',
                      JOBS["build"])

    def test_test_resources_are_bounded_without_changing_the_signing_job(self):
        self.assertEqual(2, JOBS["tests"].count("--init-script tools/test-resources.gradle"))
        self.assertEqual(2, JOBS["tests"].count("-Xmx2560m"))
        self.assertNotIn("--init-script", JOBS["build"])
        limits = (Path(__file__).resolve().parent / "test-resources.gradle").read_text()
        for setting in ("maxHeapSize = '2g'", "maxParallelForks = 1", "forkEvery = project.path == ':app' ? 1 : 0"):
            self.assertIn(setting, limits)
        app = (Path(__file__).resolve().parents[1] / "app/build.gradle.kts").read_text()
        self.assertEqual(["2g"], re.findall(r'it\.maxHeapSize\s*=\s*"([^"]+)"', app))
        self.assertIn('keepDebugSymbols += "**/libvulkan_renderer.so"', app)

    def test_actions_use_reviewed_node24_versions_and_keep_warning_annotations(self):
        expected = {
            "actions/checkout": "v7.0.1", "actions/setup-java": "v6.3.0",
            "actions/setup-python": "v7.1.0", "actions/upload-artifact": "v7.0.2",
            "actions/download-artifact": "v8.0.2", "gradle/actions/setup-gradle": "v5.0.2",
        }
        for action, version in re.findall(r"uses: ([\w/-]+)@([^\s]+)", WORKFLOW):
            self.assertEqual(expected[action], version)
        self.assertEqual(2, WORKFLOW.count("problem-matcher: true"))

    def test_native_bootstrap_selects_the_installed_pinned_cmake(self):
        bootstrap = (Path(__file__).resolve().parent / "ci_bootstrap.sh").read_text()
        self.assertIn('export CMAKE="$ANDROID_HOME/cmake/3.22.1/bin/cmake"', bootstrap)
        self.assertIn('test -x "$CMAKE"', bootstrap)
        for job in ("tests", "build"):
            self.assertIn('"cmake;3.22.1"', JOBS[job])

    def test_new_builds_require_android13_and_keep_sdk36(self):
        root = Path(__file__).resolve().parents[1]
        app = (root / "app/build.gradle.kts").read_text()
        library = (root / "dsforever/build.gradle.kts").read_text()
        for config in (app, library):
            self.assertEqual(["33"], re.findall(r"^\s*minSdk\s*=\s*(\d+)", config, re.M))
            self.assertIn("compileSdk = 36", config)
        self.assertIn("targetSdk = 36", app)

    def test_cleanup_and_launch_regressions_stay_in_release_gates(self):
        for name in ("BootingSplashViewTest", "ProblemReportTest", "OptStringOrNullTest",
                     "ChooserGridRoomTest", "WaterDepthTest"):
            self.assertIn(f"--tests '*{name}'", JOBS["tests"])
        self.assertIn("BOOT_SPLASH_SHOTS_DIR: ${{ runner.temp }}/ds-ext-menu-shots", JOBS["tests"])

    def test_selected_backports_and_polestar_pin_stay_in_release_gates(self):
        for name in ("StartScreenHeapTest", "LauncherSetupHardenTest", "PauseDupTest",
                     "BagsCursorTest", "InteractFieldKbdTest", "DependencyPolestarTest",
                      "PolestarCardLineTest", "PolestarStartedGuideTest",
                      "PolestarManualTrackWinsTest", "MailRowTest", "MailAhI179Test", "ConfigPlayerWinsTest"):
            self.assertIn(f"--tests '*{name}'", JOBS["tests"])
        for script in ("test_polestar_tab.py", "test_polestar_step.py", "test_polestar_skip.py"):
            self.assertIn(f"tools/{script}", JOBS["tests"])
        self.assertIn("Polestar-0.4.4.2.zip", JOBS["tests"])
        self.assertIn("def673c031fddb5f36ef5943f252b413b8376e4a2375759114ad10c421aab9ec", JOBS["tests"])
        self.assertIn('test -s "$POLESTAR_SRC/Polestar.toc"', JOBS["tests"])
        self.assertIn("companion/tools/test_polestar_package.py", JOBS["tests"])
        self.assertIn("tools/test_hud_switches.py", JOBS["tests"])
        for script in ("test_polestar_own_hide", "test_quests_focus", "test_res_popup"):
            self.assertIn(f"tools/{script}.py", JOBS["tests"])

    def test_tomtom_uses_the_same_version_specific_source_in_setup_and_ci(self):
        registry = (Path(__file__).resolve().parents[1] /
                    "companion/app/src/main/java/com/jrees/wowcompanion/ThirdPartyAddons.kt").read_text()
        pin = registry.split("val TOMTOM = Addon(", 1)[1].split("\n\n", 1)[0]
        url = "https://mediafilez.forgecdn.net/files/9493/883/TomTom-v4.4.1-release.zip"
        checksum = "68a93f8dfa4ecd3cafe28b0999b47ee62e65f0096b5e5982e6725ba83c10bffc"
        for source in (pin, JOBS["tests"]):
            self.assertIn(url, source)
            self.assertIn(checksum, source)
            self.assertNotIn("cdn.wowinterface.com/downloads/file7032", source)
        self.assertIn('version = "v4.4.1-release"', pin)
        self.assertIn("11_790_690L", pin)

    def test_release_checks_loading_and_packages_the_audio_source(self):
        for name in ("SoundPathTest", "LoadingMathTest", "RendererFreezeLocksTest"):
            self.assertIn(f"--tests '*{name}'", JOBS["tests"])
        packaging = (Path(__file__).resolve().parent / "ci_package.py").read_text()
        for check in ("Packaged renderer does not match", "Packaged GNAudio payload does not match",
                      "GNAudio source archive does not match", "shutil.copy2(audio_source, out / audio_source.name)"):
            self.assertIn(check, packaging)


if __name__ == "__main__":
    unittest.main()
