"""Gate the fork APK before publishing; no upstream signing identity is reused."""
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import zipfile

from build_release import verified_components, verify_packaged_components, verify_addon_manifest


def main():
    root = Path(__file__).resolve().parent.parent
    components = verified_components(root)
    verify_addon_manifest(root / "companion")
    config = (root / "app/build.gradle.kts").read_text()
    version = re.search(r'versionName = "([^"]+)"', config)[1]
    code = re.search(r'versionCode = (\d+)', config)[1]
    ref = os.environ.get("GITHUB_REF", "")
    if ref.startswith("refs/tags/") and ref != f"refs/tags/v{version}":
        raise ValueError("Release tag must match the APK versionName")
    candidates = list((root / "app/build/outputs/apk/modern/release").glob("*.apk"))
    if len(candidates) != 1:
        raise ValueError("Expected exactly one release APK")
    tools = Path(os.environ["ANDROID_HOME"]) / "build-tools/36.1.0"
    apk = candidates[0]
    badging = subprocess.check_output([str(tools / "aapt2"), "dump", "badging", str(apk)], text=True)
    expected = f"package: name='app.dsforever.ext' versionCode='{code}' versionName='{version}'"
    if expected not in badging:
        raise ValueError("Wrong fork package or version")
    signing = subprocess.check_output([str(tools / "apksigner"), "verify", "--verbose", "--print-certs", str(apk)], text=True)
    if "2703b1fd09c7dc3fa45e9e8235771bb6bf78a10d0644d976c3cc8302573c1b3e" not in signing:
        raise ValueError("Unexpected signing certificate: this is not the Ext release key")
    subprocess.run(["bash", str(root / "companion/tools/harvest/check_apk_art.sh"), str(apk)],
                   env=dict(os.environ, AAPT2=str(tools / "aapt2")), check=True)
    audits = root / "companion/tools/interiors_device"
    subprocess.run([sys.executable, "-I", str(audits / "apk_jni_check.py"), str(apk), str(tools / "dexdump")], check=True)
    subprocess.run([sys.executable, "-I", str(audits / "apk_callback_audit.py"), str(apk),
                    "--dexdump", str(tools / "dexdump")], check=True)
    with zipfile.ZipFile(apk) as archive:
        verify_packaged_components(archive, components)
        for library in ("libcasc.so", "libinteriors.so", "libdsfwhisper.so", "libdsf-moonlight.so", "libgamenative_dns_v4mapped.so"):
            if "lib/arm64-v8a/" + library not in archive.namelist():
                raise ValueError("Missing runtime library: " + library)
        dns = root / ".bootstrap/dns/libgamenative_dns_v4mapped.so"
        dns_digest = hashlib.sha256(dns.read_bytes()).hexdigest()
        if hashlib.sha256(archive.read("lib/arm64-v8a/libgamenative_dns_v4mapped.so")).hexdigest() != dns_digest:
            raise ValueError("Packaged DNS shim does not match the from-source CI build")
        if "assets/wow-session-bridge.exe" not in archive.namelist():
            raise ValueError("Missing from-source browser-login helper")
        renderer = root / "app/src/modern/jniLibs/arm64-v8a/libvulkan_renderer.so"
        renderer_digest = hashlib.sha256(renderer.read_bytes()).hexdigest()
        if hashlib.sha256(archive.read("lib/arm64-v8a/libvulkan_renderer.so")).hexdigest() != renderer_digest:
            raise ValueError("Packaged renderer does not match the reviewed native build")
        audio_digest = hashlib.sha256(archive.read("assets/gnaudio-guest-20261130.tzst")).hexdigest()
        if audio_digest != "292003acac2c89f6f5cb462c804e5185733e1e77685e5530c50b99f6e2d2e72a":
            raise ValueError("Packaged GNAudio payload does not match the public-source build")
    out = root / "dist"
    out.mkdir(exist_ok=True)
    target = out / f"DS-Forever-{version}.apk"
    shutil.copy2(apk, target)
    digest = hashlib.sha256(target.read_bytes()).hexdigest()
    audio_source = root / "licenses/gnaudio/gamenative-audio-fae5e10-source.tar.gz"
    audio_source_digest = hashlib.sha256(audio_source.read_bytes()).hexdigest()
    if audio_source_digest != "2d409381224bf54b303beb269fadb3c85e7f7d9623327838b4e284fe44b62cd8":
        raise ValueError("GNAudio source archive does not match the pinned public revision")
    shutil.copy2(audio_source, out / audio_source.name)
    (out / "SHA256SUMS").write_text(f"{digest}  {target.name}\n{audio_source_digest}  {audio_source.name}\n")
    (out / "SIGNATURE.txt").write_text(signing)
    (out / "BUILD.json").write_text(json.dumps({
        "repository": "dominiquekleeven/ds-forever-ext",
        "commit": subprocess.check_output(["git", "rev-parse", "HEAD"], text=True).strip(),
        "package": "app.dsforever.ext", "version": version, "versionCode": int(code),
        "sha256": digest, "bundled_components": components,
        "dns_shim_sha256": dns_digest,
        "renderer_sha256": renderer_digest,
        "gnaudio_payload_sha256": audio_digest,
        "gnaudio_source_sha256": audio_source_digest,
        "device_tested": False,
    }, indent=2) + "\n")
    print("Verified", target.name, digest)


if __name__ == "__main__":
    main()
