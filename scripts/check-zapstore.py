#!/usr/bin/env python3
"""Read-only local preflight for Sprich's committed local-APK Zapstore listing."""
import argparse
import os
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]


def require(condition, reason):
    if not condition:
        raise SystemExit("BLOCKED: " + reason)


def local_file(relative):
    candidate = ROOT / relative
    require(candidate.resolve().is_relative_to(ROOT), f"Path leaves repository: {relative}")
    require(candidate.is_file() and not candidate.is_symlink(), f"Missing or linked file: {relative}")
    return candidate


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--metadata-only", action="store_true", help="Check listing consistency without an APK.")
    parser.add_argument("--cert-sha256", help="Expected public Android signing certificate fingerprint")
    args = parser.parse_args()
    # Read only this project's deliberately simple local-path subset. zsp checks YAML syntax.
    listing = (ROOT / "zapstore.yaml").read_text()

    def field(name):
        values = re.findall(rf"^{name}: (\S+)$", listing, re.MULTILINE)
        require(len(values) == 1, f"Expected a single {name} field")
        return values[0]

    description = listing.partition("description: |\n")[2].partition("\ntags:")[0]
    plain = "\n".join(line.removeprefix("  ") for line in description.splitlines())
    metadata = ROOT / "fastlane/metadata/android"
    require(plain.strip() == (metadata / "en-US/full_description.txt").read_text().strip(),
            "Store copy differs from Fastlane")
    notes = local_file(field("release_notes"))
    require(notes.stem.isdigit(), "Use a version-code changelog")
    for locale in ("en-US", "de-DE", "es-ES", "fr-FR"):
        folder = metadata / locale
        require((folder / "changelogs" / notes.name).read_text().strip(), f"No notes for {locale}")
        require("270" in (folder / "full_description.txt").read_text(), f"Review model size in {locale}")
    images = re.findall(r"^  - (\./\S+\.png)$", listing, re.MULTILINE)
    require(len(images) == 5 and len(set(images)) == 5, "Expected five different screenshot paths")
    for name in [field("icon"), *images]:
        with local_file(name).open("rb") as image:
            require(image.read(8) == b"\x89PNG\r\n\x1a\n", f"Expected PNG: {name}")
    print(f"PASS: {field('channel')} listing, media and four changelogs for code {notes.stem}", flush=True)
    if args.metadata_only:
        return

    apk = local_file(field("release_source"))
    sdk = os.getenv("ANDROID_SDK_ROOT") or os.getenv("ANDROID_HOME")
    require(sdk, "Set ANDROID_HOME or ANDROID_SDK_ROOT")
    tools = Path(sdk) / "build-tools/36.0.0"
    subprocess.run([sys.executable, str(ROOT / "scripts/verify-release.py"), str(apk)], check=True)
    badging = subprocess.check_output([tools / "aapt2", "dump", "badging", apk], text=True)
    require(f"package: name='com.sprich.app' versionCode='{notes.stem}'" in badging,
            "Package name or version code does not match the listing")
    certs = subprocess.check_output([tools / "apksigner", "verify", "--print-certs", apk], text=True)
    digests = re.findall(r"^Signer #\d+ certificate SHA-256 digest: ([0-9a-fA-F]{64})$", certs, re.MULTILINE)
    require(len(digests) == 1, "Expected exactly one Android signer")
    digest = digests[0].lower()
    require("android debug" not in certs.lower() and
            digest != "3af50cab6e0515f478413e79786958671913b2cae67037defe537bb1e7465069",
            "QA/debug certificate. Never publish this APK.")
    require(args.cert_sha256 and args.cert_sha256.replace(":", "").lower() == digest,
            "Supply the independently recorded permanent certificate SHA-256 with --cert-sha256")
    print("PASS: expected signing certificate", digest)
    print("NEXT: run zsp check --json zapstore.yaml and review the claim and published version.")


if __name__ == "__main__":
    main()
