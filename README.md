# LogFox

<img src="./app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="200" />

Yet another LogCat reader for Android

[![license](https://img.shields.io/github/license/F0x1d/LogFox)](./LICENSE)
[![release](https://img.shields.io/github/v/release/F0x1d/LogFox)](https://github.com/F0x1d/LogFox/releases/latest)
[![downloads](https://img.shields.io/github/downloads/F0x1d/LogFox/total)](https://github.com/F0x1d/LogFox/releases/latest)

## Features

- [Shizuku](https://shizuku.rikka.app/), Root & ADB support
- Record logs and export to ZIP with device info
- Observe and get notifications about Java/JNI crashes and ANRs
- Powerful filters for logs
- MCP server exposing logs, crashes and filters to AI clients
- Accessibility support
- Material You design

## MCP server

LogFox can serve its own data to AI clients over the Model Context Protocol, so an agent reads
logcat lines, saved crashes and filters instead of asking for screenshots.

Enable it in `Settings -> Service -> MCP server`, then connect a client. Because the endpoint
speaks Streamable HTTP with bearer authentication, the config carries the token shown in the same
screen:

```json
{
  "mcpServers": {
    "logfox": {
      "type": "http",
      "url": "http://<device-ip>:8765/mcp",
      "headers": {
        "Authorization": "Bearer <token>"
      }
    }
  }
}
```

`adb forward tcp:8765 tcp:8765` and `http://127.0.0.1:8765/mcp` work as well.

Exposed tools: `logs_query`, `logs_statistics`, `logs_clear`, `logcat_dump`, `crashes_list`,
`crash_get`, `filters_list`, `recordings_list` and `device_info`. The two resources are
`logfox://logs/recent` and `logfox://crashes/recent`.

Tool descriptions, argument hints, instructions and results follow the app language, so a Chinese
device gets Chinese output. English and Simplified Chinese are bundled.

## Download

<a href="https://f-droid.org/packages/com.f0x1d.logfox">
    <img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png"
         alt="Get it on F-Droid"
         height="80" />
</a>

## Screenshots

<p align="center">
  <img src="./metadata/en-US/images/phoneScreenshots/1.png" width="30%" />
  <img src="./metadata/en-US/images/phoneScreenshots/2.png" width="30%" />
  <img src="./metadata/en-US/images/phoneScreenshots/3.png" width="30%" />
  <img src="./metadata/en-US/images/phoneScreenshots/4.png" width="30%" />
  <img src="./metadata/en-US/images/phoneScreenshots/5.png" width="30%" />
</p>

## License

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
