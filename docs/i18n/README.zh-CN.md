# AquaRoute — 泳池 LSI 计算器 &amp; 服务路线控制台

**AquaRoute** (`com.northfield.aquaroute`) 是一款专为泳池服务技师和独立路线运营商打造的离线优先安卓现场控制台。无需强制登录或受云端束缚，即可计算精准的兰格里尔饱和指数 (LSI) 平衡、按池壁表面计算药剂投放量、在无信号区域勾选站点，以及分享业主服务摘要或品牌 PDF 门挂报告。

## 核心功能
- **实时半圆形 LSI 仪表控制台：** 当您调整 pH、水温、钙硬度、总碱度、CYA、TDS/盐分时，`-0.50` 至 `+0.50` 的兰格里尔饱和指数平衡弧在“具腐蚀性”、“水质平衡”和“易结垢”之间平滑过渡。
- **精准化学药剂投加处方引擎：** 针对矩形、椭圆形、肾形、自由形泳池容积及石膏、乙烯基、玻璃钢表面，计算液氯 (12.5%)、盐酸 (31.45%)、小苏打、氯化钙和 CYA 稳定剂的精确 `fl oz`、`oz`、`lbs`（或公制 `mL`/`g`）调整量。
- **横向路线站点轮播：** 左右滑动查看包含门禁密码、过滤器 PSI 日志、篮筐/池壁/吸尘检查清单的当日泳池站点，并即时分享业主短信摘要。
- **Jetpack Glance 主屏幕小组件 &amp; 通知栏快捷操作：** 从主屏幕查看剩余站点和下一个门禁密码，或直接在通知栏中将站点标记为完成。
- **AquaRoute Pro (`Google Play Billing v8`)：** 解锁带作业前/后照片选择器的品牌 PDF 门挂报告、Gemini 2.5 Flash 试纸与盐氯机诊断、12 个月 LSI 趋势图表、药剂成本分析及可选的租户隔离 Cloud Firestore 备份。

## 构建 &amp; 验证
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## 隐私 &amp; 支持
- **开发商：** Northfield Software LTD (英国伯明翰)
- **支持邮箱：** `support@northfieldsoftware.co.uk`
- **隐私政策：** [PRIVACY_POLICY.zh-CN.md](PRIVACY_POLICY.zh-CN.md)
