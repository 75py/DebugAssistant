# Debug Assistantの動作一覧

このアプリがどう動くべきかをまとめた表です。画面や機能を変えるときは、この表と試験も同じPRで直します。

- **自動**: GitHub Actionsの受け入れ試験で毎回確かめます。結果と画面は[最新の結果](https://github.com/75py/DebugAssistant/tree/acceptance-results)で見られます。
- **実機**: エミュレーターでは確かめられないため、人が実機で確かめます。

「試験と画面」の数字は、その試験で撮った画面の番号です。

## 最初の準備

| 番号 | 操作 | こうなるべき | 確認 | 試験と画面 |
| --- | --- | --- | --- | --- |
| 1 | 許可を与える前にアプリを開く | 許可を与えるコマンドが表示され、プロキシの入力欄は使えない | 自動 | `withoutPermissionExplainsHowToGrantIt` 01 |
| 2 | 表示されたコマンドをタップする | コマンドをほかのアプリに共有する画面が開く | 自動 | `withoutPermissionExplainsHowToGrantIt` 02 |
| 3 | 許可を与えてからアプリに戻る | 説明が消え、プロキシの入力欄が使えるようになる | 自動 | `withoutPermissionExplainsHowToGrantIt` 03 |

## プロキシ

| 番号 | 操作 | こうなるべき | 確認 | 試験と画面 |
| --- | --- | --- | --- | --- |
| 4 | ホストとポートを入力し、「Use Proxy」をオンにする | 端末のプロキシが、入力したとおりに設定される | 自動 | `appTurnsProxyOnAndOffAndKeepsTheInput` 01 |
| 5 | 「Use Proxy」をオフにする | 端末のプロキシが解除される | 自動 | `appTurnsProxyOnAndOffAndKeepsTheInput` 02 |
| 6 | アプリを終了して、もう一度開く | 入力したホストとポートが残っている | 自動 | `appTurnsProxyOnAndOffAndKeepsTheInput` 03 |
| 7 | クイック設定の「Proxy」タイルをタップする | プロキシのオンとオフが切り替わる | 自動 | `tileTurnsProxyOnAndOff` 02 04 |
| 8 | アプリを開いたままタイルで切り替える。ホーム画面へ移ってからアプリに戻る | どちらでも、アプリの表示も切り替わっている | 自動 | `tileTurnsProxyOnAndOff` 03 |
| 9 | 許可を与える前や、ホストとポートを入力する前に、タイルをタップする | タイルは使えないことがわかる暗い色で、何も変わらない | 自動 | `tileDoesNothingBeforeTheSetup` 01 02 03 |

## ADB

| 番号 | 操作 | こうなるべき | 確認 | 試験と画面 |
| --- | --- | --- | --- | --- |
| 10 | アプリの「Adb」をオフにし、またオンにする | ADBの接続が切れ、またつながる | 自動 | `appAndTileTurnAdbOffAndOn` 01 02 |
| 11 | クイック設定の「Adb」タイルで、オフにし、またオンにする | ADBの接続が切れ、またつながる | 自動 | `appAndTileTurnAdbOffAndOn` 03 04 |

## リンクとライセンス

| 番号 | 操作 | こうなるべき | 確認 | 試験と画面 |
| --- | --- | --- | --- | --- |
| 12 | 「How to use」をタップする | GitHubにある使い方のページが開く | 自動 | `linksAndLicensesOpen` 02 |
| 13 | 「Privacy policy」をタップする | プライバシーポリシーのページが開く | 自動 | `linksAndLicensesOpen` 03 |
| 14 | 「Open source licenses」をタップする | ライセンスの一覧が開き、名前をタップすると本文が開く。どちらも、ステータスバーの時計は白 | 自動 | `linksAndLicensesOpen` 01 04 |

## 端末の状態が変わったとき

| 番号 | 操作 | こうなるべき | 確認 | 試験と画面 |
| --- | --- | --- | --- | --- |
| 15 | 横向きで使う | いちばん下のボタンまでスクロールして、タップできる | 自動 | `landscapeReachesTheLastButton` 01 02 |
| 16 | 日本語の設定でアプリを開く | 日本語で表示される | 自動 | `japaneseIsShown` 01 02 |
| 17 | 使っている途中で、折りたたみ端末を開閉する | 入力した内容とスイッチの状態が変わらない | 自動 | `inputStaysWhenTheDeviceChanges` 01 02 |
| 18 | 使っている途中で、画面の向きを変える | 入力した内容とスイッチの状態が変わらない | 自動 | `inputStaysWhenTheDeviceChanges` 03 04 |
| 19 | 使っている途中で、端末の言語を日本語に変える | 日本語の表示に変わり、入力した内容とスイッチの状態は変わらない | 自動 | `inputStaysWhenTheDeviceChanges` 05 |
