# Galaxy DIAG

[日本語](README.md) · [English](README.en.md) · [한국어](docs/README.ko.md) · [简体中文](docs/README.zh-CN.md) · [繁體中文](docs/README.zh-TW.md) · [Русский](docs/README.ru.md) · [Português (Brasil)](docs/README.pt-BR.md) · [Bahasa Indonesia](docs/README.id.md) · [Türkçe](docs/README.tr.md) · [Español](docs/README.es.md)

Galaxy DIAG は、Samsung Galaxy でモデム測定用の接続を準備する root アプリです。開くと DIAG 許可を送信し、モデム（MPSS）への接続を確認します。準備ができたら「NSGを開く」から Network Signal Guru（NSG）を起動できます。

## 対応環境

- Android 17（API 37）以降を搭載した対応 Samsung Galaxy（`minSdk = 37`、`targetSdk = 37`）
- KernelSU など、動作する root 環境
- 測定用の Network Signal Guru（別途インストール）

非対応の端末では「この端末には対応していません」と表示されます。One UI のバージョンを取得できない場合は「もう一度確認」をタップできます。同じ機種でも、OS やモデムの更新で動作しなくなることがあります。

初版の実機検証では、閉じた接続を端末起動時と同じ処理で復旧できることを確認しました。5G NR の実受信と、実際に端末を再起動した後の自動適用は、初版の検証範囲に含まれていません。

## インストールと使い方

1. [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) または [Releases](https://github.com/OneUI-Mods/galaxy-diag/releases) から署名済みのリリース APK をインストールします。
2. KernelSU などの root 管理アプリで **Galaxy DIAG に root 権限を許可**します。`su` を非表示にしている場合は、初回起動前に許可してください。
3. Galaxy DIAG を開きます。接続の準備には十数秒かかることがあります。
4. 接続カードに「測定の準備完了」と表示されたら、**「NSGを開く」** をタップします。

「NSGを開く」は、接続済みならそのまま NSG を起動します。カード下部の「状態を確認」で接続状態を確認できます。「一部接続」と表示された場合は「再適用」をタップしてください。

## 端末起動時の自動適用と解除

**「起動時に自動適用」** は初期設定で ON です。ON の場合、端末の起動後または Galaxy DIAG の更新後に一度だけ DIAG 許可を適用し、失敗した場合は最大 2 回再試行します。保存済みの OFF 設定は、初めて接続に成功した後も維持されます。

「DIAG許可を解除」→「解除」をタップすると、「起動時に自動適用」が OFF になり、接続の解除を試みます。カードに「接続はOFFです」と表示されたことを確認してください。**自動適用が OFF でも、Galaxy DIAG を開くと DIAG 許可が再適用されます。** 解除した状態を保つには、次の測定までアプリを開かないでください。

## 画面と外観

Galaxy DIAG は Material 3 を採用しています。右上の情報ボタン →「外観」から「端末の設定に従う」「ライト」「ダーク」を選べます。

同じ画面で、壁紙に合わせて色が変わるダイナミックカラー（Material You）を ON／OFF にできます。OFF の場合や非対応の端末では、標準のブルーテーマを使います。

「オープンソースライセンス」では、一覧と詳細を統一したフルスクリーン画面で、ライブラリの検索やライセンス本文の閲覧・コピーができます。

## 対応言語

アプリは以下の全 10 言語に対応しています。Android 13 以降の OS 標準「アプリの言語」設定（設定 → アプリ → Galaxy DIAG → 言語）から、端末の言語とは別にアプリ単体の表示言語を切り替えられます。

- 英語（`en`）
- 日本語（`ja`）
- 韓国語（`ko`）
- 簡体字中国語（`zh-CN`）
- 繁体字中国語（`zh-TW`）
- ロシア語（`ru`）
- ポルトガル語（ブラジル）（`pt-BR`）
- インドネシア語（`id`）
- トルコ語（`tr`）
- スペイン語（`es`）

## 電池とプライバシー

常駐サービスや定期的な監視はなく、Galaxy DIAG 独自のネット通信もありません。root 補助プロセスは処理中だけ動作し、処理が終わると停止します。DIAG を有効にしたまま長時間使用した場合の電池消費は未測定です。

NSG の測定やログ収集は、Galaxy DIAG の許可設定とは別に動作します。測定が終わったら NSG も終了してください。

## リリース APK のサイズ

リリース APK を軽量に保つため、R8 でコードとリソースを圧縮し、不要なメタデータを除外したうえで収録言語を対応 10 ロケールに絞り、V2/V3 署名付きリリースとしてビルドしています。

## ライセンスと関連資料

Galaxy DIAG は [MIT ライセンス](LICENSE) で公開しています。不具合は [Issues](https://github.com/OneUI-Mods/galaxy-diag/issues) に報告してください。Samsung の公式アプリではありません。

- [開発者向けガイド（開発・署名・検証）](docs/DEVELOPMENT.md)
- [ファームウェア比較による DIAG の動作解析](docs/qualcomm-diag-firmware-comparison.md)
- [ビルド環境](docs/build-environment.md)

[OneUI Mods のアプリ一覧](https://github.com/OneUI-Mods)

## 開発を応援する

このプロジェクトが役に立ったら、[GitHub Sponsors](https://github.com/sponsors/ryuya0124) で開発を応援していただけるとうれしいです。

[![開発を応援する](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
