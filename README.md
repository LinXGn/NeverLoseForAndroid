# Never Lose For Android

基于 [sing-box](https://github.com/SagerNet/sing-box) 的 Android 网络客户端，支持节点与订阅管理、分流规则、线路复测和配置备份。应用内简称 **Never Lose**。普通 VPN 模式无需 Root 或 Shizuku。

[下载最新正式版](https://github.com/LinXGn/NeverLoseForAndroid/releases/latest) · [版本记录](https://github.com/LinXGn/NeverLoseForAndroid/releases) · [线路评分与实机测试](docs/route-quality.md) · [构建指南](docs/build.md)

## 安装与升级

支持 Android 7.0（API 24）及以上。当前版本 **v2.5.0**，版本码 **50**。在 Release 的 Assets 中下载对应架构的 APK。

| 设备 | 安装包文件名后缀 |
| --- | --- |
| 大多数近年的 Android 手机、平板 | `arm64-v8a.apk` |
| 仅支持 32 位 ARM 的旧设备 | `armeabi-v7a.apk` |
| x86_64 模拟器或 Intel 设备 | `x86_64.apk` |

不确定时，可用 `adb shell getprop ro.product.cpu.abilist` 查看设备支持的架构，优先选列表中靠前的匹配项。下载后按 Android 提示确认安装。部分设备需要临时允许浏览器安装应用。

> [!IMPORTANT]
> **v2.3.1 起更换了正式签名密钥。** 已安装 v2.3.1 或更新正式版的用户可以直接覆盖升级。使用 v2.3.0 或更早版本时，请先在「工具 → 备份」导出配置，保存在应用目录之外并确认文件可用，再卸载旧版、安装新版，最后在「工具 → 恢复」导入。卸载会清除本地数据。备份可能包含订阅和节点凭据，请勿公开分享。

正式版包名为 `com.neverlose.android`。体验包使用 `com.neverlose.android.debug`，可以并存，两者的数据相互独立。

### 核验安装包

从同一 Release 下载 `SHA256SUMS.txt`，核对对应文件的 SHA-256。也可以用 Android SDK 的 `apksigner verify --print-certs 文件名.apk` 验证签名。自 v2.3.1 起使用的正式签名证书 SHA-256 为

```text
74ea1e2a01f1d4211e47ecc7e0c34d465386169f9800e0f20702122daba4e5b8
```

## 首次使用

1. 打开「节点」，通过右上角的添加入口导入自己的节点或订阅，选择要使用的节点。
2. 返回首页，点击连接。在 VPN 模式下，首次连接需要确认 Android 的 VPN 授权。
3. 在首页查看连接状态、当前节点和实时流量。可在「设置」中调整网络、DNS、规则及外观。

## v2.5.0 新功能

### 智能选线

打开「节点 → 低延迟优先 → 智能选线」。没有有效延迟记录时，先按提示对分组测速，完成后再次点击智能选线。

- 从当前筛选结果中取延迟最低的三个节点。当前节点若在列表中，也会参加复测。
- 每条线路测三轮，全部成功才参与评分。比较时同时考虑延迟中位数和波动。当前线路可用时，候选评分需改善至少 15 毫秒且达到 10% 才会建议切换。
- **确认后才切换**。测速反映访问测试地址的表现，无法代表所有网站的下载速度。切换 Wi-Fi 或移动网络后，建议先重新测速。

「设置 → 通用 → 连接稳定性检测」可单独开关。连接曾经正常时，首次失败后会加快复查。同一网络、节点和测试地址连续失败三次后重建隧道，已有连接可能中断。此操作不会自动换节点。

### 软件更新

打开「设置 → 软件更新」查看当前版本、GitHub 最新正式版、发布日期、更新内容和上次成功检查时间。点击「下载安装包」会打开匹配设备架构的 GitHub 下载链接，安装仍需本人确认。

- 默认开启自动检查。应用在前台时约每 6 小时检查一次，打开更新页时刷新，停留期间每 2 分钟刷新。短时间内的重复请求会合并或跳过。
- 可以关闭自动检查，随时点击「检查更新」。应用关闭时没有后台推送。
- 数据来自本仓库的 [GitHub Releases API](https://api.github.com/repos/LinXGn/NeverLoseForAndroid/releases/latest)，只读取最新公开正式版。无需自建服务，也无需 GitHub 登录。检查请求不附带订阅或节点配置。
- 网络失败时页面会标明缓存可能过期。遇到 GitHub 限流请稍后重试。若没有匹配的安装包，可通过页面中的 GitHub Releases 查看附件。

## 常见问题

**连通性测试普遍失败怎么办？** 先确认网络与测试地址可用，再检查节点配置。大分组测速卡顿时，尝试调低「设置 → 网络 → 连通性测试并发数」，支持 1–16，默认 4。

**安装时提示 16 KB 兼容性怎么办？** 部分采用 16 KB 内存页的设备（如 vivo Android 17）在首次安装调试包时可能提示原生库对齐问题，涉及 `libgojni.so` 和 `libandroidx.graphics.path.so`。如无法启动，请反馈设备型号、系统版本与安装包架构，避免附带私有链接或未经脱敏的日志。

## 来源与许可

项目按 [GNU GPL v3 或更高版本](LICENSE) 分发，参见 [作者列表](AUTHORS)。界面布局为独立实现，不包含 Quantumult X 的代码、图标或素材。开屏图标 `neverlose_logo.jpg` 为项目自定义素材。
