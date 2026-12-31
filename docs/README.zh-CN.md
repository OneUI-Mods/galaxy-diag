# Galaxy DIAG

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

Galaxy DIAG 是一款用于在三星 Galaxy 上准备基带测量连接的 root 应用。打开应用后会发送 DIAG 许可请求并检查与调制解调器（MPSS）的连接，就绪后可点击**打开 NSG** 直接启动 Network Signal Guru（NSG）。

## 系统要求

- 运行 Android 17（API 37）及以上的兼容三星 Galaxy 设备（`minSdk = 37`，`targetSdk = 37`）
- 可用的 root 环境（如 KernelSU）
- 用于测量的 Network Signal Guru（需另行安装）

在不支持的设备上会提示不支持；若无法读取 One UI 版本可点击**重试**。同一机型也可能因系统或基带更新而影响兼容性。

## 安装与使用

1. 从 [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) 或 [Releases](https://github.com/OneUI-Mods/galaxy-diag/releases) 安装已签名的正式版 APK。
2. 在 KernelSU 等 root 管理器中为 **Galaxy DIAG 授予 root 权限**（若隐藏了 `su`，请在首次打开前授权）。
3. 打开 Galaxy DIAG，准备连接可能需要十余秒。
4. 连接卡片显示**测量已就绪**后，点击**打开 NSG**。

可点击卡片底部的**检查状态**确认连接状态；若显示部分连接，请点击**重新应用**。

## 开机自动应用与撤销

**开机自动应用**默认开启：每次开机或应用更新后会应用一次 DIAG 许可，失败时最多重试 2 次；手动关闭后配置会被保留。

点击**撤销 DIAG 许可 → 撤销**会关闭开机自动应用并请求断开连接。注意：**即使关闭开机自动应用，重新打开 Galaxy DIAG 仍会自动重新应用 DIAG 许可**；若需保持断开，请在下次测量前不要打开应用。

## 界面、外观与支持语言

应用采用 Material 3，支持跟随系统/浅色/深色主题与 **Material You** 动态取色，并在**开源许可证**中提供全屏检索与复制。

### 支持语言

应用完整支持以下 10 种语言。在 Android 13 及以上系统中，还可通过系统“应用语言”设置（设置 → 应用 → Galaxy DIAG → 语言）单独指定本应用语言。

- 英语（`en`）
- 日语（`ja`）
- 韩语（`ko`）
- 简体中文（`zh-CN`）
- 繁体中文（`zh-TW`）
- 俄语（`ru`）
- 葡萄牙语（巴西）（`pt-BR`）
- 印度尼西亚语（`id`）
- 土耳其语（`tr`）
- 西班牙语（`es`）

## 电量、隐私与 APK 体积

无常驻服务、无定期监控、无自身网络通信；root 辅助进程仅在操作期间运行并于结束后退出。正式版 APK 启用 R8 压缩、排除冗余元数据、仅收录上述 10 种语言并采用 V2/V3 签名以保持精简。

## 许可证与相关文档

Galaxy DIAG 基于 [MIT 许可证](../LICENSE) 发布。反馈问题请提交至 [Issues](https://github.com/OneUI-Mods/galaxy-diag/issues)。本应用并非三星官方应用。

- [开发者指南（开发、签名与验证）](DEVELOPMENT.md)
- [基于固件对比的 DIAG 行为分析](qualcomm-diag-firmware-comparison.md)
- [构建环境](build-environment.md)

[OneUI Mods 应用目录](https://github.com/OneUI-Mods)

## 支持开发

如果这个项目对你有帮助，欢迎通过 [GitHub Sponsors](https://github.com/sponsors/ryuya0124) 支持我的开发工作。

[![支持开发](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
