# VLESS + REALITY 调试指南

适用范围为包含独立 REALITY 选项的开发版。已发布的 v2.5.4 在 TLS 设置中填写公钥和 Short ID。

## 先确认传输方式

打开「节点」，编辑 VLESS 节点。在安全设置中选 **REALITY**。已有 TLS 节点若保存了 REALITY 公钥，编辑时会自动识别。改回普通 TLS 并保存会清空公钥和 Short ID，切换前请保留原始配置。

| 服务端参数 | 客户端填写方式 |
| --- | --- |
| TCP / RAW | 选 TCP。仅服务器要求 Vision 时选择 `xtls-rprx-vision` |
| gRPC | 选 gRPC，逐字核对服务名，注意大小写。不要照抄其他节点的 Vision 设置 |
| XHTTP / SplitHTTP | 双内核体验版支持 VLESS + XHTTP。Flow 留空，详见[双内核说明](dual-core.md) |
| `sni` / `serverName` | 填服务端允许的域名。地址为 IP 时需要单独填写，域名地址留空时默认使用该域名 |
| `pbk` / `publicKey` | 服务端提供的 32 字节公钥，通常是 43 个 Base64URL 字符。不要填写私钥 |
| `sid` / `shortId` | 偶数位十六进制，最多 16 位，保留前导零。只有服务端明确允许空值时才留空 |
| `fp` / `fingerprint` | 缺省使用 chrome。未知指纹会报错，请根据服务端要求选择支持的指纹 |

Clash YAML 的 `reality-opts` 使用 `public-key` 和 `short-id`。建议给 Short ID 加引号，例如 `short-id: "0012"`。混合订阅会跳过缺公钥或 XHTTP 参数不受支持 的条目，保留其他可解析节点。若整组只有此类条目，导入会提示错误。更新前请备份原始订阅。

## 分层排查

1. **导入后**核对传输、SNI、公钥、Short ID 和 Flow。原版已丢失的参数不能凭空恢复，需要重新导入原始链接。
2. **TCP 测试**只能检查地址和端口是否可达。端口可达时继续运行 URL 测试，确认握手和应用请求能完成。
3. **REALITY 验证失败**时检查上表字段和手机自动时间。格式校验无法确认公钥是否与远端配对。请勿通过关闭证书验证排查。
4. **URL 测试成功但应用不可用**时检查 VPN 应用范围、分流规则和 DNS。反馈时仅提供协议、传输、错误提示与版本，隐藏地址、UUID、订阅链接和其他凭据。

## 本地复测

按[构建指南](build.md)准备依赖。在仓库根目录执行以下命令。Android 测试覆盖分享链接、存储往返、Clash YAML、错误输入及普通 TLS 回归。Go 测试只使用回环网络、临时密钥和本地 TLS 目标，不依赖远端节点。

```bash
bash gradlew :app:testStandardDebugUnitTest --tests '*RealityTest'
(cd libcore && go test -tags with_utls,badlinkname,tfogo_checklinkname0 -ldflags=-checklinkname=0 reality_test.go)
```
