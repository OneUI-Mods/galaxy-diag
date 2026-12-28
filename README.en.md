# Galaxy DIAG

[日本語](README.md) · [English](README.en.md)

Galaxy DIAG is a root app that prepares a Samsung Galaxy device for modem measurements. When you open it, the app sends a DIAG permission request and checks the connection to the modem (MPSS). Once connected, you can launch Network Signal Guru (NSG) with **Open NSG**.

## Requirements

- A compatible Samsung Galaxy device running Android 17 (API 37) or later
- A working root environment such as KernelSU
- Network Signal Guru for measurements, installed separately

On unsupported devices, the app displays **This device is not supported**. If the app cannot read the One UI version, tap **Try again**. OS or modem updates can affect compatibility even on the same model.

Device testing for the initial release confirmed that the same task used at boot could restore a closed connection. Those tests did not cover live 5G NR reception or automatic application after an actual device reboot.

## Installation and usage

1. Install the signed release APK from [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) or [Releases](https://github.com/OneUI-Mods/galaxy-diag/releases).
2. **Grant Galaxy DIAG root access** in KernelSU or your root manager. If your root manager hides `su`, grant access before opening Galaxy DIAG for the first time.
3. Open Galaxy DIAG. Preparing the connection can take more than ten seconds.
4. When the connection card says **Ready for measurement** (測定の準備完了), tap **Open NSG** (NSGを開く).

**Open NSG** uses the existing connection when it is ready. Use **Check status** (状態を確認) at the bottom of the card to check the connection. If the card shows a partial connection (一部接続), tap **Reapply** (再適用).

## Applying DIAG permission at boot and revoking it

**Apply at boot** (起動時に自動適用) is on by default. When enabled, Galaxy DIAG applies DIAG permission once after each device boot or app update. If the attempt fails, the app retries up to two times. If you turn the setting off, it stays off even after the first successful connection.

Select **Revoke DIAG permission** (DIAG許可を解除) and tap **Revoke** (解除). This turns off **Apply at boot** and requests disconnection. Check that the card shows **Connection off** (接続はOFFです). **Opening Galaxy DIAG reapplies DIAG permission even when Apply at boot is off.** To keep the connection closed, leave the app closed until your next measurement.

## Interface and appearance

Galaxy DIAG uses Material 3. Tap the information button in the top-right corner, then **Appearance** (外観), to choose **System default** (端末の設定に従う), **Light** (ライト), or **Dark** (ダーク).

On the same screen, you can turn wallpaper-based dynamic colors (Material You) on or off. The app uses the default blue theme when Material You is off or unavailable.

**Open-source licenses** uses a consistent full-screen layout for the library list and license details. You can search for libraries, read licenses, and copy the license text.

## Battery and privacy

Galaxy DIAG runs no persistent service, performs no periodic monitoring, and makes no network requests of its own. The root helper runs only during an operation and exits when it finishes. Long-term battery use with DIAG enabled has not been measured.

NSG manages its own measurements and logging separately from Galaxy DIAG’s permission settings. Exit NSG when you finish measuring.

## Release APK size

To keep the release APK small, Galaxy DIAG uses R8 to shrink code and resources and includes only English (`en`), Japanese (`ja`), Korean (`ko`), and Simplified Chinese (`zh-rCN`) locale resources.

## License and related documentation

Galaxy DIAG is available under the [MIT License](LICENSE).

- [Developer guide (development, signing, and validation)](docs/DEVELOPMENT.md)
- [DIAG behavior and firmware comparison](docs/qualcomm-diag-firmware-comparison.md)
- [Build environment](docs/build-environment.md)
