"""Check release receipts and reject changed native or source inputs."""
import json
from pathlib import Path
import shutil
import tempfile
import unittest
from unittest.mock import patch
import zipfile

import ci_package


class ReleaseInputsTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        source_root = Path(__file__).resolve().parents[1]
        self.renderer = "app/src/modern/jniLibs/arm64-v8a/libvulkan_renderer.so"
        self.audio = "app/src/main/assets/gnaudio-guest-20261130.tzst"
        self.source = "licenses/gnaudio/gamenative-audio-fae5e10-source.tar.gz"
        for name in (self.renderer, self.audio, self.source):
            target = self.root / name
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(source_root / name, target)
        (self.root / "app/build.gradle.kts").write_text(
            'versionCode = 1539\nversionName = "1.0.53-ext.19"\n')
        dns = self.root / ".bootstrap/dns/libgamenative_dns_v4mapped.so"
        dns.parent.mkdir(parents=True)
        dns.write_bytes(b"dns fixture")
        self.apk = self.root / "app/build/outputs/apk/modern/release/test.apk"
        self.apk.parent.mkdir(parents=True)

    def package(self, changed=None):
        entries = {"lib/arm64-v8a/" + name: b"native fixture" for name in
                   ("libcasc.so", "libinteriors.so", "libdsfwhisper.so", "libdsf-moonlight.so")}
        entries.update({
            "lib/arm64-v8a/libgamenative_dns_v4mapped.so": b"dns fixture",
            "lib/arm64-v8a/libvulkan_renderer.so": (self.root / self.renderer).read_bytes(),
            "assets/gnaudio-guest-20261130.tzst": (self.root / self.audio).read_bytes(),
            "assets/wow-session-bridge.exe": b"helper fixture",
        })
        if changed:
            entries[changed] = b"changed input"
        with zipfile.ZipFile(self.apk, "w") as archive:
            for name, data in entries.items():
                archive.writestr(name, data)

        def output(command, **kwargs):
            tool = Path(command[0]).name
            if tool == "aapt2":
                return "package: name='app.dsforever.ext' versionCode='1539' versionName='1.0.53-ext.19'"
            if tool == "apksigner":
                return "2703b1fd09c7dc3fa45e9e8235771bb6bf78a10d0644d976c3cc8302573c1b3e"
            if tool == "git":
                return "fixture-commit\n"
            self.fail(f"Unexpected command: {tool}")

        with patch.object(ci_package, "__file__", str(self.root / "tools/ci_package.py")), \
             patch.dict(ci_package.os.environ, {"ANDROID_HOME": "/unused", "GITHUB_REF": "refs/tags/v1.0.53-ext.19"}), \
             patch.object(ci_package, "verified_components", return_value={}), \
             patch.object(ci_package, "verify_addon_manifest"), \
             patch.object(ci_package, "verify_packaged_components"), \
             patch.object(ci_package.subprocess, "run"), \
             patch.object(ci_package.subprocess, "check_output", side_effect=output):
            ci_package.main()

    def test_receipt_and_source_archive_are_packaged(self):
        self.package()
        dist = self.root / "dist"
        receipt = json.loads((dist / "BUILD.json").read_text())
        self.assertEqual("fixture-commit", receipt["commit"])
        self.assertEqual((self.root / self.source).read_bytes(), (dist / Path(self.source).name).read_bytes())
        self.assertIn(receipt["gnaudio_source_sha256"], (dist / "SHA256SUMS").read_text())
        self.assertFalse(receipt["device_tested"])

    def test_changed_renderer_is_rejected(self):
        with self.assertRaisesRegex(ValueError, "Packaged renderer does not match"):
            self.package("lib/arm64-v8a/libvulkan_renderer.so")

    def test_changed_audio_is_rejected(self):
        with self.assertRaisesRegex(ValueError, "Packaged GNAudio payload does not match"):
            self.package("assets/gnaudio-guest-20261130.tzst")

    def test_changed_audio_source_is_rejected(self):
        (self.root / self.source).write_bytes(b"changed source")
        with self.assertRaisesRegex(ValueError, "GNAudio source archive does not match"):
            self.package()


if __name__ == "__main__":
    unittest.main()
