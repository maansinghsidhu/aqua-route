# プライバシーポリシー — AquaRoute

**発効日：** 2026年12月28日  
**開発元：** Northfield Software LTD  
**住所：** 89 Queens Head Road, Birmingham, UK  
**連絡先メールアドレス：** support@northfieldsoftware.co.uk  
**電話番号：** +447821354276  

## 1. オフラインファーストアーキテクチャ
AquaRouteは100%オフラインで動作するように設計されています。プールストップ、ゲートコード、水質測定値、薬剤投与ログ、サービスチェックリストは、Android RoomとDataStoreを使用してデバイス上にローカルに保存されます。コアとなるLSI計算機、ルートチェックリスト、SMS概要ツールを使用するためにアカウントを作成したりサインインしたりする必要は一切ありません。

## 2. 機密性の高い権限の不使用とフォトピッカー
AquaRouteは、カメラ、位置情報、連絡先、広範なストレージ権限を要求しません。ドアハンガーPDFに作業前後のプール写真を添付したり、AI診断で試験紙や機器パットの写真を分析したりする場合、AquaRouteは権限不要のAndroidシステムフォトピッカーを使用するため、アプリがアクセスするのは選択した特定の画像のみとなります。

## 3. オプションのクラウド同期 &amp; AI診断（Pro）
- **オプションのGoogleサインイン &amp; Firestore同期：** 設定内でGoogle Credential Managerを介してサインインすることを選択した場合、ルートストップ、水質ログ、テンプレート、設定は、認証されたユーザーIDに厳密にスコープされたテナント分離型のCloud Firestoreデータベース（`aqua-route`）に同期されます（`/users/{uid}/...`）。いつでもサインアウトできます。
- **AI試験紙 &amp; 機器パッド診断：** オンラインでAI診断をトリガーすると、選択した画像と症状テキストが、水質測定値と修復手順を生成する目的のみでFirebase AI Logic（`gemini-2.5-flash`）を介して送信されます。広告識別子や行動追跡SDKは一切含まれていません。

## 4. Google Play Billing
アプリ内サブスクリプションおよび買い切り無期限版（`aquaroute_pro_monthly`、`aquaroute_pro_yearly`、`aquaroute_pro_lifetime`）は、Google Play Billingによって安全に処理されます。Northfield Software LTDは決済カードの詳細を収集または保存しません。

## 5. データのエクスポート、削除 &amp; お問い合わせ
いつでもルートおよび水質ログ全体をCSVまたはJSONとしてエクスポートしたり、アプリ内で個別のプールストップを削除したりできます。データ削除リクエストやプライバシーに関するご質問は、**support@northfieldsoftware.co.uk** までメールでお問い合わせください。
