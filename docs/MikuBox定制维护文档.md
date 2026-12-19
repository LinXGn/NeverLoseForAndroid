# MikuBox 定制版 · 维护文档

> 项目：MikuBox（基于 NekoBox / sing-box 的 Android 客户端）
> 定制：小南（英文名 Nari）
> 版本：Miku Infinity ∞（VERSION_NAME=Infinity）
> 文档更新：2026-12-09
> 适用产物：见「三、产物清单」

---

## 一、项目概览

| 项 | 值 |
|---|---|
| 源码项目 | `D:\工作目录\MikuBoxForAndroid` |
| 构建副本（ASCII 路径） | `D:\mikubox` |
| 本体包名 | `top.uwu.mikubox`（debug 后缀 `.debug`） |
| Mieru 插件包名 | `moe.matsuri.exe.mieru` |
| 内核 | sing-box（mikubox-main 分支，1.14 时代） |
| 本地 libcore | `app/libs/libcore.aar`（可由 `buildScript/lib/core/build.sh` 重编） |
| 版本号 | `1.6.2`（versionCode 62×5=310）；显示名 `Miku Infinity ∞` |
| 作者署名 | Nari |

---

## 二、定制内容

### 2.1 版本与署名

- `nb4a.properties` → `VERSION_NAME=Infinity`
- `SagerNet.appVersionNameForDisplay` 固定返回 `"Miku Infinity ∞"`（无数字、无 DEBUG 后缀）
- 开屏文案（全语言）：`uwu_splash_title = "Miku Infinity ∞"`，`uwu_splash_summary = "Made by Nari"`
- 作者名统一为 **Nari**（替换了所有「小南」：关于页、设置页维护者卡片、各语言资源）

### 2.2 猫娘语言包

- 中文资源 `values-zh-rCN/strings.xml` 全量可爱化：853 条中文，404 条带「喵」，18 个按钮改可爱动作词
- 规则：句子/提示/错误/状态句末加「喵~/喵/呀/啦」；按钮与菜单按规范保持干净（协议名、参数、单位不动）
- 语言选择项移到设置页顶部（「通用设置」第一行），方便切换
- 详细规范与样例见 `D:\工作目录\猫娘语言包_规范与样例.txt`

### 2.3 通知栏

- 标题：`[组名] 节点名喵~`
- 速度行：`小猫: ↑ ↓` / `直连: ↑ ↓`
- 按钮：`收爪`（停止）/ `换线路`（切换）/ `重新连`（重置连接）

### 2.4 设置页文案

- 设置 → 小窝、语言 → 话话、自动连接 → 自动连上、运行模式 → 运行方式
- 连接稳定 → 线路守护、探测间隔 → 嗅嗅间隔、清除缓存 → 打扫小窝
- 日志级别 → 日志话痨度、关于 → 关于小猫、配置流量统计 → 记流量
- 工具页：NAT 小侦探、主机名寻宝、主机变 IP、热点分享、主机小体检、测测有多快、出发
- 分组页：分组小窝、订阅小本本、剩 24 天啦、叼新版、本地小分组

---

## 三、产物清单

### 3.1 APK（`D:\工作目录\dist\`）

| 文件 | 大小 | 用途 |
|---|---|---|
| `MikuBox-Infinity-arm64-v8a-debug.apk` | ~48 MB | **最新调试版**（2026-12-04 构建，含 Mieru 修复），自己用 |
| `MikuBox-Infinity-arm64-v8a.apk` | ~29 MB | **分发版**（release，2026-12-09 构建，含 Mieru 修复） |
| `MikuBox-Infinity-armeabi-v7a.apk` | ~30 MB | 32 位老设备（2026-12-09 构建） |
| `MikuBox-Infinity-x86_64.apk` | ~31 MB | 模拟器（2026-12-09 构建） |

> 旧的 `1.6.2-UwU-*`、`1.6.2-Infinity-*` 为历史版本，可删。

### 3.2 Mieru 插件（`D:\toolchain\mieruplug\`）

| 文件 | 说明 |
|---|---|
| `mieru-plugin-3.40.0-arm64-v8a.apk` | **新插件（已签名，可用）**，mieru 3.40.0 内核 |
| `D:\工作目录\dist\MieruPlugin-3.40.0-arm64-v8a.zip` | **分发包**：插件 APK + 安装说明 |
| `mieru-plugin-3.40.0-arm64-v8a-unsigned.apk` | 未签名中间产物 |
| `mieru-plugin-3.40.0-arm64-v8a-aligned.apk` | zipalign 后、签名前 |
| `mieru-plugin-2.2.0-arm64-v8a.apk` | 旧插件原包（参考） |

### 3.3 文档

- `D:\工作目录\MikuBox定制维护文档.md`（本文档）
- `D:\工作目录\猫娘语言包_规范与样例.txt`

---

## 四、功能修复与优化（本轮完成）

### 4.1 连接稳定性

- 新增 `ConnectionStability.kt`：连接后每 60 秒（可设 10–3600 秒）探测一次，连续 3 次失败自动 `service.reload()`，30 秒冷却
- 设置页新增「线路守护」开关与「嗅嗅间隔」（30/60/120/300 秒）

### 4.2 测速

- 并发 `connectionTestConcurrent` 16 → 4（避免同时握手互相拖慢）
- 超时 4s → 6s
- `libcore/test_box.go` 的 `measureRTT`：同一连接请求两次取较快者，排除 QUIC/TLS 首次握手开销
- 效果：JP-ACCK Hysteria2 由 413ms → 139ms，与实际体感一致

### 4.3 流量统计

- 修复 `DataStore.speedInterval` 无默认值（=0 导致 TrafficLooper 直接 return）
- 默认 1000ms，上下行速度正常显示

### 4.4 DNS 优化（默认值）

| 项 | 原值 | 现值 |
|---|---|---|
| 远程 DNS | `https://1.1.1.1/dns-query`（DoH） | `tls://1.1.1.1`（DoT） |
| 直连 DNS | `119.29.29.29` | `223.5.5.5` |
| FakeDNS | 关 | 开 |

副作用：FakeDNS 下 `ping`/`traceroute` 显示 198.18.x.x 假 IP；少数应用兼容性差时可在设置里关掉。

### 4.5 Mieru 协议

详见第五节。

### 4.6 其他早期修复

- DNS detour：`dns-local`/`dns-direct` 去掉 `detour=TAG_DIRECT`，`dns-remote` 加 `detour=TAG_PROXY`
- 主出站 tag 反射补全（`buildChain` 里给 outbound 设 `tag`，修复 `outbound detour not found: proxy`）
- 自定义出站预校验（`SING_BOX_OUTBOUND_TYPES` 白名单），错误映射为中文提示
- libcore `v2ray stats` 惰性重试 attach（`box.go`），修复流量统计全 0
- TestBox 注册最小 platform interface（`test_platform.go`）+ direct outbound 判空，修复 `netlink socket banned` panic

---

## 五、Mieru 修复（重点）

### 5.1 问题现象

- Mieru 节点配置正确（服务器/端口/用户名/密码），测速超时（「等太久啦」），网页打不开
- 插件启动正常，本地 socks5 端口监听正常，`/proc/net/tcp` 有大量 sing-box ↔ 插件连接
- 插件 metrics：`socks5 HandshakeErrors=244`、`underlay ActiveOpens=42`、`OutBytes=89522` —— 插件在连服务器、也发出了数据，但会话全部卡死

### 5.2 根因

1. **插件版本过老**：Matsuri 的 mieru-plugin v2.2.0（2023 年，对应 mieru 2.2 内核），与新版 mieru 服务器（3.x）协议不兼容；mieru 3.40.0 更新日志明确写着「修复 UDP 代理协议下客户端打开会话可能卡住（bug #329）」
2. **本地端口映射只支持 TCP**：`ConfigBuilder` 对外部插件走 `dokanmapping`（direct inbound），Mieru 的 UDP 传输无法通过该入站
3. **`MIERU_PROTECT_PATH="protect_path"`**：该环境变量指向的路径在 MikuBox 里根本不存在

### 5.3 修复步骤

**A. 代码侧（已进最新 APK）**

1. `MieruBean.java` 增加 `canMapping()` 返回 `false` —— 插件直连服务器，不走 TCP 映射
2. `ConfigBuilder.kt` 对 `needExternal()` 的节点增加「服务器地址直连」路由规则（`ip_cidr /32、/128` 或 `domain`），防止插件流量绕回代理死循环
3. `BoxInstance.kt` 注释掉 `envMap["MIERU_PROTECT_PATH"] = "protect_path"`

**B. 插件侧（二进制替换）**

```text
1. 下载 mieru 官方 Android 二进制（ghproxy 镜像）：
   https://github.com/enfein/mieru/releases/download/v3.40.0/mieru_3.40.0_android_arm64.tar.gz
2. 解压得到 ELF64 aarch64 的 mieru 可执行文件
3. 解包旧插件 APK（mieru-plugin-2.2.0-arm64-v8a.apk）
4. 把 lib/arm64-v8a/libmieru.so 替换为新的 mieru 二进制
   （替换脚本：D:\toolchain\repack_mieru.py）
5. zipalign -p -f 4 对齐
6. apksigner 用 debug.keystore 签名（alias androiddebugkey / 密码 android）
7. adb uninstall moe.matsuri.exe.mieru
8. adb install mieru-plugin-3.40.0-arm64-v8a.apk
```

**C. 验证**

- 官方 mieru 3.40.0 Windows 客户端直连该节点：`curl --socks5-hostname 127.0.0.1:1081 https://www.google.com` → 200，1.2s
- MikuBox 连接同一节点：网页正常打开

### 5.4 注意事项

- 新插件包名不变（`moe.matsuri.exe.mieru`），但签名是 debug 证书，**与 Matsuri 原版不同**：升级/降级都需先卸载插件再安装
- Mieru 节点协议（TCP/UDP）：若订阅给的是 UDP 传输而服务器实际要求 UDP-over-TCP，客户端协议应选 **TCP**（本机实测 TCP 可用）

---

## 六、关键代码改动清单

| 文件 | 改动 |
|---|---|
| `app/src/main/java/io/nekohasekai/sagernet/fmt/mieru/MieruBean.java` | `canMapping()` 返回 false |
| `app/src/main/java/io/nekohasekai/sagernet/fmt/ConfigBuilder.kt` | 外部插件节点加服务器直连规则 |
| `app/src/main/java/io/nekohasekai/sagernet/bg/proto/BoxInstance.kt` | 注释 `MIERU_PROTECT_PATH` |
| `app/src/main/java/io/nekohasekai/sagernet/bg/proto/ConnectionStability.kt` | 新增，连接稳定探测 |
| `app/src/main/java/io/nekohasekai/sagernet/bg/proto/UrlTest.kt` | 超时 4000→6000 |
| `app/src/main/java/io/nekohasekai/sagernet/database/DataStore.kt` | speedInterval 默认 1000；测速并发 16→4；DNS 默认值（DoT/阿里/FakeDNS 开） |
| `app/src/main/java/io/nekohasekai/sagernet/SagerNet.kt` | `appVersionNameForDisplay` 固定 `Miku Infinity ∞` |
| `app/src/main/java/top/nkbe/mikubox/ui/page/settings/SettingsScreen.kt` | 语言项移到顶部；通知/设置文案 |
| `app/src/main/java/top/nkbe/mikubox/ui/page/settings/SettingsViewModel.kt` | 语言 tag 规范化映射 |
| `app/src/main/java/top/nkbe/mikubox/ui/page/about/AboutScreen.kt` | 版本显示 `Miku ∞` / `Miku Infinity ∞`；作者 Nari |
| `app/src/main/java/io/nekohasekai/sagernet/bg/ServiceNotification.kt` | 通知标题加「喵~」 |
| `app/src/main/java/io/nekohasekai/sagernet/bg/proto/ProxyInstance.kt` | 启动/停止 ConnectionStability |
| `libcore/test_box.go` | `measureRTT` 两次请求取较快者 |
| `libcore/box.go` | v2ray stats 惰性 attach |
| `libcore/test_platform.go` | 新增，TestBox platform interface |
| `libcore/test_box.go`（上下文） | `testBoxContext` 注册 platform interface |
| `app/src/main/res/values-zh-rCN/strings.xml` | 猫娘化文案（853 条） |
| 各 `values*/strings.xml` | 开屏/作者改为 Miku Infinity ∞ / Nari |
| `nb4a.properties` | VERSION_NAME=Infinity |
| `app/build.gradle.kts` | `lint { checkReleaseBuilds = false }` |
| `gradle.properties` | 保留 `android.overridePathCheck=true` |

---

## 七、构建流程

### 7.1 环境

| 组件 | 路径/版本 |
|---|---|
| JDK | `D:\toolchain\jdk21`（Temurin 21） |
| Gradle | `D:\toolchain\gradle-8.14.4\bin\gradle.bat` |
| Android SDK | `C:\Users\LENOVO\AppData\Local\Android\Sdk`（build-tools 36.1.0） |
| NDK | 25.0.8775105 |
| Go | `D:\toolchain\go`（1.24.7） |
| gomobile/gobind | sagernet fork v0.1.13 |
| 镜像初始化 | `D:\toolchain\mirrors.init.gradle`（阿里云） |

### 7.2 常规构建（Kotlin/资源改动）

```bat
robocopy "D:\工作目录\MikuBoxForAndroid\app\src\main" "D:\mikubox\app\src\main" /E

set JAVA_HOME=D:\toolchain\jdk21
set ANDROID_HOME=C:\Users\LENOVO\AppData\Local\Android\Sdk
D:\toolchain\gradle-8.14.4\bin\gradle.bat -p D:\mikubox :app:assembleMikuboxDebug ^
  --init-script D:\toolchain\mirrors.init.gradle --no-daemon
```

产物：`D:\mikubox\app\build\outputs\apk\mikubox\debug\MikuBox-Infinity-arm64-v8a-debug.apk`

### 7.3 libcore 改动（Go 侧）

```bash
# Git Bash（不是 WSL bash）
bash /d/toolchain/build-core.sh
# 生成 D:\工作目录\MikuBoxForAndroid\app\libs\libcore.aar（~80MB）
# 复制到 D:\mikubox\app\libs\libcore.aar 后重新构建 APK
```

注意：先改完 Go 代码再启动编译，禁止边改边编（GOCACHE 会读到旧源码）。

### 7.4 release 构建（分发用）

```bat
set KEYSTORE_PATH=C:\Users\LENOVO\.android\debug.keystore
set KEYSTORE_PASS=android
set ALIAS_NAME=androiddebugkey
set ALIAS_PASS=android
gradle.bat -p D:\mikubox :app:assembleMikuboxRelease --init-script D:\toolchain\mirrors.init.gradle --no-daemon
```

- 用 debug keystore 签名，可与 debug 包互相覆盖安装（数据保留）
- `lint.checkReleaseBuilds=false` 已配置，避免 lintVital 依赖下载失败

### 7.5 安装

```bat
adb install -r D:\mikubox\app\build\outputs\apk\mikubox\debug\MikuBox-Infinity-arm64-v8a-debug.apk
```

包名：`top.uwu.mikubox.debug`

---

## 八、插件重新打包流程（Mieru）

```text
下载：
  https://github.com/enfein/mieru/releases/download/v3.40.0/mieru_3.40.0_android_arm64.tar.gz
  https://github.com/MatsuriDayo/plugins/releases/download/mieru-v2.2.0/mieru-plugin-2.2.0-arm64-v8a.apk
  （国内用 ghproxy.net 前缀）

替换：
  python D:\toolchain\repack_mieru.py
  （脚本内路径按需修改；替换 lib/arm64-v8a/libmieru.so，去掉旧 META-INF 签名）

对齐 + 签名：
  zipalign -p -f 4 unsigned.apk aligned.apk
  apksigner sign --ks C:\Users\LENOVO\.android\debug.keystore ^
    --ks-pass pass:android --key-pass pass:android ^
    --ks-key-alias androiddebugkey --out signed.apk aligned.apk

安装：
  adb uninstall moe.matsuri.exe.mieru
  adb install signed.apk
```

MikuBox 端无需改动（插件发现机制通过 ContentProvider/meta-data 自动识别）。

---

## 九、已知问题与注意事项

1. **插件签名**：新版插件是 debug 证书，与 Matsuri 原版不同；升级/降级都需卸载重装
2. **FakeDNS**：默认开启；ping 显示 198.18.x.x 为正常现象；兼容性异常时关掉即可
3. **MiMAX/MIUI 安装确认**：adb install 可能被系统弹窗拦截（`INSTALL_FAILED_ABORTED: User rejected permissions`），需在手机上点允许，或先关闭拦截弹窗
4. **构建缓存**：清理 `D:\mikubox\app\build` 与 Gradle/Go 缓存后，首次构建会变慢（依赖需重新下载）
5. **路径**：源码路径含中文，必须用 ASCII 路径的构建副本（`D:\mikubox`）编译
6. **release 包与 debug 包**：功能一致，release 体积小（strip 符号）；签名相同可互相覆盖
7. **Mieru UDP 协议**：若节点是 UDP 传输且服务器要求 UDP-over-TCP，客户端协议选 TCP（本机实测可用）

---

## 十、快速排查命令

```bat
:: 查看连接状态
adb shell "cat /proc/net/tcp /proc/net/tcp6 | grep LISTEN"

:: 查看 MikuBox 日志（内核 GoLog）
adb logcat -d | findstr "GoLog"

:: 查看插件日志
adb logcat -d | findstr "libmieru"

:: 查看 Mieru 插件配置（cacheDir 下 mieru_*.json）
adb shell run-as top.uwu.mikubox.debug ls cache/

:: 测速（shell 内 curl 走 VPN 无效，需用应用内测试）
```

---

## 十一、目录速查

```text
D:\工作目录\MikuBoxForAndroid      源码（含 sing-box 子模块、libcore）
D:\mikubox                          构建副本（ASCII 路径，改完源码要同步）
D:\工作目录\dist                    分发包（APK）
D:\toolchain\mieruplug              Mieru 插件包与中间产物
D:\toolchain\build-core.sh          libcore aar 构建脚本
D:\toolchain\mirrors.init.gradle    Gradle 镜像初始化脚本
D:\toolchain\repack_mieru.py        插件二进制替换脚本
```
