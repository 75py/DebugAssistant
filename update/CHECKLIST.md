# 更新しても残るべきもの

公開中の版を使っている人が、新しい版に更新したときに、どうなるべきかをまとめた表です。新規インストールからの動きは、[acceptance/CHECKLIST.md](../acceptance/CHECKLIST.md)にあります。保存する設定や権限を増やすときは、この表と試験も同じPRで直します。

- **自動**: GitHub Actionsの「Update tests」で毎回確かめます。結果と画面は[最新の結果](https://github.com/75py/DebugAssistant/tree/acceptance-results-update)で見られます。
- 公開中の版も新しい版も、ソースからビルドして**試験用の鍵で署名したもの**です。Google Playが配るファイルと、本物の鍵での更新は、ここでは確かめていません。

| 番号 | 操作 | こうなるべき | 確認 | 試験と画面 |
| --- | --- | --- | --- | --- |
| 1 | ホストとポートを入力してから更新し、アプリを開く | 入力した内容が残っている | 自動 | `proxyPermissionAndTilesStay` 01 02 |
| 2 | プロキシをオンにしたまま更新する | 端末のプロキシは設定されたまま。アプリのスイッチもオンのまま | 自動 | `proxyPermissionAndTilesStay` 01 02 |
| 3 | WRITE_SECURE_SETTINGSの許可を与えてから更新する | 許可したまま。許可を与える説明は出ない | 自動 | `proxyPermissionAndTilesStay` 02 |
| 4 | クイック設定に「Proxy」と「Adb」のタイルを置いてから更新する | どちらも残る。「Proxy」をタップすると、オンとオフが切り替わる | 自動 | `proxyPermissionAndTilesStay` 03 |
| 5 | 製品版を、Google Playから更新する | 1から4と同じ | 実機 | なし |
