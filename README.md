# 向上 · 自律打卡（Android）

简洁的中文个人习惯打卡 App。首页聚焦每日/每周习惯与完成进度；另有早晚复盘、月度报告、自定义习惯、数据导入导出。

## 自动生成 APK
进入 **Actions → Build Android APK → Run workflow**。运行成功后，在运行页面底部 **Artifacts** 下载 `XiangShang-Habit-Android-APK`，解压得到 `app-debug.apk`。向 main 推送代码也会自动触发构建。

首次安装时，安卓系统可能提示允许文件管理器/浏览器“安装未知应用”。

## 项目说明
- Android 原生 Activity + WebView，页面资源内置在 APK 中，可离线运行。
- 打卡与复盘数据保存在应用本地；卸载或清除应用数据前，请先导出 JSON 备份。
- 已接入 Android 系统文件选择器导入备份、系统文件保存导出备份，以及系统剪贴板复制月报。
- 早晚提醒目前在 App 运行时检查；关闭 App 后不能保证后台准时触发。
- 当前自动产物为个人测试用 debug APK。

## 本地构建
使用 JDK 17、Gradle 8.13 与 Android SDK Platform 35 执行 `gradle --no-daemon assembleDebug`。APK 输出：`app/build/outputs/apk/debug/app-debug.apk`。
