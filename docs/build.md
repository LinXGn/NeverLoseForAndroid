# 从源码构建 Never Lose

根工程名为 `NeverLose`。以下命令从仓库根目录执行。请使用纯 ASCII 工程路径，中文路径可能使 `compileStandardDebugAidl` 抛出 `MalformedInputException`。

## 工具链

| 工具 | 版本 |
| --- | --- |
| JDK | 21，需包含 javac |
| Gradle | 8.14.4，使用仓库的 Wrapper |
| Android SDK | Platform 36、Build Tools 36.1.0、Platform Tools |
| 构建原生库 | Go 1.25、Android NDK 25.0.8775105、Bash |

将 `JAVA_HOME` 指向 JDK，`ANDROID_HOME` 指向 SDK，确保 `java`、`javac` 和 `go` 在 PATH 中。首次构建需要联网获取 Gradle、Maven 和 Go 依赖。

## 准备原生库

Android 模块依赖 `app/libs/libcore.aar`。若已有与当前源码匹配的 AAR，可直接进入 Gradle 步骤。更换内核或修改 Go 代码后需要重建。

在 Linux 或 WSL 中运行以下命令。初始化脚本会整理 Go 依赖并安装 gomobile，建议在干净检出中运行，提交前检查依赖文件变更。

```bash
export GOPATH="$(go env GOPATH)"
export PATH="$GOPATH/bin:$JAVA_HOME/bin:$PATH"
(
  cd libcore &&
  bash init.sh &&
  bash build.sh
)
test -s app/libs/libcore.aar
```

`libcore/go.mod` 使用同级 `sing-box/` 源码。若在临时目录构建时出现 `error obtaining VCS status`，可仅对构建命令使用 `GOFLAGS=-buildvcs=false bash build.sh`。

## 测试与打包

```bash
bash gradlew --no-daemon --max-workers=4 :app:testStandardDebugUnitTest :app:assembleStandardDebug
bash gradlew --no-daemon --max-workers=4 :app:assembleStandardRelease
```

Windows PowerShell 示例（先准备好 AAR，按实际安装位置调整路径）：

```powershell
$env:JAVA_HOME='D:\toolchain\jdk21'
$env:ANDROID_HOME="$env:LOCALAPPDATA\Android\Sdk"
Set-Location D:\NeverLoseForAndroid
.\gradlew.bat --no-daemon :app:testStandardDebugUnitTest :app:assembleStandardDebug --console=plain
```

- 单元测试报告位于 `app/build/reports/tests/testStandardDebugUnitTest/index.html`。
- APK 位于 `app/build/outputs/apk/standard/debug/` 或 `app/build/outputs/apk/standard/release/`。
- 使用 `adb shell getprop ro.product.cpu.abilist` 确认架构，再使用 `adb install -r 文件名.apk` 安装对应的已签名 APK。

## 发布约定

在 `nb4a.properties` 中递增 VERSION_NAME 和 VERSION_CODE。实际版本码为 VERSION_CODE 乘以 5。未配置正式签名时，Release 产物为 unsigned，需要签名后才能安装。签名文件和密码不得提交到 Git 或 Release。

最新正式版使用 `v主版本.次版本.修订号` 标签。每个 APK 命名为 `NeverLose-版本号-架构.apk`，文件名中的版本号不含 v。应用内更新按此规则和设备 ABI 顺序匹配 GitHub 附件。发布前检查版本码、签名证书、架构和 `SHA256SUMS.txt`，上传完成后再将草稿发布为 Latest。
