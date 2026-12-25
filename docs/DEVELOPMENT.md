# Development

The Android app and privileged entry point are Kotlin. Build with JDK 27, Android SDK 37.0 / Build Tools 37.0.0, and the checked-in Gradle wrapper.

```sh
./gradlew :app:testDebugUnitTest :app:lintRelease :app:assembleRelease :app:writeRuntimeDependencies
python3 tools/check_license_catalog.py
python3 tools/package_release.py --check-release-apk app/build/outputs/apk/release/app-release-unsigned.apk
```

## Fixed notification

The app checks device support before starting `RootMain`. The helper accepts only enable, disable and status, then verifies root authorization. Status only reads QRTR. For setting requests the helper drops to UID/GID 1000 and invokes Samsung `ISemTelephony.invokeOemRilRequestRawForPhone(0, request, response)`. The fixed OEM bytes are `11 b0 00 05 01` (enable) / `11 b0 00 05 00` (disable). Firmware analysis identifies subcommand `0xb0` as Samsung RIL's CP User Log setting. The app sends the fixed setting request directly. It does not perform OTP authentication, retrieve security keys, decrypt DIAG traffic or provision an engineering token. Do not describe this as passing Samsung authentication. See [the firmware comparison](qualcomm-diag-firmware-comparison.md).

The RIL result alone is insufficient. Qualcomm QRTR service4097 must expose remote MODEM:CMD(instance1,node0) and MODEM:DCI_CMD(instance3,node0); local node1 entries do not count. Publication is asynchronous. Each request has bounded wait and the root process exits. There are no arbitrary OEM/RIL/NV/EFS payloads, firmware patches, policy changes, or credential operations.

## Boot behavior

The non-exported receiver accepts only BOOT_COMPLETED and MY_PACKAGE_REPLACED. It schedules one JobScheduler job when the setting is enabled. The nonperiodic job has at most two explicit retries and no network/battery exemption request. Root permission must be granted interactively in the root manager before unattended execution. Android background restrictions or an app force-stop can delay/prevent delivery. The app-open path remains available. Job cancellation prevents rescheduling canceled work.

One UI version checks run on a worker. An unavailable version consumes the same bounded retry budget as an unsuccessful connection. A stopped job cannot update connection history. The activity automatically applies on a fresh launch. Its ViewModel retains the operation and pending UI requests across configuration changes. Only a resumed activity launches NSG or displays dialogs. Boot jobs never launch UI or NSG.

Open NSG checks the current endpoints before sending a request. An observed `OPEN` permits launch even when the RIL request failed. `PARTIAL` means only one endpoint was observed. Revocation requires a successful request and `CLOSED`. A failed or unreadable lookup yields `UNKNOWN`.

## Release

Keep `.signing/release.keystore` (alias galaxy-diag) and `.signing/password` private, mode600 in a mode700 directory. `signing-certificate.sha256` contains only the public certificate pin. A private backup is maintained separately in the user's signing-key backup folder; never place it in Git/CI/artifacts. Commit all sources, then run:

```sh
python3 tools/package_release.py --source-ref HEAD
```

The script signs only the release variant with V1 disabled and checks the pinned certificate, manifest and absence of V1 files. It creates the APK, exact-commit source ZIP, signature report, `GalaxyDiag-{version}-metadata.json` and SHA256SUMS. CI checks unsigned release structure and never signs or uploads APK artifacts. Release notes describe behavior, supported environments and limitations for users. Publish each version with a new tag.

## Validation

Run `python3 -B app/src/test/python/test_tools.py` to check partition extraction and duplicate ELF segments with synthetic inputs.

Protocol tests cover fixed bytes, remote/local QRTR discrimination, both endpoints, malformed input, shell path quoting and bounded retries. Physical test notes belong in `VALIDATION.md`; a scheduled job or code inspection is not proof of a real reboot test. Never reboot the OS/SystemUI/modem to satisfy a test without separate authorization.

## CPU・メモリ効率

[変更内容と検証範囲](efficiency.md)を参照してください。

[Build environment / ビルド環境](build-environment.md)
