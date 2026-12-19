# Never Lose For Android

> 内部名称：**Never Loser**

基于 sing-box 的 Android 网络客户端。项目从本机 `MikuBoxForAndroid`（NekoBox for Android / sing-box 定制分支）派生：代理内核、订阅、分组、路由、工具等功能沿用 MikuBox 的实现，界面整体按 Quantumult X 的布局与视觉风格重写。

- 桌面显示名称：**Never Lose For Android**
- 应用内 / 内部名称：**Never Loser**（启动页、首页标题、关于页）
- 包名：`com.neverlose.android`（debug 为 `com.neverlose.android.debug`）
- 版本：`1.0.0`（versionCode 5）
- 根工程名：`NeverLose`

## 界面

所有主导航页面都是 `com.neverlose.ui` 下的 Compose 页面，接入方式仍沿用 MikuBox 的 Fragment + ViewModel。公共视觉组件在 `QxTheme.kt`（iOS 系统色、白色圆角分组卡片、开关、行、对话框、底部圆形工具栏）。

| 页面 | 文件 | 说明 |
|---|---|---|
| 启动页 | `SplashActivity` + `res/layout/qx_activity_splash.xml` | 白底，居中的 Never Loser 图标（`neverlose_logo.jpg`）、Never Loser 标题、Never Lose For Android 副标题、底部版本号 |
| 首页 | `QxHomeScreen.kt` | 顶部当前节点信息 + 代理总开关；彩色模块卡片（节点 / 分流规则 / 策略组 / 日志）；PROXY 节点卡片与节点列表；底部改用统一悬浮胶囊导航栏 |
| 节点 | `QxNodesScreen.kt` | 分组切换、搜索、节点列表（延迟、选中态）、节点操作菜单（编辑 / 分享二维码 / 复制链接 / 删除） |
| 策略组 | `QxGroupsScreen.kt` | 订阅/本地分组列表、流量配额进度、到期天数、更新时间、更新进度、分组操作菜单 |
| 分流规则 | `QxRouteScreen.kt` | 规则资源入口、规则列表（开关 / 排序 / 编辑 / 删除）、添加规则 |
| 日志 | `QxLogScreen.kt` | 级别过滤（ALL / WARN / ERROR）、搜索、刷新、发送、清空 |
| 网络工具 | `QxToolsScreen.kt` | 6 个工具入口、备份 / 分享备份 / 恢复 / 重置设置 |
| 设置 | `QxSettingsScreen.kt` | 通用、网络、DNS、规则、外观、其他、关于 子页；复用 MikuBox 的 `SettingsViewModel` 和 `SettingsScreenCallbacks`；服务模式、深色模式使用胶囊分段选择器 |
| 关于 | `QxAboutScreen.kt` | 图标、Never Loser 名称、版本、包名、构建日期、内核、许可 |

同步清理：

- 启动入口改为 `SplashActivity`，`WelcomeActivity` 与旧启动布局已删除。
- `MainActivity` 中 Miku 风格的欢迎 Lottie、雪花、底部悬浮统计栏/FAB/快捷按钮、抽屉导航全部不再显示（抽屉固定锁定关闭）。
- 设置、节点、分组、分流、日志、工具、关于这些 Fragment 已改为调用新的 `Qx*` 界面。
- 旧的 `top.nkbe.mikubox.ui.page.*` 页面文件仍保留在仓库中（暂未被调用），后续可删除。

本轮更新（2026-12-19，第二次迭代）：

- 配色改为蓝紫色强调色 + 浅灰紫背景，卡片圆角 18dp（`QxTheme.kt` 的 `QxPalette`），`MikuBoxTheme` 的主色也强制为同一套配色，使添加节点面板、协议编辑页等复用 Miku 组件的页面颜色一致。
- 新增悬浮胶囊底部导航 `QxFloatingNav.kt`（首页 / 节点 / 工具 / 设置，选中项为蓝紫胶囊 + 白色图标），作为 `MainActivity` 的 Compose 覆盖层；首页原有的 6 个圆形按钮底栏已移除。节点、工具、设置、首页四个根页面底部留出 104dp 内容边距避免被挡住。
- 新增 `QxSegmented` 胶囊分段选择器，用于"服务模式"（VPN / 仅代理）与"深色模式"。
- 修复崩溃：`QxHomeFragment` 之前未实现 `ProfileMenuBottomSheet.OnOptionClickListener`，点击"添加节点"会抛 `must implement OnOptionClickListener`；现已实现并补齐扫码、剪贴板、文件导入及全部协议编辑入口。
- 删除未被引用的 `top.nkbe.mikubox.ui.page.about.AboutScreen.kt`。

## 构建

环境（已在本机验证）：

- JDK 21：`D:\toolchain\jdk21`
- Android SDK：`C:\Users\LENOVO\AppData\Local\Android\Sdk`（compileSdk 36，build-tools 36.1.0）
- Gradle 8.14.4（`gradlew.bat` 使用本地缓存）

**项目路径必须是纯 ASCII。** 在中文目录（例如 `D:\工作目录\...`）下 `compileMikuboxDebugAidl` 会抛 `MalformedInputException`。项目位于 `D:\NeverLoseForAndroid`。

```powershell
$env:JAVA_HOME='D:\toolchain\jdk21'
Set-Location D:\NeverLoseForAndroid
.\gradlew.bat --no-daemon :app:assembleMikuboxDebug --console=plain
```

产物：`app/build/outputs/apk/mikubox/debug/NeverLose-1.0.0-<abi>-debug.apk`（arm64-v8a / armeabi-v7a / x86_64）。

## 相对派生源修复的编译问题

- `ConfigBuilder.kt`：`Rule_DefaultOptions.port` 是 `List<Integer>`，原代码传入 `String`，改为 `pastBean.serverPort`。
- `SnellBean.java`：`new Creator<...>()` 误用了 `Parcelable.Creator`，改为 `new CREATOR<...>()`。

## 已知事项

- 在 vivo Android 17（16 KB 页面大小）设备上首次安装调试包时，系统会弹出 16 KB 对齐兼容性提示，涉及 `libgojni.so` 与 `libandroidx.graphics.path.so`；解除提示后可正常运行。如需彻底消除需要按 16 KB 对齐重新构建原生库。
- 首页与节点的“测速”沿用 MikuBox 的测速逻辑（`ConfigurationFragment.urlTest`）。
- 重写、MitM、脚本、抓包等 Quantumult X 特性在 MikuBox 基线中不存在，本版本未实现。

## 来源与许可

- 代码派生自 MikuBoxForAndroid（NekoBox for Android / sing-box），许可见 `LICENSE`（GPL-3.0）与 `AUTHORS`。
- Quantumult X 是闭源商业应用。本项目的界面是对其布局思路的独立实现，不包含 Quantumult X 的代码、图标或素材。
- 开屏图标 `neverlose_logo.jpg` 为本项目自定义素材。
