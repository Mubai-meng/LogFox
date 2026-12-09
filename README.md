# LogFox

<img src="./app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="200" />

一个 Android LogCat 阅读器

[![license](https://img.shields.io/github/license/F0x1d/LogFox)](./LICENSE)
[![release](https://img.shields.io/github/v/release/F0x1d/LogFox)](https://github.com/F0x1d/LogFox/releases/latest)
[![downloads](https://img.shields.io/github/downloads/F0x1d/LogFox/total)](https://github.com/F0x1d/LogFox/releases/latest)

## 功能

- 支持 [Shizuku](https://shizuku.rikka.app/)、Root 与 ADB
- 录制日志，并连同设备信息一起导出为 ZIP
- 监听 Java/JNI 崩溃与 ANR，并及时发出通知
- 强大的日志过滤器
- 内置 MCP 服务器，向 AI 客户端提供日志、崩溃与过滤器
- 无障碍支持
- Material You 设计

## MCP 服务器

LogFox 可以通过 Model Context Protocol 把自身数据交给 AI 客户端，让智能体直接读取 logcat
日志、已保存的崩溃与过滤器，不必再靠截图。

在 `设置 -> 服务 -> MCP 服务器` 中启用后即可连接客户端。服务同时开启两个监听端口，
两者都使用带 Bearer 鉴权的 Streamable HTTP：

| 端口 | 绑定地址 | 用途 |
| --- | --- | --- |
| 本地端口，默认 8765 | `127.0.0.1` | 配合 `adb forward tcp:8765 tcp:8765`，端点始终是 `http://127.0.0.1:8765/mcp` |
| 局域网端口，默认 8766 | 全部网卡 | 供同一网络内的其他设备连接，端点形如 `http://192.168.1.23:8766/mcp` |

本地端点不会随网络变化，只要不改端口就永远是 `http://127.0.0.1:<本地端口>/mcp`：

```json
{
  "mcpServers": {
    "logfox": {
      "type": "http",
      "url": "http://127.0.0.1:8765/mcp",
      "headers": {
        "Authorization": "Bearer <令牌>"
      }
    }
  }
}
```

局域网端点中的地址在首次启用时自动检测 Wi-Fi 地址并固定下来，之后即使 DHCP 换了 IP 也不会
自行改变。需要更换时，在 `设置 -> 服务 -> MCP 服务器 -> 局域网地址` 里手动填写，或清空该
项让它重新检测当前地址。两个端口不能相同，界面会拒绝冲突的取值。

本地端口只监听 `127.0.0.1`，因此以前直接用「设备 IP:8765」从局域网连接的客户端需要改填
局域网端点（默认 `http://<固定地址>:8766/mcp`），其余配置不变。

如果客户端只能填服务器地址、不支持自定义请求头，把同一界面的「需要鉴权令牌」关掉即可：
此后连接时只填端点地址，无需携带令牌。关闭鉴权意味着同一网络内的任何人都能读取这些日志，
只适合在可信网络中使用，不需要局域网访问时可以把局域网端口留给其他用途。

提供的工具：`logs_query`、`logs_statistics`、`logs_clear`、`logcat_dump`、`crashes_list`、
`crash_get`、`filters_list`、`recordings_list`、`recording_logs` 与 `device_info`；另有三个资源
`logfox://logs/recent`、`logfox://crashes/recent` 与 `logfox://recordings/active`。

正在录制时以 `recording_logs` 为主：它读取的是当前录制文件，文件只追加不覆盖，而内存缓冲区
会随新日志不断裁剪。工具描述与 instructions 里已写明这条优先级，agent 会在录制期间自动优先
读它；`logfox://recordings/active` 则给出同一份内容的最近 100 行，便于客户端轮询。

工具描述、参数说明、instructions 与返回结果都跟随应用语言，中文设备上会输出中文内容，
当前内置英文与简体中文。

## 下载

<a href="https://f-droid.org/packages/com.f0x1d.logfox">
    <img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png"
         alt="Get it on F-Droid"
         height="80" />
</a>

## 从源码构建

```bash
./gradlew :app:assembleRelease -Plogfox.abis=arm64-v8a
```

版本号以 `gradle.properties` 里的 `logfox.versionName` / `logfox.versionCode` 为准，本地构建
直接使用它们；CI 通过 `VERSION_NAME` / `VERSION_CODE` 环境变量覆盖，变量为空时同样回退到
`gradle.properties`。发版前请在 `gradle.properties` 里同时递增两者，避免 APK 显示出与实际
不符的版本。

## 截图

<p align="center">
  <img src="./metadata/en-US/images/phoneScreenshots/1.png" width="30%" />
  <img src="./metadata/en-US/images/phoneScreenshots/2.png" width="30%" />
  <img src="./metadata/en-US/images/phoneScreenshots/3.png" width="30%" />
  <img src="./metadata/en-US/images/phoneScreenshots/4.png" width="30%" />
  <img src="./metadata/en-US/images/phoneScreenshots/5.png" width="30%" />
</p>

## 许可证

本项目以 GNU 通用公共许可证第 3 版或更高版本发布。许可证法律文本保持英文原文，正式条款以下方
英文为准。

```txt
Copyright (C) 2022-2026 Maksim Zoteev

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.
```
