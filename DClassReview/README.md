# D类股票复盘助手 V1.0（安卓原型）

- Kotlin + Jetpack Compose 原生 Android 应用
- 首页、市场复盘、股票发现、股票跟踪、复盘报告
- K线蜡烛图与成交量柱状图界面示意
- 量价诊断提示、每日人工复盘输入、手动添加跟踪股票

## 重要说明
本版本为可安装的界面原型，不是完整行情终端：
- K线、成交量和个股涨跌均为演示占位，不能作为真实交易依据。
- 尚未接入全部A股行情源。
- 尚未实现 Room 本地持久化、收盘后自动行情更新、历史判断审计及 PDF/Excel 导出。
- 输入内容目前只保留在当前应用运行期间。
- D1-D5 分类为初版工作分类，后续可调整。

## 编译
GitHub Actions 会自动构建。打开仓库 Actions，选择 Build DClassReview APK，等待成功后下载 DClassReview-debug-apk Artifact，解压得到 app-debug.apk。
