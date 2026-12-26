# 双内核使用指南 · v2.6.0

从 v2.6.0 正式版起内置 Xray。体验版使用独立的 Debug 包名，数据与正式版隔离。请从原始链接重新导入 XHTTP，旧版可能没有保存完整传输参数。

## 节点选择

| 节点 | 应用使用的内核 |
| --- | --- |
| VLESS + TCP、gRPC、WebSocket 等原有传输 | 沿用 sing-box |
| VLESS + XHTTP 或 SplitHTTP | sing-box 负责流量接管和分流，Xray-core 负责 VLESS 与 XHTTP |
| 原有外部插件协议 | 保留原有插件路径 |

打开「节点 → 添加 → VLESS」，选择传输方式 `xhttp`。按服务端填写 UUID、服务器地址及端口，Flow 留空。可从分享链接导入 `type=xhttp` 或 `type=splithttp`，Clash YAML 使用 `network: xhttp` 和 `xhttp-opts`。

- **Host** 对应 HTTP 请求主机名，**Path** 默认为 `/`。不要把服务器 IP、Host 和 TLS 的 SNI 混为一项。
- **Mode** 可选 `auto`、`packet-up`、`stream-up`、`stream-one`。优先按节点提供方的设置填写。
- **安全设置** 支持 TLS 和 [REALITY](reality.md)。无加密模式仅建议用于隔离测试。普通 TLS 要求校验证书。
- **Extra** 接受 JSON 对象。可用字段见 [Xhttp.kt](../app/src/main/java/com/neverlose/android/fmt/v2ray/Xhttp.kt)。暂不支持独立下载通道、HTTP/3、Vision 与 XHTTP 组合、ECH、自定义证书和新版 VLESS 加密。请使用服务端提供的兼容配置。
- **测速** 先做 URL 测试，再连接并访问目标站点。TCP 端口可达不足以证明 XHTTP 路径、TLS 和身份验证正确。

## 运行路径

```mermaid
flowchart TD
    A[Android VPN 或本地代理] --> B[sing-box 规则匹配]
    B --> C[常规出站]
    B -->|VLESS + XHTTP| D[本机 SOCKS5 认证入口]
    D --> E[Xray-core]
    E --> F[sing-box 固定目标映射]
    F --> G[实际服务器或代理链下一跳]
```

只有构建出的活动配置包含 XHTTP 时才加载第二套原生库。选择器或负载均衡组可能同时包含多个 XHTTP 节点，每个映射单独启动实例。即使当前选择普通节点，组内其他 XHTTP 实例也可能在运行。切换到普通单节点配置并重连可减少实例数。

本机 SOCKS5 入口只监听回环地址，使用随机密码。Xray 配置从内存传递。导出的配置仍可能包含节点凭据，请勿公开。断开服务或完成 URL 测试后关闭对应实例，原生库本身可能驻留到进程结束。安装包会增大，真机冷启动、耗电、延迟和吞吐量尚无对照数据。

## 复测

[构建说明](build.md)列出了两个模块的依赖。在 Linux 上用仓库中的 sing-box 运行完整回环测试，所有流量都留在本机。

```bash
export SING_BOX_BIN="$(mktemp -d)/sing-box"
(cd sing-box && go build -tags with_utls,badlinkname,tfogo_checklinkname0 -ldflags=-checklinkname=0 -o "$SING_BOX_BIN" ./cmd/sing-box)
(cd xray && go test -v -count=1 ./...)
```

真机上建议分别检查普通 TCP 节点、XHTTP 单节点、混合分组、并发测速、断开重连和 Wi-Fi 切换。反馈时请附系统版本、架构、传输模式和脱敏错误信息，隐藏 IP、域名、UUID 和订阅链接。
