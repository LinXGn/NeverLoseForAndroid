![Never Lose for Android · VPN / DNS / Routing](docs/network-banner.svg)

<div align="center">

[![Android CI](https://github.com/LinXGn/NeverLoseForAndroid/actions/workflows/android-ci.yml/badge.svg?branch=master)](https://github.com/LinXGn/NeverLoseForAndroid/actions/workflows/android-ci.yml)
[![Release](https://img.shields.io/github/v/release/LinXGn/NeverLoseForAndroid?style=flat-square&color=397bff&label=RELEASE)](https://github.com/LinXGn/NeverLoseForAndroid/releases/latest)
![Android 7.0+](https://img.shields.io/badge/ANDROID-7.0%2B-12a48b?style=flat-square)
![Core](https://img.shields.io/badge/CORE-sing--box-4459ba?style=flat-square)
[![License](https://img.shields.io/badge/LICENSE-GPL--3.0%2B-41536a?style=flat-square)](LICENSE)

</div>

# Never Lose for Android

用 Android VPN 接管应用流量，在手机上管理订阅、比较线路、配置 DNS 和分流规则。网络内核采用 [sing-box](https://github.com/SagerNet/sing-box)，常规 VPN 模式无需 Root 或 Shizuku。连接前请准备自己的节点或订阅。

**[下载 v2.6.0 ARM64 ↗](https://github.com/LinXGn/NeverLoseForAndroid/releases/download/v2.6.0/NeverLose-2.6.0-arm64-v8a.apk)**　·　[其他架构与升级](#安装与升级)　·　[发布记录](https://github.com/LinXGn/NeverLoseForAndroid/releases/latest)

[快速连接](#快速连接)　/　[流量路径](#流量路径)　/　[智能选线](#智能选线)　/　[国旗识别](#线路识别)　/　[测速读数](#测速读数)　/　[隐私边界](#隐私边界)　/　[排查故障](#排查故障)　/　[开发与验证](#开发与验证)

> [!TIP]
> **v2.6.0**　双内核正式上线，新增 VLESS + XHTTP 和独立 REALITY 配置入口。[查看完整变更](https://github.com/LinXGn/NeverLoseForAndroid/releases/tag/v2.6.0)

**sing-box × Xray-core**　VLESS + XHTTP 自动交给 Xray-core，sing-box 保留 VPN、DNS 和分流。旧版若未保留 XHTTP 参数，请从原始链接重新导入。[参数说明与运行路径](docs/dual-core.md)

## 快速连接

1. **导入配置**　打开「节点」右上角的添加入口。二维码选扫码，已有分享链接选剪贴板，本地配置选文件。手动填写时，先选择服务端使用的协议。
2. **选择节点**　确认分组里已经出现可用节点，点选其中一个。若要比较多条线路，先对当前分组测速，再使用[智能选线](#智能选线)。
3. **建立连接**　返回首页，确认当前节点名称，点击连接。首次使用 VPN 模式时，确认 Android 的 VPN 授权。
4. **验证路径**　用需要代理的应用访问目标站点，同时观察首页流量。若已连接但目标站点无法访问，先检查应用是否被排除，再检查目标域名匹配的规则。

<details>
<summary>手动配置支持哪些协议？展开查看 19 个入口</summary>

| 类型 | 面板选项 |
| --- | --- |
| 常用代理 | VLESS、VMess、Shadowsocks、Trojan、Trojan Go、Snell |
| 其他传输与代理 | Hysteria、TUIC、AnyTLS、ShadowTLS、Naïve、Mieru、Juicity |
| 隧道与通用协议 | WireGuard、SOCKS、HTTP、SSH |
| 自定义 | 自定义配置 |

入口仅用于创建配置。请按服务端提供的参数核对地址、端口、认证方式和 TLS 设置。若应用提示需要插件，请先确认插件来源和设备架构。

</details>

| 底栏 | 常用操作 | 适合解决的问题 |
| --- | --- | --- |
| 首页 | 连接、断开、查看实时流量 | 当前使用哪条线路？ |
| 节点 | 导入订阅、编辑分组、复测候选线路 | 哪个节点更稳定？ |
| 工具 | 网速测试、备份、恢复 | 瓶颈在延迟还是吞吐量？ |
| 扩展 | 隐私配置、透明代理、系统断线保护 | 哪些流量会被接管？ |
| 设置 | 网络、DNS、规则、外观、软件更新 | 如何调整分流和检查版本？ |

## 安装与升级

支持 Android 7.0（API 24）及以上。**v2.6.0** 版本码为 **75**。在 Release 的 Assets 中下载对应架构的 APK。

| 设备 | v2.6.0 直接下载 |
| --- | --- |
| 大多数近年的 Android 手机、平板 | [`arm64-v8a.apk`](https://github.com/LinXGn/NeverLoseForAndroid/releases/download/v2.6.0/NeverLose-2.6.0-arm64-v8a.apk) |
| 仅支持 32 位 ARM 的旧设备 | [`armeabi-v7a.apk`](https://github.com/LinXGn/NeverLoseForAndroid/releases/download/v2.6.0/NeverLose-2.6.0-armeabi-v7a.apk) |
| x86_64 模拟器或 Intel 设备 | [`x86_64.apk`](https://github.com/LinXGn/NeverLoseForAndroid/releases/download/v2.6.0/NeverLose-2.6.0-x86_64.apk) |

不确定时，可用 `adb shell getprop ro.product.cpu.abilist` 查看设备支持的架构，优先选列表中靠前的匹配项。下载后按 Android 提示确认安装。部分设备需要临时允许浏览器安装应用。

> [!IMPORTANT]
> **v2.3.1 起更换了正式签名密钥。** 已安装 v2.3.1 或更新正式版的用户可以直接覆盖升级。使用 v2.3.0 或更早版本时，请先在「工具 → 备份」导出配置，保存在应用目录之外并确认文件可用，再卸载旧版、安装新版，最后在「工具 → 恢复」导入。卸载会清除本地数据。备份可能包含订阅和节点凭据，请勿公开分享。

正式版包名为 `com.neverlose.android`。体验包使用 `com.neverlose.android.debug`，可以并存，两者的数据相互独立。

### 核验安装包

从同一 Release 下载 [`SHA256SUMS.txt`](https://github.com/LinXGn/NeverLoseForAndroid/releases/download/v2.6.0/SHA256SUMS.txt)，核对对应文件的 SHA-256。也可以用 Android SDK 的 `apksigner verify --print-certs 文件名.apk` 验证签名。自 v2.3.1 起使用的正式签名证书 SHA-256 为

```text
74ea1e2a01f1d4211e47ecc7e0c34d465386169f9800e0f20702122daba4e5b8
```

<details>
<summary>校验示例 · 文件完整性与签名身份</summary>

以 ARM64 为例，在下载目录运行以下命令。第一步将输出与校验清单中同名文件的摘要逐字符比较，第二步检查签名验证是否通过，并核对上方证书指纹。两种摘要对应不同对象。

```bash
# Linux
sha256sum NeverLose-2.6.0-arm64-v8a.apk
# Android SDK Build Tools
apksigner verify --print-certs NeverLose-2.6.0-arm64-v8a.apk
```

Windows PowerShell 可用 `Get-FileHash .\NeverLose-2.6.0-arm64-v8a.apk -Algorithm SHA256`，macOS 可用 `shasum -a 256 NeverLose-2.6.0-arm64-v8a.apk`。任一校验不符请停止安装，重新从正式发布页下载。

</details>

## 流量路径

下面展示默认配置下的主要决策点。自定义配置、应用排除列表和局域网绕过都会改变实际路径。

```mermaid
flowchart TD
    A[应用流量] --> B{接入方式}
    B -->|VPN 范围内| C[Android TUN]
    B -->|手动设置代理| D[本地代理端口]
    C --> E[sing-box]
    D --> E
    E -->|普通 DNS 查询| F[DNS 规则与解析器]
    E -->|业务流量| G{路由规则}
    G --> H[直连]
    G --> I[代理节点]
    G --> J[拦截]
    classDef core fill:#10294a,color:#a4fff1,stroke:#3acdbb
    class C,D,E,F core
```

**选择接入模式**　希望多个应用共享路由规则时，在「扩展」打开透明代理，重新连接并授予系统权限。只想让支持手动代理的应用接入时，切到本地代理，并在目标应用配置代理地址和端口。

**检查分流顺序**　更具体的匹配条件通常应放在宽泛规则前。遇到目标域名走错线路时，先检查分组和启用状态，再看前面是否已有规则命中。应用自带的加密 DNS 可能绕过普通 DNS 查询处理。

### 分组与线路

- **快速切换线路** 适合手动选择节点，切换时无需重载整个服务。
- **负载均衡** 与快速切换互斥。开启后可设置策略、健康检查地址和间隔。检查地址应能从候选线路稳定访问，否则容易把目标服务故障误判为线路故障。
- **代理链** 可配置前置与落地代理。排查延迟时先用单个节点建立基准，再逐段加入代理，比较相同目标的响应。
- **订阅更新** 只在订阅分组显示。开启自动更新后可调整间隔，更新前建议备份重要配置。

### 智能选线

打开「节点 → 低延迟优先 → 智能选线」。没有有效延迟记录时，先按提示对分组测速，完成后再次点击智能选线。

- 从当前筛选结果中取延迟最低的三个节点。当前节点若在列表中，也会参加复测。
- 每条线路测三轮，全部成功才参与评分。比较时同时考虑延迟中位数和波动。当前线路可用时，候选评分需改善至少 15 毫秒且达到 10% 才会建议切换。
- **确认后才切换**。测速反映访问测试地址的表现，无法代表所有网站的下载速度。切换 Wi-Fi 或移动网络后，建议先重新测速。

「设置 → 通用 → 连接稳定性检测」可单独开关。连接曾经正常时，首次失败后会加快复查。同一网络、节点和测试地址连续失败三次后重建隧道，已有连接可能中断。此操作不会自动换节点。

#### 为什么最快的一次没有胜出？

下面用三组示例说明[评分逻辑](app/src/main/java/com/neverlose/android/ui/RouteQuality.kt)。每行是同一节点的三轮 URL 测试，单位为毫秒。任一轮失败，该节点退出本次比较。

**评分 = 中位数 + ⌊(最大值 − 最小值) ÷ 2⌋**，分数越低越好。

| 线路 | 三轮样本（ms） | 中位数 | 极差 | 评分 |
| --- | --- | ---: | ---: | ---: |
| 当前线路 | 68 · 72 · 84 | 72 | 16 | 80 |
| A · 单次最快 | 24 · 52 · 110 | 52 | 86 | 95 |
| B · 波动较小 | 52 · 55 · 58 | 55 | 6 | **58** |

A 最快的一轮只有 24 ms，但三轮相差 86 ms。B 相比当前线路改善 **22 ms（27.5%）**，同时达到两个门槛，因此会推荐 B。若候选只从 80 降到 69，改善比例虽超过 10%，但只快了 11 ms，仍保留当前线路。

## 线路识别

**节点没有国旗？** 如果地址是域名，先执行一次 TCP 测试，再返回列表。应用复用测试中解析到的首个 IP，不会为填充国旗批量查询域名。匹配成功只改变显示，订阅刷新时无需手动给节点改名。

```mermaid
flowchart TD
    A[节点地址] --> B{IP 或域名}
    B -->|IPv4 / IPv6| C[本地 GeoIP]
    B -->|域名| D[复用 TCP 测试结果]
    D -->|已有 IP| C
    D -->|尚未解析| E[保留原名]
    C -->|命中| F[首页 · 节点 · 地区筛选]
    C -->|未知| E
    style C fill:#0b2c43,color:#73ffe1,stroke:#36d8c3
    style F fill:#11264e,color:#c6deff,stroke:#609eff
```

**国旗代表服务器 IP 的归属记录。** 例如，配置地址指向香港中转、最终由日本出口转发时，列表可能显示 🇭🇰。请通过目标站点查看出口地址。

| 场景 | 客户端行为 |
| --- | --- |
| 首次打开列表 | 先显示原名，等待 500 ms 后在后台按需加载数据库 |
| 多个节点共用同一 IP | 在进程内复用查询结果，最多缓存 4096 个结果 |
| 节点填的是域名 | 执行 TCP 测试后复用首个解析地址，最多缓存 2048 个域名，重启应用后清空 |
| 网络切换或 CDN 调度 | 重新进行 TCP 测试以刷新记录，查询国旗本身不发起 DNS 请求 |
| 内网 IP 或无匹配 | 保留原名及已有旗帜，不按名称猜测 |

[界面缓存](app/src/main/java/com/neverlose/android/ui/NodeRegion.kt) → [原生查询](libcore/geoip.go) → [数据库来源与许可](NOTICE.md)。优先使用规则资源中的 `geoip.db`，文件不存在时使用随包提供的 DB-IP Country Lite。自定义数据库存在但记录不匹配时，请先检查规则资源。

## 测速读数

在「工具 → 网速测试」点击开始，依次采集延迟、下载和上传数据。抖动复用延迟样本。测试期间可以停止，也能在空闲时轻点一行单测。

| 指标 | 单位 | 计算方式与读法 |
| --- | --- | --- |
| 下载 | Mbps | 收到的字节数 × 8 ÷ 实际秒数 ÷ 1,000,000。大文件和视频更依赖此项 |
| 上传 | Mbps | 成功提交的字节数按相同方式换算。受测试服务接收能力影响 |
| 延迟 | ms | 对测试地址发送 HTTP 请求，统计成功样本的平均响应时间，包含连接和服务端开销 |
| 抖动 | ms | 按采样顺序取相邻延迟差的绝对值并求平均，至少需要两个有效样本 |

例如三次延迟为 `30 → 70 → 40 ms`，相邻差值为 40 和 30，平均抖动为 **35 ms**。即使平均延迟相近，抖动较高的线路也更容易出现间歇卡顿。

延迟阶段的时间预算为 6 秒，上传、下载各以约 15 秒为目标。请求超时可能延长实际耗时。测试会访问外部服务，延迟探测使用 Google 的 204 地址，上传使用生成的测试数据。具体目标见 [测速实现](app/src/main/java/com/neverlose/android/components/speedtest/SpeedTestActivity.kt)。

### 如何比较两条线路

固定设备、网络、测试目标和规则，暂停后台大流量任务。每条线路分别测三轮，记录首次打开目标页面的时间、延迟、抖动和吞吐量。切换 Wi-Fi 与移动网络后重新测量。更多方法见 [线路评分与实机测试](docs/route-quality.md)。

## 隐私边界

### 从底栏进入「扩展」

底栏现在按「首页、节点、工具、扩展、设置」排列。两个开关可以独立使用。只想减少日志和局域网暴露时，开启「隐私配置」即可，无需切换代理模式。

| 功能 | 开启后的变化 | 操作提示 |
| --- | --- | --- |
| 隐私配置 | 关闭运行日志、局域网代理共享、Clash API 和全局跳过证书验证 | 确认后重启应用并重新连接。依赖共享、API 或不受信任证书的连接可能失效 |
| 透明代理（VPN） | 通过 Android VPN 接管符合当前规则的应用流量，无需 Root 或 Shizuku | 切换模式会停止当前服务。回到首页重新连接，首次连接需要系统授权 |
| 系统断线保护 | 查看系统状态并跳转到 Android VPN 设置 | 首次连接后选择本应用，按需开启「始终开启 VPN」和「阻止未使用 VPN 的连接」 |

关闭隐私配置时会提示恢复开启前的四项设置。这会覆盖期间对这四项的手动修改，也可能重新启用日志、共享或跳过证书验证。已有日志不会自动清除。订阅地址默认遮盖，编辑时可点眼睛查看。应用不再将完整代理配置、插件内容、解析中的节点链接或 VPN 应用名单写入相应调试日志。

### 接管范围与断线行为

- 保留原有节点、DNS、分应用设置、局域网绕过及分流规则。需要扩大范围时，在「设置 → 网络」核对分应用代理和局域网绕过。扩大范围可能增加隧道负载。
- 关闭透明代理会切回本地代理模式。未单独配置代理的应用可能直接联网。系统断线保护开启时，这些应用和局域网访问可能受阻。
- Android 10 及以上在可读取 VPN 服务状态时显示保护状态。无法读取时请在系统设置确认。断线保护不会改写隧道内的直连规则，也无法保证匿名或消除所有 DNS 泄漏。

> [!WARNING]
> 分享问题截图前请遮盖订阅 URL、节点凭据和个人信息。界面上的掩码只改变显示方式。导出的配置和备份仍可能包含敏感信息。

## 排查故障

**VLESS + REALITY 连接失败？** 参阅 [REALITY 参数对照与握手排查](docs/reality.md)。文档区分 v2.5.4 和 v2.6.0 的入口，包含 Vision、gRPC、Short ID 与不支持的传输方式。

| 症状 | 建议检查顺序 |
| --- | --- |
| 已连接但首个页面打开慢 | 固定同一个域名，比较首次与再次打开时间，再检查 DNS、节点握手和分流规则 |
| 测速出现「暂无数据」 | 先确认基础网络可用，再换线路复测。单个探测目标不可达不代表所有网站不可用 |
| 开启断线保护后某应用无法联网 | 检查 VPN 是否已启动、应用是否被排除，以及系统是否阻止未通过 VPN 的连接 |
| 隐私配置开启后局域网设备无法使用代理 | 检查局域网共享开关。确需共享时先确认网络可信，再按需调整 |
| 更新后没有看到旧配置 | 确认打开的是正式版还是调试版，两者使用独立数据目录 |

**连通性测试普遍失败怎么办？** 先确认网络与测试地址可用，再检查节点配置。大分组测速卡顿时，尝试调低「设置 → 网络 → 连通性测试并发数」，支持 1–16，默认 4。

**安装时提示 16 KB 兼容性怎么办？** 请核对安装包版本与签名。v2.5.4 起，标准构建对原生库同时检查 ELF 加载段和 APK 内的存储偏移。手机连接 ADB 后可用 `adb shell getconf PAGE_SIZE` 查看实际页大小。若返回 16384 且仍有警告，请附系统版本、架构和提示中的库名。单独安装的插件需要由其发布者提供兼容构建。

**升级后桌面快捷方式或快捷设置磁贴失效怎么办？** Android 可能保留指向旧类名的组件记录。先从应用列表启动一次，再移除失效的旧入口并重新添加，无需卸载应用。

### 软件更新

打开「设置 → 软件更新」查看当前版本、GitHub 最新正式版、发布日期、更新内容和上次成功检查时间。点击「下载安装包」会打开匹配设备架构的 GitHub 下载链接，安装仍需本人确认。

- 默认开启自动检查。应用在前台时约每 6 小时检查一次，打开更新页时刷新，停留期间每 2 分钟刷新。短时间内的重复请求会合并或跳过。
- 可以关闭自动检查，随时点击「检查更新」。应用关闭时没有后台推送。
- 数据来自本仓库的 [GitHub Releases API](https://api.github.com/repos/LinXGn/NeverLoseForAndroid/releases/latest)，只读取最新公开正式版。无需自建服务，也无需 GitHub 登录。检查请求不附带订阅或节点配置。
- 网络失败时页面会标明缓存可能过期。遇到 GitHub 限流请稍后重试。若没有匹配的安装包，可通过页面中的 GitHub Releases 查看附件。

## 开发与验证

[Android CI](.github/workflows/android-ci.yml) 在推送到 master、拉取请求或手动触发时执行。原生库构建一次，按下表复用。每个组合运行单元测试，检查三种 ABI 的 ELF 加载段、APK 对齐与随包许可文件。普通 CI 不使用发布密钥。

| 变体 | Debug | Release |
| --- | --- | --- |
| Standard | ARM64 · ARMv7 · x86_64 | ARM64 · ARMv7 · x86_64 |
| Preview | ARM64 · ARMv7 · x86_64 | ARM64 · ARMv7 · x86_64 |


| 目录 | 主要职责 |
| --- | --- |
| [Android 应用](app/src/main/java/com/neverlose/android/) | 页面、分组管理、配置生成和 VPN 生命周期 |
| [原生桥接](libcore/) | 连接 Android 与 Go 网络内核 |
| [单元测试](app/src/test/) | 规则转换、线路评分、测速计算等回归检查 |

使用 JDK 21、Android SDK 36 和仓库内的 Gradle Wrapper。首次构建请先按 [构建指南](docs/build.md) 准备原生库，再从项目根目录运行：

```bash
bash gradlew :app:testStandardDebugUnitTest
bash gradlew :app:assembleStandardDebug
```

## 版本记录

<details>
<summary>展开 v2.5.0 至 v2.6.0 的变化</summary>

### v2.6.0 双内核与 REALITY

- VLESS 节点选择 `xhttp` 后自动使用 Xray-core，支持明文、TLS 和 REALITY。普通单节点配置继续使用 sing-box。
- 增加 REALITY 公钥、Short ID、SNI、指纹检查和握手错误提示。修复 Clash YAML 中前导零丢失和配置顺序问题。
- 双内核增大了安装包体积。选择器包含多个 XHTTP 节点时可能同时启动多个实例。支持范围及限制见[双内核使用说明](docs/dual-core.md)。

### v2.5.4 原生库与升级兼容

添加服务器时可选择扫码、剪贴板、文件或手动填写。窄屏和大字体下协议列表自动切换为单列。

**节点国旗如何判断？** 首页和节点列表用服务器 IP 查询本地 GeoIP 数据库。域名节点复用 TCP 测试得到的首个地址，结果仅缓存在当前进程中。打开列表不会额外解析域名，也不会把地址发给定位服务。未命中时保留原名，匹配成功仅改变显示。中转、CDN 和多出口线路的旗帜可能与实际出口不同。

优先使用本机规则资源中的 `geoip.db`，缺省使用 [IP Geolocation by DB-IP](https://db-ip.com) 的 [Country Lite](https://db-ip.com/db/download/ip-to-country-lite)（2026-12，[CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)）。

统一命名空间，保留原数据库和订阅任务兼容。重新链接 Go 内核，修正 16 KB 对齐。因标准安装包不再压缩原生库，下载体积有所增加。新增四组构建任务和安装包许可检查。

### v2.5.3 分组设置与网速测试

#### 分组设置

- 使用与主设置页一致的圆角分组、细分隔线和开关，去掉嵌套灰底和重复图标。新建分组时隐藏删除按钮。
- 按「通用」「线路切换」「代理链」组织选项。快速切换线路和负载均衡互斥，开启负载均衡后才显示策略与健康检查参数。
- 订阅分组开启自动更新后才显示更新间隔。等分组数据加载完成再显示表单，减少误显示上次编辑内容的情况。

#### 网速测试

- 点击「开始测速」执行完整测试，也可以轻点下载、上传、延迟或抖动任意一行进行单项测试。结果以 Mbps 或 ms 显示。测速会消耗流量。
- 修复 Android 尚未将网络标记为已验证时，点击测速直接退出的问题。有活动网络就尝试连接，断网或未获得有效数据时显示提示。
- 测速期间显示进度条，可随时点击「停止测试」取消请求。延迟探测阶段设置 6 秒时间预算，减少目标不可达时的等待。
- 按采样顺序计算相邻延迟差，修正先排序导致抖动偏小的问题。上传和下载按实际传输字节和耗时计算平均速率。

### v2.5.2 隐私开关与分组同步

新增「扩展」入口、隐私配置、透明代理模式切换与系统断线保护入口。

#### 分组页面

- 订阅更新期间合并连续刷新请求，按顺序读取最新数据，避免较早的查询覆盖新结果。
- 页面可见时监听分组顺序和节点数量变化，清空节点、切换页面后重新同步。
- 移动分组时在同一事务内交换顺序，只修改排序字段，避免把旧订阅信息写回数据库。

#### 启动与 DNS

- 将旧进程清理移出主线程。运行时合并相邻、仅匹配精确域名且动作相同的拦截规则，不修改数据库和导出规则，也不跨越其他规则调整顺序。
- 调试日志可查看 VPN 准备、配置初始化、内核启动和 Android 系统 DNS 耗时。系统 DNS 计时不涵盖内核自行发出的 DoH、DoT 请求。显示已连接和网页首次可用是两个不同时间点。
- 已用 2000 条模拟规则检查路由和 DNS 域名列表。尚未进行真机延迟、吞吐量和断网恢复对比测试，实际表现取决于设备、网络和节点。

### v2.5.1 分流规则显示优化

规则卡片第一行显示名称或域名，第二行显示分流动作和匹配条件。长标题会自动省略，不再挤压开关。点击卡片查看完整规则。

### v2.5.0 智能选线与更新

新增多轮线路复测与 GitHub Releases 检查。[全部版本](https://github.com/LinXGn/NeverLoseForAndroid/releases)

</details>

## 来源与许可

> [!IMPORTANT]
> **禁止 Claude 自动读取与训练** · 维护者禁止在其管理的工作区使用 Claude 或 Claude Code 读取、索引、上传项目内容或用于训练，并明确拒绝 Anthropic 爬虫采集。此声明不改变 GPL 或其他上游许可已授予的权利。[完整政策与适用范围](CLAUDE.md)

Never Lose 是独立维护的衍生项目，与上游项目没有官方隶属关系。上游名称用于注明来源和兼容接口。参见 [GPL 正文](COPYING)、[第三方署名与改动记录](NOTICE.md) 和 [网络内核许可](sing-box/LICENSE)。正式 APK 的对应源码和构建脚本可通过 [版本标签](https://github.com/LinXGn/NeverLoseForAndroid/tags) 获取。分发修改版时请保留相关版权与许可声明、标注改动与日期，并向接收者提供对应源码。

项目按 [GNU GPL v3 或更高版本](LICENSE) 分发，参见 [作者列表](AUTHORS)。界面布局为独立实现，不包含 Quantumult X 的代码、图标或素材。开屏图标 `neverlose_logo.jpg` 为项目自定义素材。
