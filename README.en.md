# Galaxy DIAG

[日本語](README.md) · [English](README.en.md) · [한국어](docs/README.ko.md) · [简体中文](docs/README.zh-CN.md) · [繁體中文](docs/README.zh-TW.md) · [Русский](docs/README.ru.md) · [Português (Brasil)](docs/README.pt-BR.md) · [Bahasa Indonesia](docs/README.id.md) · [Türkçe](docs/README.tr.md) · [Español](docs/README.es.md)

Galaxy DIAG is a root app that prepares a Samsung Galaxy device for modem measurements. When you open it, the app sends a DIAG permission request and checks the connection to the modem (MPSS). Once connected, you can launch Network Signal Guru (NSG) with **Open NSG**.

## Requirements

- A compatible Samsung Galaxy device running Android 17 (API 37) or later (`minSdk = 37`, `targetSdk = 37`)
- A working root environment such as KernelSU
- Network Signal Guru for measurements, installed separately

On unsupported devices, the app displays **This device is not supported**. If the app cannot read the One UI version, tap **Try again**. OS or modem updates can affect compatibility even on the same model.

Device testing for the initial release confirmed that the same task used at boot could restore a closed connection. Those tests did not cover live 5G NR reception or automatic application after an actual device reboot.

## Installation and usage

1. Install the signed release APK from [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) or [Releases](https://github.com/OneUI-Mods/galaxy-diag/releases).
2. **Grant Galaxy DIAG root access** in KernelSU or your root manager. If your root manager hides `su`, grant access before opening Galaxy DIAG for the first time.
3. Open Galaxy DIAG. Preparing the connection can take more than ten seconds.
4. When the connection card says **Ready for measurement**, tap **Open NSG**.

**Open NSG** uses the existing connection when it is ready. Use **Check status** at the bottom of the card to check the connection. If the card shows a partial connection, tap **Reapply**.

## Applying DIAG permission at boot and revoking it

**Apply at boot** is on by default. When enabled, Galaxy DIAG applies DIAG permission once after each device boot or app update. If the attempt fails, the app retries up to two times. If you turn the setting off, it stays off even after the first successful connection.

Select **Revoke DIAG permission** and tap **Revoke**. This turns off **Apply at boot** and requests disconnection. Check that the card shows **Connection off**. **Opening Galaxy DIAG reapplies DIAG permission even when Apply at boot is off.** To keep the connection closed, leave the app closed until your next measurement.

## Interface and appearance

Galaxy DIAG uses Material 3. Tap the information button in the top-right corner, then **Appearance**, to choose **System default**, **Light**, or **Dark**.

On the same screen, you can turn wallpaper-based dynamic colors (Material You) on or off. The app uses the default blue theme when Material You is off or unavailable.

**Open-source licenses** uses a consistent full-screen layout for the library list and license details. You can search for libraries, read licenses, and copy the license text.

## Supported languages

The app supports all 10 languages below. On Android 13 and later, you can also set the app language independently of the system language via Android’s per-app language settings (**Settings → Apps → Galaxy DIAG → Language**).

- English (`en`)
- Japanese (`ja`)
- Korean (`ko`)
- Simplified Chinese (`zh-CN`)
- Traditional Chinese (`zh-TW`)
- Russian (`ru`)
- Portuguese (Brazil) (`pt-BR`)
- Indonesian (`id`)
- Turkish (`tr`)
- Spanish (`es`)

## Battery and privacy

Galaxy DIAG runs no persistent service, performs no periodic monitoring, and makes no network requests of its own. The root helper runs only during an operation and exits when it finishes. Long-term battery use with DIAG enabled has not been measured.

NSG manages its own measurements and logging separately from Galaxy DIAG’s permission settings. Exit NSG when you finish measuring.

## Release APK size

To keep the release APK small, Galaxy DIAG uses R8 to shrink code and resources, excludes unnecessary metadata, includes only the 10 supported locale resources, and is distributed with V2/V3 signing.

## License and related documentation

Galaxy DIAG is available under the [MIT License](LICENSE). Report issues through [Issues](https://github.com/OneUI-Mods/galaxy-diag/issues). This is not an official Samsung app.

- [Developer guide (development, signing, and validation)](docs/DEVELOPMENT.md)
- [DIAG behavior and firmware comparison](docs/qualcomm-diag-firmware-comparison.md)
- [Build environment](docs/build-environment.md)

[OneUI Mods app catalog](https://github.com/OneUI-Mods)

## Support development

If this project helps you, consider supporting my work on [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Support development](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
