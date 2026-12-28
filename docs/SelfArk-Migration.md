# 自我方舟 · M3 数据迁移说明

## 在手机上迁移合成样例

1. 保留 M2 应用及数据。M2 的「我的仓库 → 导出全部 JSON」会生成明文文件。选择可信的独立本地目录并保留原文件。第三方云文档提供者可能上传文件。
2. 另装「自我方舟 M3」（app.selfark.m3，Android 15 起），不要卸载 M2。进入空的 M3 仓库，选择「我的仓库 → 从 JSON 恢复至空库」，通过系统文档选择器打开备份。测试版限制 8 MiB，超限不会恢复。不要为导入而删除已有数据。
3. 旧版 M2 没有校验值。只对自己保管、来源可信的原件确认兼容恢复。M3 的校验值不能证明文件来源。不要主动移除校验字段。普通对话文件不得用于恢复。
4. 对照对象 ID、原话、标签与历史结果，再导出一份 M3 JSON。卸载会清除应用自己的密钥和本机仓库。不要靠复制数据库跨设备迁移。外部导出文件留存与删除由用户管理。
5. 「查找记忆 → 对象 → 展开原话与选段」可勾选对应消息，设定字数上限并预览。导出的 UTF-8 Markdown 即预览正文，含选定版本标题、T/K、采纳编号、内容及已选来源 ID 和原话，受总长度截断。它只用于阅读。文件内容来自输入，请使用安全的纯文本查看器。整库 JSON 包括未采纳内容和全部原话。

## 可独立读取的格式

UTF-8 JSON，根对象 schema 必须是 selfark.archive/1。表为数组，字段大小写固定。ID 为本地 UUID，引用按 ID 关联。seq 为全局写入顺序，高水位在根对象 seq，删除可能留空号。时间 Instant 使用 ISO 8601 UTC，来源 occurredAt 为含偏移的 ZonedDateTime，可带方括号时区，未知为 null。与 selfark.conversation/1 不互通。

| 集合 | 每条记录的字段 |
|---|---|
| objects | id, kind, createdAt, seq |
| sources | id, provider, requestId, messageId, speaker, rawText, occurredAt, recordedAt, seq |
| versions | id, objectId, seq, number, action, targetId, title, aliases, text, reason, sourceRefs, effectiveAt, recordedAt |
| tags | id, group, name, parentId |
| events | id, objectId, tagId, on, effectiveAt, recordedAt, seq, sourceRef |

- aliases、sourceRefs 是字符串数组。ADOPT 按对象从 1 连续编号，PROPOSE、DISMISS 为 0。targetId 可空，关闭须指向同一对象已存在的候选。标签 on 为布尔值。来源元数据、父标签和事件来源允许缺值，保留字段并写 null。原话按消息保存，不拆分单条消息中的句子。
- 对象版本及标签变动按 effectiveAt ≤ T 和 recordedAt ≤ K 筛选，再按生效时刻、写入时刻、seq 取末次采纳或操作。来源用 occurredAt，未知取 recordedAt。历史回看仍受当前访问限制。
- extensions 必须为对象。保留未知命名空间及其 JSON 值，含小数、嵌套对象、数组与空值。不执行、不解释。保留值语义，空白和转义形式可能变化。解析深度上限为根层 0 至 16，重复键与非法代理对拒绝。
- M3 增加 sha256，计算时移除此字段，沿原有键和数组顺序紧凑编码，按 UTF-8 取 SHA-256，以标准 Base64 含填充表示。编码器见 core/Json.java，双引号与反斜杠使用反斜杠转义，控制字符与代理对按每个 UTF-16 单元写小写四位 Unicode 转义。调整键顺序可能导致校验失败。它用于检测意外修改，不能防止主动篡改。M2 老文件没有此字段，兼容恢复只能检查结构和关系，无法检测所有合法值变化。
- 恢复先验证完整临时对象，包括集合、字段、唯一 ID、顺序与引用、版本编号、候选状态和标签环，再交给空库。Android 端在事务内重新使用目标设备密钥加密，不导入源设备密钥。禁止合并到非空仓库。独立实现可直接用通用 JSON 库读取明文文件。
- 单对象删除移除其版本、标签事件、独占消息与不再使用的直接标签，保留其他对象仍引用的消息及父标签依赖。未知扩展可能包含副本，因此有扩展时只能取消或明确同意清除所有扩展后删除。整库清空另需确认，连同孤立来源和扩展移除。删除和恢复会让同一 Ark 实例先前创建的 MemoryTools 授权失效。宿主替换仓库实例时也须撤销旧会话并丢弃旧视图。删除不清除已另存、外发或由其他应用保管的副本，未证明物理介质不可恢复。
- .selfark 仅预留，未定义可用的加密备份文件。未来应独立于手机密钥，由用户掌握恢复凭据。当前明文备份不含口令和设备密钥。
