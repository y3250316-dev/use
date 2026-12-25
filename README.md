# 今日节日（Android）

蓝色天气日历与桌面小组件，最低支持 Android 10（API 29）。

## 版本 1.5.0
- 3×1 标准天气卡片、3×2 扩展节日卡片。
- 实时天气、当前气温、当日最高/最低气温。
- 天气状况与昼夜联动的本地渐变背景。
- 默认城市为 San Francisco，可搜索、收藏和切换城市。
- 主题颜色与渐变透明度可调整。
- 无 GPS 定位权限；天气数据不可用时保留缓存。
- 天气数据来自 Open-Meteo，界面标注来源。

## 隐私与网络
天气和城市搜索需要联网，因此应用申请 INTERNET 和 ACCESS_NETWORK_STATE 权限；不会申请位置权限。天气数据由 Open-Meteo 提供。

## 构建
推送到 main 或在 GitHub Actions 手动运行 Build Android APK，可在 Actions 运行记录的 Artifacts 下载 debug APK。
