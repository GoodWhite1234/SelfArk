# Changelog

## Unreleased
- 2026-12-27：初始化项目文档，确立 M1–M3 验收阶段和隐私边界。
- 尚未验收内核、APK 或发布。

## 2026-12-28 · M1 / M2 测试里程碑

- M1：五类记录、双时间查询、T01–T08 与 MCP 七接口权限测试通过，对应可回退节点 `938af47`。
- M2：增加本地 Android 四入口、AES-256-GCM/Android Keystore 加密持久化方案、离线分类、选段分享和导出；独立 JVM 与桌面 SQLite 回归通过，Android 15+ 测试 APK 已签名交付。真机启动、系统分享、Android 加密存储与备份仍待验。尚未正式发布。
- 用户数据主权与未来 MCP 接入原则记录在 `docs/SelfArk-Data-Control.md` 和 `docs/SelfArk-MCP.md`。
