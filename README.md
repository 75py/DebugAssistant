# 受け入れ試験の結果

✅ 合格: 9件の試験のうち9件が成功しました。

`claude/project-thread-jddq9v`, [run](https://github.com/75py/DebugAssistant/actions/runs/53298561693)

## 画面の変化

mainで最後に合格したときの画像と比べました。30枚のうち24枚は変化なしです。

### 大きな違い

| 画面 | 変わった割合 | 前 | 後 | 違い(赤) |
| --- | --- | --- | --- | --- |
| tileDoesNothingBeforeTheSetup-01-no-permission | 3.15% | <a href="before-tileDoesNothingBeforeTheSetup-01-no-permission.png"><img src="before-tileDoesNothingBeforeTheSetup-01-no-permission.png" width="200"></a> | <a href="tileDoesNothingBeforeTheSetup-01-no-permission.png"><img src="tileDoesNothingBeforeTheSetup-01-no-permission.png" width="200"></a> | <a href="diff-tileDoesNothingBeforeTheSetup-01-no-permission.png"><img src="diff-tileDoesNothingBeforeTheSetup-01-no-permission.png" width="200"></a> |
| tileDoesNothingBeforeTheSetup-02-no-proxy-entered | 3.15% | <a href="before-tileDoesNothingBeforeTheSetup-02-no-proxy-entered.png"><img src="before-tileDoesNothingBeforeTheSetup-02-no-proxy-entered.png" width="200"></a> | <a href="tileDoesNothingBeforeTheSetup-02-no-proxy-entered.png"><img src="tileDoesNothingBeforeTheSetup-02-no-proxy-entered.png" width="200"></a> | <a href="diff-tileDoesNothingBeforeTheSetup-02-no-proxy-entered.png"><img src="diff-tileDoesNothingBeforeTheSetup-02-no-proxy-entered.png" width="200"></a> |

### 新しい画面、なくなった画面

| 画面 | 変わった割合 | 前 | 後 | 違い(赤) |
| --- | --- | --- | --- | --- |
| tileDoesNothingBeforeTheSetup-03-ready | 新しい画面 |  | <a href="tileDoesNothingBeforeTheSetup-03-ready.png"><img src="tileDoesNothingBeforeTheSetup-03-ready.png" width="200"></a> |  |

### 小さな違い(画面の0.3%未満)

| 画面 | 変わった割合 | 前 | 後 | 違い(赤) |
| --- | --- | --- | --- | --- |
| tileTurnsProxyOnAndOff-01-tiles | 0.07% | <a href="before-tileTurnsProxyOnAndOff-01-tiles.png"><img src="before-tileTurnsProxyOnAndOff-01-tiles.png" width="200"></a> | <a href="tileTurnsProxyOnAndOff-01-tiles.png"><img src="tileTurnsProxyOnAndOff-01-tiles.png" width="200"></a> | <a href="diff-tileTurnsProxyOnAndOff-01-tiles.png"><img src="diff-tileTurnsProxyOnAndOff-01-tiles.png" width="200"></a> |
| tileTurnsProxyOnAndOff-02-tile-on | 0.07% | <a href="before-tileTurnsProxyOnAndOff-02-tile-on.png"><img src="before-tileTurnsProxyOnAndOff-02-tile-on.png" width="200"></a> | <a href="tileTurnsProxyOnAndOff-02-tile-on.png"><img src="tileTurnsProxyOnAndOff-02-tile-on.png" width="200"></a> | <a href="diff-tileTurnsProxyOnAndOff-02-tile-on.png"><img src="diff-tileTurnsProxyOnAndOff-02-tile-on.png" width="200"></a> |
| tileTurnsProxyOnAndOff-04-tile-off | 0.07% | <a href="before-tileTurnsProxyOnAndOff-04-tile-off.png"><img src="before-tileTurnsProxyOnAndOff-04-tile-off.png" width="200"></a> | <a href="tileTurnsProxyOnAndOff-04-tile-off.png"><img src="tileTurnsProxyOnAndOff-04-tile-off.png" width="200"></a> | <a href="diff-tileTurnsProxyOnAndOff-04-tile-off.png"><img src="diff-tileTurnsProxyOnAndOff-04-tile-off.png" width="200"></a> |

## 「こう動くべき」の一覧

### 最初の準備

| 番号 | 操作 | こうなるべき | 結果 | 画面 |
| --- | --- | --- | --- | --- |
| 1 | 許可を与える前にアプリを開く | 許可を与えるコマンドが表示され、プロキシの入力欄は使えない | ✅ | <a href="withoutPermissionExplainsHowToGrantIt-01-no-permission.png"><img src="withoutPermissionExplainsHowToGrantIt-01-no-permission.png" width="130"></a> |
| 2 | 表示されたコマンドをタップする | コマンドをほかのアプリに共有する画面が開く | ✅ | <a href="withoutPermissionExplainsHowToGrantIt-02-command-shared.png"><img src="withoutPermissionExplainsHowToGrantIt-02-command-shared.png" width="130"></a> |
| 3 | 許可を与えてからアプリに戻る | 説明が消え、プロキシの入力欄が使えるようになる | ✅ | <a href="withoutPermissionExplainsHowToGrantIt-03-permission-granted.png"><img src="withoutPermissionExplainsHowToGrantIt-03-permission-granted.png" width="130"></a> |

### プロキシ

| 番号 | 操作 | こうなるべき | 結果 | 画面 |
| --- | --- | --- | --- | --- |
| 4 | ホストとポートを入力し、「Use Proxy」をオンにする | 端末のプロキシが、入力したとおりに設定される | ✅ | <a href="appTurnsProxyOnAndOffAndKeepsTheInput-01-proxy-on.png"><img src="appTurnsProxyOnAndOffAndKeepsTheInput-01-proxy-on.png" width="130"></a> |
| 5 | 「Use Proxy」をオフにする | 端末のプロキシが解除される | ✅ | <a href="appTurnsProxyOnAndOffAndKeepsTheInput-02-proxy-off.png"><img src="appTurnsProxyOnAndOffAndKeepsTheInput-02-proxy-off.png" width="130"></a> |
| 6 | アプリを終了して、もう一度開く | 入力したホストとポートが残っている | ✅ | <a href="appTurnsProxyOnAndOffAndKeepsTheInput-03-restarted.png"><img src="appTurnsProxyOnAndOffAndKeepsTheInput-03-restarted.png" width="130"></a> |
| 7 | クイック設定の「Proxy」タイルをタップする | プロキシのオンとオフが切り替わる | ✅ | <a href="tileTurnsProxyOnAndOff-02-tile-on.png"><img src="tileTurnsProxyOnAndOff-02-tile-on.png" width="130"></a> <a href="tileTurnsProxyOnAndOff-04-tile-off.png"><img src="tileTurnsProxyOnAndOff-04-tile-off.png" width="130"></a> |
| 8 | アプリを開いたままタイルで切り替える。ホーム画面へ移ってからアプリに戻る | どちらでも、アプリの表示も切り替わっている | ✅ | <a href="tileTurnsProxyOnAndOff-03-app-after-the-tile.png"><img src="tileTurnsProxyOnAndOff-03-app-after-the-tile.png" width="130"></a> |
| 9 | 許可を与える前や、ホストとポートを入力する前に、タイルをタップする | タイルは使えないことがわかる暗い色で、何も変わらない | ✅ | <a href="tileDoesNothingBeforeTheSetup-01-no-permission.png"><img src="tileDoesNothingBeforeTheSetup-01-no-permission.png" width="130"></a> <a href="tileDoesNothingBeforeTheSetup-02-no-proxy-entered.png"><img src="tileDoesNothingBeforeTheSetup-02-no-proxy-entered.png" width="130"></a> <a href="tileDoesNothingBeforeTheSetup-03-ready.png"><img src="tileDoesNothingBeforeTheSetup-03-ready.png" width="130"></a> |

### ADB

| 番号 | 操作 | こうなるべき | 結果 | 画面 |
| --- | --- | --- | --- | --- |
| 10 | アプリの「Adb」をオフにし、またオンにする | ADBの接続が切れ、またつながる | ✅ | <a href="appAndTileTurnAdbOffAndOn-01-app-off.png"><img src="appAndTileTurnAdbOffAndOn-01-app-off.png" width="130"></a> <a href="appAndTileTurnAdbOffAndOn-02-app-on.png"><img src="appAndTileTurnAdbOffAndOn-02-app-on.png" width="130"></a> |
| 11 | クイック設定の「Adb」タイルで、オフにし、またオンにする | ADBの接続が切れ、またつながる | ✅ | <a href="appAndTileTurnAdbOffAndOn-03-tile-off.png"><img src="appAndTileTurnAdbOffAndOn-03-tile-off.png" width="130"></a> <a href="appAndTileTurnAdbOffAndOn-04-tile-on.png"><img src="appAndTileTurnAdbOffAndOn-04-tile-on.png" width="130"></a> |

### リンクとライセンス

| 番号 | 操作 | こうなるべき | 結果 | 画面 |
| --- | --- | --- | --- | --- |
| 12 | 「How to use」をタップする | GitHubにある使い方のページが開く | ✅ | <a href="linksAndLicensesOpen-02-How-to-use.png"><img src="linksAndLicensesOpen-02-How-to-use.png" width="130"></a> |
| 13 | 「Privacy policy」をタップする | プライバシーポリシーのページが開く | ✅ | <a href="linksAndLicensesOpen-03-Privacy-policy.png"><img src="linksAndLicensesOpen-03-Privacy-policy.png" width="130"></a> |
| 14 | 「Open source licenses」をタップする | ライセンスの一覧が開き、名前をタップすると本文が開く。どちらも、ステータスバーの時計は白 | ✅ | <a href="linksAndLicensesOpen-01-licenses.png"><img src="linksAndLicensesOpen-01-licenses.png" width="130"></a> <a href="linksAndLicensesOpen-04-license-text.png"><img src="linksAndLicensesOpen-04-license-text.png" width="130"></a> |

### 端末の状態が変わったとき

| 番号 | 操作 | こうなるべき | 結果 | 画面 |
| --- | --- | --- | --- | --- |
| 15 | 横向きで使う | いちばん下のボタンまでスクロールして、タップできる | ✅ | <a href="landscapeReachesTheLastButton-01-landscape.png"><img src="landscapeReachesTheLastButton-01-landscape.png" width="130"></a> <a href="landscapeReachesTheLastButton-02-landscape-scrolled.png"><img src="landscapeReachesTheLastButton-02-landscape-scrolled.png" width="130"></a> |
| 16 | 日本語の設定でアプリを開く | 日本語で表示される | ✅ | <a href="japaneseIsShown-01-no-permission.png"><img src="japaneseIsShown-01-no-permission.png" width="130"></a> <a href="japaneseIsShown-02-japanese.png"><img src="japaneseIsShown-02-japanese.png" width="130"></a> |
| 17 | 使っている途中で、折りたたみ端末を開閉する | 入力した内容とスイッチの状態が変わらない | ✅ | <a href="inputStaysWhenTheDeviceChanges-01-unfolded.png"><img src="inputStaysWhenTheDeviceChanges-01-unfolded.png" width="130"></a> <a href="inputStaysWhenTheDeviceChanges-02-folded.png"><img src="inputStaysWhenTheDeviceChanges-02-folded.png" width="130"></a> |
| 18 | 使っている途中で、画面の向きを変える | 入力した内容とスイッチの状態が変わらない | ✅ | <a href="inputStaysWhenTheDeviceChanges-03-landscape.png"><img src="inputStaysWhenTheDeviceChanges-03-landscape.png" width="130"></a> <a href="inputStaysWhenTheDeviceChanges-04-portrait.png"><img src="inputStaysWhenTheDeviceChanges-04-portrait.png" width="130"></a> |
| 19 | 使っている途中で、端末の言語を日本語に変える | 日本語の表示に変わり、入力した内容とスイッチの状態は変わらない | ✅ | <a href="inputStaysWhenTheDeviceChanges-05-japanese.png"><img src="inputStaysWhenTheDeviceChanges-05-japanese.png" width="130"></a> |

## 試験ごとの画面

### ✅ appAndTileTurnAdbOffAndOn

<img src="appAndTileTurnAdbOffAndOn-01-app-off.png" width="260" title="appAndTileTurnAdbOffAndOn-01-app-off">
<img src="appAndTileTurnAdbOffAndOn-02-app-on.png" width="260" title="appAndTileTurnAdbOffAndOn-02-app-on">
<img src="appAndTileTurnAdbOffAndOn-03-tile-off.png" width="260" title="appAndTileTurnAdbOffAndOn-03-tile-off">
<img src="appAndTileTurnAdbOffAndOn-04-tile-on.png" width="260" title="appAndTileTurnAdbOffAndOn-04-tile-on">

### ✅ japaneseIsShown

<img src="japaneseIsShown-01-no-permission.png" width="260" title="japaneseIsShown-01-no-permission">
<img src="japaneseIsShown-02-japanese.png" width="260" title="japaneseIsShown-02-japanese">

### ✅ withoutPermissionExplainsHowToGrantIt

<img src="withoutPermissionExplainsHowToGrantIt-01-no-permission.png" width="260" title="withoutPermissionExplainsHowToGrantIt-01-no-permission">
<img src="withoutPermissionExplainsHowToGrantIt-02-command-shared.png" width="260" title="withoutPermissionExplainsHowToGrantIt-02-command-shared">
<img src="withoutPermissionExplainsHowToGrantIt-03-permission-granted.png" width="260" title="withoutPermissionExplainsHowToGrantIt-03-permission-granted">

### ✅ inputStaysWhenTheDeviceChanges

<img src="inputStaysWhenTheDeviceChanges-01-unfolded.png" width="260" title="inputStaysWhenTheDeviceChanges-01-unfolded">
<img src="inputStaysWhenTheDeviceChanges-02-folded.png" width="260" title="inputStaysWhenTheDeviceChanges-02-folded">
<img src="inputStaysWhenTheDeviceChanges-03-landscape.png" width="260" title="inputStaysWhenTheDeviceChanges-03-landscape">
<img src="inputStaysWhenTheDeviceChanges-04-portrait.png" width="260" title="inputStaysWhenTheDeviceChanges-04-portrait">
<img src="inputStaysWhenTheDeviceChanges-05-japanese.png" width="260" title="inputStaysWhenTheDeviceChanges-05-japanese">

### ✅ linksAndLicensesOpen

<img src="linksAndLicensesOpen-01-licenses.png" width="260" title="linksAndLicensesOpen-01-licenses">
<img src="linksAndLicensesOpen-02-How-to-use.png" width="260" title="linksAndLicensesOpen-02-How-to-use">
<img src="linksAndLicensesOpen-03-Privacy-policy.png" width="260" title="linksAndLicensesOpen-03-Privacy-policy">
<img src="linksAndLicensesOpen-04-license-text.png" width="260" title="linksAndLicensesOpen-04-license-text">

### ✅ tileTurnsProxyOnAndOff

<img src="tileTurnsProxyOnAndOff-01-tiles.png" width="260" title="tileTurnsProxyOnAndOff-01-tiles">
<img src="tileTurnsProxyOnAndOff-02-tile-on.png" width="260" title="tileTurnsProxyOnAndOff-02-tile-on">
<img src="tileTurnsProxyOnAndOff-03-app-after-the-tile.png" width="260" title="tileTurnsProxyOnAndOff-03-app-after-the-tile">
<img src="tileTurnsProxyOnAndOff-04-tile-off.png" width="260" title="tileTurnsProxyOnAndOff-04-tile-off">

### ✅ appTurnsProxyOnAndOffAndKeepsTheInput

<img src="appTurnsProxyOnAndOffAndKeepsTheInput-01-proxy-on.png" width="260" title="appTurnsProxyOnAndOffAndKeepsTheInput-01-proxy-on">
<img src="appTurnsProxyOnAndOffAndKeepsTheInput-02-proxy-off.png" width="260" title="appTurnsProxyOnAndOffAndKeepsTheInput-02-proxy-off">
<img src="appTurnsProxyOnAndOffAndKeepsTheInput-03-restarted.png" width="260" title="appTurnsProxyOnAndOffAndKeepsTheInput-03-restarted">

### ✅ landscapeReachesTheLastButton

<img src="landscapeReachesTheLastButton-01-landscape.png" width="260" title="landscapeReachesTheLastButton-01-landscape">
<img src="landscapeReachesTheLastButton-02-landscape-scrolled.png" width="260" title="landscapeReachesTheLastButton-02-landscape-scrolled">

### ✅ tileDoesNothingBeforeTheSetup

<img src="tileDoesNothingBeforeTheSetup-01-no-permission.png" width="260" title="tileDoesNothingBeforeTheSetup-01-no-permission">
<img src="tileDoesNothingBeforeTheSetup-02-no-proxy-entered.png" width="260" title="tileDoesNothingBeforeTheSetup-02-no-proxy-entered">
<img src="tileDoesNothingBeforeTheSetup-03-ready.png" width="260" title="tileDoesNothingBeforeTheSetup-03-ready">
