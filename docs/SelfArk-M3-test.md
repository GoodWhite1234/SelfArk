# M3 测试报告 · 0.3-test

本轮仅在本地 m3 分支开发。独立 M2 起点 234bff87b2f61c1065561ea7c305bab5507edec1。本轮子任务未写入远端，后续同步由项目管理方负责。APK 最低 Android 15/API 35，包名 app.selfark.m3，名称「自我方舟 M3」。签名每次构建临时生成，无法保证覆盖安装另一测试构建。保留 M2，用虚构数据测试迁移。

## 复现

解压源码后在根目录执行。历史包用于审计及跨版本迁移脚本，勿提交到项目。ANDROID_HOME 指向包含 platforms/android-35 与 build-tools/35.0.0 的 SDK。迁移脚本需完整 Git 历史；若使用开发快照的 history.bundle，可先克隆随包历史。如使用 GitHub 仓库完整克隆，脚本支持已验证的等价 M2 里程碑 3d88c1b2739d225f9a2bec504e301e95e234f90a。

```sh
sh core/test.sh
git clone history.bundle audit
(cd audit && sh core/migrate-test.sh)
bash android/build.sh
bash android/check.sh
```

编译使用 Java 17 源码和字节码目标，OpenJDK 21 运行。D8 按兼容 API 34 生成 DEX，清单限制最低 API 35。编译仍提示旧 Activity 接口。APK 的 SHA-256 针对本次签名产物，重建得到的签名及哈希会不同。

## 实际输出

```
PASS T01 V1 筹备 候选0
PASS T02 V2 筹备 候选0
PASS T03 V2 筹备 候选0
PASS T04 V2 试讲 候选0
PASS T05 V2 筹备 候选1
PASS T06 V2 试讲 候选1
PASS T07 V2 试讲 候选1
PASS T08 V2 筹备 候选1
PASS 批次原子性 未来生效 未知时间 原话引用 同刻标签 历史别名
PASS 历史隔离 补录 纳秒边界 时区 身份 检索 候选 同刻排序
PASS 七个本地接口 T/K 固定范围 动态撤权 分项授权 仅追加候选 原话与历史不变
PASS AES-GCM 随机 IV 篡改拒绝 内存快照重开
PASS 双入口 分类与人工更正 重试 冲突 损坏 空白 链接 未知角色 限选预览 本地接收 取消零发送
PASS 手机演示样例跨 JVM 重开 T01–T08 三月分享隔离
PASS SQLite 3.55.0 分块 回滚 文件明文抽检
PASS 清空 扩展处理 Markdown 限选 删除后禁止重建预览
PASS A06 JSON M2/M3 恢复 T01–T08 原话 ID 事件 未知扩展 删除 共享边界 MCP 失效
PASS 22 次拒绝后仓库不变
PASS original M2 export -> M3 legacy restore -> M3 export -> empty restore
Verifies
Verified using v1 scheme (JAR signing): false
Verified using v2 scheme (APK Signature Scheme v2): false
Verified using v3 scheme (APK Signature Scheme v3): true
Verified using v3.1 scheme (APK Signature Scheme v3.1): false
Verified using v4 scheme (APK Signature Scheme v4): false
Verified for SourceStamp: false
Number of signers: 1
package: app.selfark.m3
      A: android:allowBackup(0x01010280)=(type 0x12)0x0
      A: android:fullBackupContent(0x010104eb)=(type 0x12)0x0
      A: android:usesCleartextTraffic(0x010104ec)=(type 0x12)0x0
      A: android:dataExtractionRules(0x0101063e)=@0x7f030000
        A: android:name(0x01010003)="selfark.Main" (Raw: "selfark.Main")
Lselfark/Main;
PASS APK signature, alignment, no permission requests, backup flags, launcher
f630a5b184b6bdf2fb0274b3735d5a6239ad7badc0857ab8b8a2523de5d0a2a2  SelfArk-M3.apk
```

## 验收范围与失败修复

- T01–T08 原始、主机 SQLite 密文重开、JSON 恢复后的三组查询通过。七个 Java 接口权限回归通过，另验删除和恢复后旧授权无效。未连接外部 AI。
- A01 同名独立、主题、别名、原文；A02 词表与人工更正；A03 历史隔离、候选、补录、边界；A04 双路径与本地接收器、取消零发送；A05 重试、冲突、损坏、链接、角色、时区、加密、SQLite 回滚通过相应主机断言。未将桌面测试视作 Android 全流程验收。
- A06 先在 deca745 重现 duplicate object accepted，旧快照读取会覆盖同 ID 对象。改为临时仓库全量校验，拒绝重复 ID、悬空引用、标签环、乱序版本、错误 schema、字段和校验值等。新增测试第一次构造错误序号时没有命中对象末字段，测试自检报 invalid test mutation，修正样本后全部通过。22 次拒绝涵盖错误恢复、旧授权、扩展未确认删除和已删除预览，逐次比对拒绝前后备份一致。未知扩展、多对象共享同一消息、删除后历史与新导出隔离、清空和 Markdown 勾选通过。另从原 M2 commit 编译样例并通过管道迁入 M3，二次导出再恢复通过。
- 加密验证使用临时 JVM 测试密钥与桌面 SQLite，未实测 Android Keystore、SQLiteOpenHelper 或设备 PRAGMA secure_delete 行为。无 adb、emulator 或 /dev/kvm。安装、启动、截图、录屏、外部接收、SAF 文档往返、系统备份排除、真机重启与实际删除仍待验。未做渗透或独立安全审计。整库快照和 UI 主线程处理只适合小规模试用。
- 迁移细节见 SelfArk-Migration.md，依赖、许可建议和发布前未通过项见 SelfArk-Release-Checklist.md。无正式签名、无开源许可决定、无公开发布。
