# Galaxy DIAG

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

Galaxy DIAG 是一款於三星 Galaxy 上準備數據機量測連線的 root 應用程式。開啟時會送出 DIAG 許可並確認數據機（MPSS）連線狀態，就緒後可點擊**開啟 NSG** 直接啟動 Network Signal Guru（NSG）。

## 系統需求

- 執行 Android 17（API 37）以上的相容三星 Galaxy 裝置（`minSdk = 37`，`targetSdk = 37`）
- 可正常運作的 root 環境（例如 KernelSU）
- 量測用 Network Signal Guru（另行安裝）

不支援的裝置會顯示不支援提示；若無法讀取 One UI 版本可點擊**再試一次**。同一機型仍可能因系統或數據機更新而影響相容性。

## 安裝與使用

1. 從 [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) 或 [Releases](https://github.com/OneUI-Mods/galaxy-diag/releases) 安裝已簽章的正式版 APK。
2. 於 KernelSU 等 root 管理器中**授予 Galaxy DIAG root 權限**（若隱藏 `su`，請於首次開啟前授權）。
3. 開啟 Galaxy DIAG，準備連線可能需要十多秒。
4. 連線卡片顯示**已準備好進行量測**後，點擊**開啟 NSG**。

可點擊卡片下方的**檢查狀態**確認連線；若顯示部分連線，請點擊**重新套用**。

## 開機自動套用與撤銷

**開機時自動套用**預設為開啟，會在每次開機或更新後套用一次 DIAG 許可，失敗時最多重試 2 次；手動關閉的設定會被保留。

點擊**撤銷 DIAG 許可 → 撤銷**會關閉開機自動套用並請求中斷連線。**即使關閉開機自動套用，開啟 Galaxy DIAG 仍會重新套用 DIAG 許可**；若要維持關閉，請在下次量測前不要開啟應用程式。

## 介面、外觀與支援語言

採用 Material 3，支援依系統預設／淺色／深色主題與 **Material You** 動態配色，並於**開源授權**提供全螢幕搜尋與複製。

### 支援語言

本應用程式完整支援以下 10 種語言。在 Android 13 以上系統中，亦可透過系統原生的「應用程式語言」設定（設定 → 應用程式 → Galaxy DIAG → 語言）單獨指定顯示語言。

- 英文（`en`）
- 日文（`ja`）
- 韓文（`ko`）
- 簡體中文（`zh-CN`）
- 繁體中文（`zh-TW`）
- 俄文（`ru`）
- 葡萄牙文（巴西）（`pt-BR`）
- 印尼文（`id`）
- 土耳其文（`tr`）
- 西班牙文（`es`）

## 電池、隱私與 APK 大小

無常駐服務、無定期監控且不進行網路連線；root 輔助程序僅於執行作業時啟動並於完成後結束。正式版 APK 透過 R8 壓縮、排除多餘中繼資料、僅收錄 10 種語言並採用 V2/V3 簽章以維持輕量。

## 授權與相關文件

Galaxy DIAG 依 [MIT 授權](../LICENSE) 釋出。回報問題請至 [Issues](https://github.com/OneUI-Mods/galaxy-diag/issues)。本應用程式並非三星官方應用程式。

- [開發者指南（開發、簽章與驗證）](DEVELOPMENT.md)
- [韌體比較與 DIAG 行為分析](qualcomm-diag-firmware-comparison.md)
- [建置環境](build-environment.md)

[OneUI Mods 應用程式目錄](https://github.com/OneUI-Mods)

## 支持開發

如果這個專案對你有幫助，歡迎透過 [GitHub Sponsors](https://github.com/sponsors/ryuya0124) 支持我的開發工作。

[![支持開發](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
