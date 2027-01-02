# 更新の試験の結果(1.1.5から)

✅ 合格: 1件の試験のうち1件が成功しました。👤の1項目は自動では試せません。

公開中の1.1.5を入れて設定し、そこへ新しい版を上書きで入れて、残るべきものが残るかを試しました。どちらもソースからビルドし、**試験用の鍵で署名したもの**です。Google Playが配るファイルそのものではありません。

`claude/project-thread-jddq9v`, [run](https://github.com/75py/DebugAssistant/actions/runs/53298561878)

## 「こう動くべき」の一覧
| 番号 | 操作 | こうなるべき | 結果 | 画面 |
| --- | --- | --- | --- | --- |
| 1 | ホストとポートを入力してから更新し、アプリを開く | 入力した内容が残っている | ✅ | <a href="proxyPermissionAndTilesStay-01-before.png"><img src="proxyPermissionAndTilesStay-01-before.png" width="130"></a> <a href="proxyPermissionAndTilesStay-02-after.png"><img src="proxyPermissionAndTilesStay-02-after.png" width="130"></a> |
| 2 | プロキシをオンにしたまま更新する | 端末のプロキシは設定されたまま。アプリのスイッチもオンのまま | ✅ | <a href="proxyPermissionAndTilesStay-01-before.png"><img src="proxyPermissionAndTilesStay-01-before.png" width="130"></a> <a href="proxyPermissionAndTilesStay-02-after.png"><img src="proxyPermissionAndTilesStay-02-after.png" width="130"></a> |
| 3 | WRITE_SECURE_SETTINGSの許可を与えてから更新する | 許可したまま。許可を与える説明は出ない | ✅ | <a href="proxyPermissionAndTilesStay-02-after.png"><img src="proxyPermissionAndTilesStay-02-after.png" width="130"></a> |
| 4 | クイック設定に「Proxy」と「Adb」のタイルを置いてから更新する | どちらも残る。「Proxy」をタップすると、オンとオフが切り替わる | ✅ | <a href="proxyPermissionAndTilesStay-03-tiles.png"><img src="proxyPermissionAndTilesStay-03-tiles.png" width="130"></a> |
| 5 | 製品版を、Google Playから更新する | 1から4と同じ | 👤 人が確認 |  |

## 試験ごとの画面

### ✅ proxyPermissionAndTilesStay

<img src="proxyPermissionAndTilesStay-01-before.png" width="260" title="proxyPermissionAndTilesStay-01-before">
<img src="proxyPermissionAndTilesStay-02-after.png" width="260" title="proxyPermissionAndTilesStay-02-after">
<img src="proxyPermissionAndTilesStay-03-tiles.png" width="260" title="proxyPermissionAndTilesStay-03-tiles">
