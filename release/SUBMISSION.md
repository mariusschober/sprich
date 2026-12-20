# Sprich on Zapstore

**Hold publication.** This project prepares one complete ARM64 Android APK for the beta channel. The checked-in listing reads a local, permanently signed file. It does not depend on a public GitHub release. Debug certificates are for disposable QA installations only.

## Before signing

1. Land the reviewed source and listing together. Check that the [public privacy notice](https://github.com/mariusschober/sprich/blob/main/docs/PRIVACY.md) and support route match what a buyer will see. Verify the four localized descriptions, [screenshot provenance](store/README.md), bundled notices and model terms.
2. Run the tests and packaging instructions in the [developer guide](../docs/DEVELOPMENT.md) with one new version code. The local candidate is 99. If preparing a different version, update all four Fastlane changelogs and the release notes path. Use a code above the previous published version and check the version name in Android.
3. On a physical ARM64 phone, install the intended APK and verify fresh download, offline operation, an immediate first word, short and long phrases, automatic and fixed languages, password/PIN protection, cancellation, keyboard return and update continuity. Check the actual signed build on a 16 KB runtime. Keep public test text separate from personal recordings. Verify any advertised provider behavior with explicit consent and appropriate test accounts.
4. Choose and securely back up the permanent signing key. Keep it outside Git. See [SIGNING.md](SIGNING.md). If moving from a QA certificate, plan for vocabulary and settings preservation before removing anything. A differently signed APK cannot simply replace that installation.

## Read-only checks

Use the installed Android SDK build tools 36.0.0 and Python 3.9+. Inspect the APK certificate against the independently recorded fingerprint of the permanent Android key. After signing, place that APK at the exact release_source in the root YAML. From the repository root run

```sh
python3 scripts/check-zapstore.py --metadata-only
python3 scripts/check-zapstore.py --cert-sha256 "$SPRICH_EXPECTED_CERT_SHA256"
zsp -v
zsp check --json zapstore.yaml
```

The Python script checks this repository's listing conventions and rejects a missing APK, a debug certificate or a different fingerprint. The public fingerprint is safe to record. The script never needs a password. The installed CLI at review was zsp 2.2.0. Its check command reads catalog state and signs and publishes nothing. Inspect its actual version, claim and next step. A successful command alone cannot prove readiness.

## Publisher-controlled first release

The owner should select a trusted Nostr identity and use the interactive `zsp` wizard to establish a NIP-C1 claim for the **permanent Android certificate**. A public key in YAML is insufficient. Confirm that the intended identity or delegate is authorized and that the catalog accepts the publisher. Keep the keystore and all private signer material in owner-controlled interfaces. Record the claim expiry so it can be renewed.

The wizard can continue into publication. Stop before uploading or publishing until the owner approves the exact APK, listing, channel, identity and distribution route. Review any wizard edits to the YAML. A local APK and images can be uploaded to Blossom. For future releases, choose either a public release source with indexer distribution or explicit publication with an authorized signer. The current local path assumes explicit publication. The old browser-signing and publish-with-check flags from 0.4.x do not describe the 2.x workflow.

After approval, follow the wizard or use `zsp publish` with an active claim and configured signer. Inspect the relay result. A pending response still requires validation. On Zapstore, check the listing, download the delivered APK, compare SHA-256 and signer, verify its install and run the offline smoke test. Retain the source commit, version, certificate fingerprint, APK hash, mapping, native symbols and publication evidence.

See [Zapstore publishing and admission](https://zapstore.dev/help/publish/) and the [zsp CLI](https://github.com/zapstore/zsp).
