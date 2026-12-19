# MikuBox Infinity（MikuBox 定制版）

基于 [NekoBox for Android](https://github.com/MatsuriDayo/NekoBoxForAndroid) 与 [sing-box](https://github.com/SagerNet/sing-box) 的个人定制版 Android 代理客户端。

- 显示版本：**Miku Infinity ∞**（`VERSION_NAME=Infinity`）
- 作者署名：**Nari**
- 包名：`top.uwu.mikubox`（debug 版为 `top.uwu.mikubox.debug`）

> 本项目为个人维护的定制分支，非官方发行版。所有上游代码与协议遵循其原始开源许可。

---

## 功能与定制

### 界面

- 全量中文猫娘化文案（设置页、主界面、关于页、工具页、路由页、日志页、分组页、通知栏、对话框）
- 开屏：`Miku Infinity ∞` / `Made by Nari`
- 语言选项移至设置页顶部
- 通知栏：`[组名] 节点喵~`，速度行 `小猫 / 直连`，按钮 `收爪 / 换线路 / 重新连`

### 稳定性与性能

- 连接稳定模块：每 60 秒探测一次，连续 3 次失败自动重连（间隔可调）
- 测速优化：并发 16→4，超时 6 秒，libcore 侧两次请求取较快者（排除握手开销）
- 流量统计修复：`speedInterval` 默认 1000ms
- DNS 优化：远程 DoT `tls://1.1.1.1`、直连 `223.5.5.5`、FakeDNS 默认开启
- 修复 DNS detour、outbound tag 缺失、自定义出站类型校验、TestBox netlink panic、v2ray stats attach 等问题

### Mieru 协议

- 修复旧版 mieru 插件（v2.2.0）与新服务器不兼容导致的连接卡死：
  - 插件壳升级为 mieru 官方 3.40.0 Android 二进制
  - Mieru 节点禁用本地 TCP 端口映射（`canMapping=false`）
  - 外部插件流量增加「服务器直连」路由规则，避免回环
- 插件分发包见 `docs/` 或发行版资产（仅 arm64-v8a）

---

## 构建

### 环境

| 组件 | 版本/路径 |
|---|---|
| JDK | 21（Temurin） |
| Gradle | 8.14.4 |
| Android SDK | compileSdk 36，build-tools 36.1.0 |
| NDK | 25.0.8775105 |
| Go | 1.24.7 |
| gomobile | sagernet fork v0.1.13 |

> 源码路径含中文时 AGP 会报非 ASCII 路径错误，请在纯 ASCII 路径下构建。

### 构建 libcore（Go 内核）

```bash
# app/libs/libcore.aar 为构建产物，不纳入版本管理
bash buildScript/lib/core/build.sh
```

### 构建 APK

```bash
# debug
./gradlew :app:assembleMikuboxDebug

# release（需在环境变量或 local.properties 中提供 KEYSTORE_PATH / KEYSTORE_PASS / ALIAS_NAME / ALIAS_PASS）
./gradlew :app:assembleMikuboxRelease
```

产物：`app/build/outputs/apk/mikubox/{debug,release}/MikuBox-Infinity-<abi>.apk`

### 子模块

```bash
git submodule update --init --recursive
```

`sing-box` 为子模块（分支 `mikubox-main`）。

---

## 目录

```
app/            Android 客户端（Kotlin/Compose/Java）
libcore/        本地 Go 封装（gomobile）
sing-box/       sing-box 子模块
buildScript/    构建脚本
docs/           维护文档与插件分发包说明
```

---

## 文档

- [`docs/MikuBox定制维护文档.md`](docs/MikuBox定制维护文档.md)：定制内容、修复记录、构建/打包流程、排查命令
- [`docs/猫娘语言包_规范与样例.md`](docs/猫娘语言包_规范与样例.md)：文案规范与样例

---

## 致谢与许可

- 上游：[NekoBoxForAndroid](https://github.com/MatsuriDayo/NekoBoxForAndroid)（GPL-3.0）、[sing-box](https://github.com/SagerNet/sing-box)（GPL-3.0）、[Matsuri plugins](https://github.com/MatsuriDayo/plugins)、[mieru](https://github.com/enfein/mieru)
- 本项目遵循 GPL-3.0，所有修改代码同样以 GPL-3.0 发布
- 个人定制版本，仅供学习与技术研究使用
