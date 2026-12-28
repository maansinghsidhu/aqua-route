# 隐私政策 — AquaRoute

**生效日期：** 2026年12月28日  
**开发商：** Northfield Software LTD  
**地址：** 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** support@northfieldsoftware.co.uk  
**电话：** +447821354276  

## 1. 离线优先架构
AquaRoute 旨在 100% 离线运行。泳池站点、门禁密码、水质读数、化学药剂投加日志和服务检查清单均使用 Android Room 和 DataStore 本地存储在您的设备上。您无需创建账号或登录即可使用核心 LSI 计算器、路线检查清单或短信摘要工具。

## 2. 零敏感权限与系统照片选择器
AquaRoute 不会请求相机、定位、联系人或广泛的存储权限。当您将作业前/后的泳池照片附加到门挂 PDF 或使用 AI 诊断分析试纸及设备面板照片时，AquaRoute 使用零权限的 Android 系统照片选择器，确保应用只能访问您明确选择的特定图片。

## 3. 可选云同步与 AI 诊断（Pro）
- **可选的 Google 登录与 Firestore 同步：** 如果您选择在设置中通过 Google Credential Manager 登录，您的泳池站点、水质日志、模板和偏好设置将同步至严格限定在您已认证用户 ID 下的租户隔离 Cloud Firestore 数据库（`aqua-route`，路径 `/users/{uid}/...`）。您可以随时退出登录。
- **AI 试纸与设备面板诊断：** 当您在线触发 AI 诊断时，所选图片和症状文本将通过 Firebase AI Logic（`gemini-2.5-flash`）发送，仅用于生成水质读数和修复步骤。其中不包含任何广告标识符或行为跟踪 SDK。

## 4. Google Play 计费
应用内订阅和买断制永久解锁（`aquaroute_pro_monthly`、`aquaroute_pro_yearly`、`aquaroute_pro_lifetime`）均通过 Google Play 计费安全处理。Northfield Software LTD 不会收集或存储支付卡明细。

## 5. 数据导出、删除与联系方式
您可以随时将完整的路线和水质日志导出为 CSV 或 JSON，或者在应用中直接删除单个泳池站点。如有数据删除请求或隐私相关问题，请发送电子邮件至 **support@northfieldsoftware.co.uk**。
