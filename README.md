# Never Lose For Android

> 内部名称：**Never Lose**

基于 sing-box 的 Android 网络客户端。

- 桌面显示名称：**Never Lose For Android**
- 应用内 / 内部名称：**Never Lose**（启动页、首页标题、关于页）
- 包名：`com.neverlose.android`（debug 为 `com.neverlose.android.debug`）
- 版本：`2.3.1`（versionCode 40）
- 根工程名：`NeverLose`

## 构建

环境（已在本机验证）：

- JDK 21：`D:\toolchain\jdk21`
- Android SDK：`C:\Users\LENOVO\AppData\Local\Android\Sdk`（compileSdk 36，build-tools 36.1.0）
- Gradle 8.14.4（`gradlew.bat` 使用本地缓存）

**项目路径必须是纯 ASCII。** 在中文目录（例如 `D:\工作目录\...`）下 `compileStandardDebugAidl` 会抛 `MalformedInputException`。项目位于 `D:\NeverLoseForAndroid`。

```powershell
$env:JAVA_HOME='D:\toolchain\jdk21'
Set-Location D:\NeverLoseForAndroid
.\gradlew.bat --no-daemon :app:assembleStandardDebug --console=plain
```

产物：`app/build/outputs/apk/standard/debug/NeverLose-2.3.1-<abi>-debug.apk`（arm64-v8a / armeabi-v7a / x86_64）。

## 已知事项

- 在 vivo Android 17（16 KB 页面大小）设备上首次安装调试包时，系统会弹出 16 KB 对齐兼容性提示，涉及 `libgojni.so` 与 `libandroidx.graphics.path.so`；解除提示后可正常运行。如需彻底消除需要按 16 KB 对齐重新构建原生库。

## 来源与许可

- Quantumult X 是闭源商业应用。本项目的界面是对其布局思路的独立实现，不包含 Quantumult X 的代码、图标或素材。
- 开屏图标 `neverlose_logo.jpg` 为本项目自定义素材。
