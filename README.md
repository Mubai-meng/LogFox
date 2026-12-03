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

在 `设置 -> 服务 -> MCP 服务器` 中启用后即可连接客户端。端点使用带 Bearer 鉴权的
Streamable HTTP，因此配置里要带上同一界面显示的令牌：

```json
{
  "mcpServers": {
    "logfox": {
      "type": "http",
      "url": "http://<设备 IP>:8765/mcp",
      "headers": {
        "Authorization": "Bearer <令牌>"
      }
    }
  }
}
```

也可以先执行 `adb forward tcp:8765 tcp:8765`，再使用 `http://127.0.0.1:8765/mcp`。

如果客户端只能填服务器地址、不支持自定义请求头，把同一界面的「需要鉴权令牌」关掉即可：
此后连接时只填 `http://<设备 IP>:8765/mcp`，无需携带令牌。关闭鉴权意味着同一网络内的
任何人都能读取这些日志，只适合在可信网络中使用。

提供的工具：`logs_query`、`logs_statistics`、`logs_clear`、`logcat_dump`、`crashes_list`、
`crash_get`、`filters_list`、`recordings_list` 与 `device_info`；另有两个资源
`logfox://logs/recent` 与 `logfox://crashes/recent`。

工具描述、参数说明、instructions 与返回结果都跟随应用语言，中文设备上会输出中文内容，
当前内置英文与简体中文。

## 下载

<a href="https://f-droid.org/packages/com.f0x1d.logfox">
    <img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png"
         alt="Get it on F-Droid"
         height="80" />
</a>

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
