# 从源码构建 Never Lose

根工程名为 `NeverLose`。以下命令从仓库根目录执行。请使用纯 ASCII 工程路径，中文路径可能使 `compileStandardDebugAidl` 抛出 `MalformedInputException`。

## 工具链

| 工具 | 版本 |
| --- | --- |
| JDK | 21，需包含 javac |
| Gradle | 8.14.4，使用仓库的 Wrapper |
| Android SDK | Platform 36、Build Tools 36.1.0、Platform Tools |
| 构建原生库 | Go 1.25（libcore）及 Go 1.26（Xray，可通过 GOTOOLCHAIN=auto 获取）、Android NDK 25.0.8775105、Bash |

将 `JAVA_HOME` 指向 JDK，`ANDROID_HOME` 指向 SDK，确保 `java`、`javac` 和 `go` 在 PATH 中。首次构建需要联网获取 Gradle、Maven 和 Go 依赖。

## 准备原生库

Android 模块依赖 `app/libs/libcore.aar` 和 `app/libs/xray/<ABI>/libnlxray.so`。若已有与当前源码匹配的两套库，可直接进入 Gradle 步骤。更换内核或修改 Go 代码后需要重建。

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
bash xray/build.sh
(cd xray && go test ./...)
```

`libcore/go.mod` 使用同级 `sing-box/` 源码。若在临时目录构建时出现 `error obtaining VCS status`，可仅对构建命令使用 `GOFLAGS=-buildvcs=false bash build.sh`。

## 测试与打包

```bash
bash gradlew --no-daemon --max-workers=4 :app:testStandardDebugUnitTest :app:assembleStandardDebug
bash gradlew --no-daemon --max-workers=4 :app:assembleStandardRelease
```

Windows PowerShell 示例（先准备好 AAR 与三种架构的 Xray 库，按实际安装位置调整路径）：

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

## Android 命名空间与升级兼容

应用源码根目录为 [com.neverlose.android](../app/src/main/java/com/neverlose/android/)，Gradle 的 `namespace` 也使用这个名称。正式版的 `applicationId` 从 `nb4a.properties` 中的 `PACKAGE_NAME` 读取，调试版追加 `.debug`。静态快捷方式按构建变体引用实际安装包名。

| 目录 | 内容 |
| --- | --- |
| `ui`、`presentation`、`features` | 界面、页面状态和工具功能 |
| `bg`、`aidl` | VPN 服务、订阅更新和跨进程接口 |
| `core`、`fmt` | 内核桥接、协议模型和配置生成 |
| `components`、`widget` | 独立工具与界面组件 |
| `database` | Room 数据库、数据访问和偏好设置 |

数据库类改名后，Room 历史结构文件随类名迁移到 [app/schemas](../app/schemas/)。不要仅为包名调整修改数据库文件名、表结构或版本号。

应用保留已安装外部插件使用的查询动作、元数据键和 URI 标识。WorkManager 会存储任务类全名，旧版订阅任务由 `NeverLose` 的 WorkerFactory 转交给当前实现。清理旧名称时应保留这些兼容标识。

升级测试请从同一签名、同一安装包名的旧版本覆盖安装，检查节点、分组、规则、订阅更新、VPN 连接和插件发现。桌面固定图标或快捷设置磁贴若仍指向旧组件，可移除后重新添加。

## 16 KB 原生库检查

标准构建的 `libcore/build.sh` 给外部链接器传递 `-Wl,-z,max-page-size=16384`。修改此参数后必须重新构建 AAR。只重新打包或运行 zipalign 不会改变 ELF 程序头。默认 APK 不压缩原生库，因此 APK 大小可能增加。

从仓库根目录运行以下检查，要求 Python 3、已配置的 `ANDROID_HOME` 和 Build Tools 36.1.0。

```bash
python3 ci/check_android.py app/libs/libcore.aar
python3 ci/check_android.py app/build/outputs/apk/standard/debug
python3 ci/check_android.py app/build/outputs/apk/standard/release
```

脚本检查 ELF 架构、每个 PT_LOAD 段的对齐及虚拟地址与文件偏移的同余关系。APK 还要包含全部三种独立架构包，原生库必须未压缩、满足 `zipalign -c -P 16 4`，且许可文件与源码一致。手动添加到 `app/executableSo` 的可执行插件依赖解压安装，构建会回退到旧打包策略。这类定制包不能通过标准包检查。

在测试设备上运行 `adb shell getconf PAGE_SIZE`，分别选用返回 4096 和 16384 的设备验证。覆盖安装后检查冷启动、VPN 授权、连接、切线、停止及进程重启；ELF 和 ZIP 静态检查无法覆盖运行时硬编码页大小等问题。

## 持续集成与发布

[Android CI](../.github/workflows/android-ci.yml) 复用 [原生库工作流](../.github/workflows/libcore.yml)，缓存命中后仍会检查 AAR。Standard 与 Preview 各自测试 Debug 和 Release，产物按三个 ABI 拆分，测试报告保留 7 天。任务彼此独立，一个组合失败不会取消其他组合。

发布工作流仅限可信分支手动触发。可在仓库 Actions Secrets 内配置 `KEYSTORE_BASE64`、`KEYSTORE_PASS`、`ALIAS_NAME`、`ALIAS_PASS`；未配置时可以在私有环境离线签名并单独上传已签名的 APK。自动正式发布会核对证书指纹和标签，拒绝未签名或证书不匹配的包。请勿把签名文件、密码、私有配置或其编码内容提交到仓库。

每次发布需明确指出修改内容和日期，在相同渠道提供对应标签的完整源码、构建与安装说明，保留上游授权和署名。修改许可清单时同步更新 `app/build.gradle.kts` 和 `ci/check_android.py`。
