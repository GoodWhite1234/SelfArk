# SelfArk M1 增量测试报告

本地 m1-mcp 分支继承 e99e8cc，原 m1 快照保留。OpenJDK 21.0.13.1，Java 17 源码及字节码目标，依赖与许可沿用 SelfArk-M1.md，无新增依赖。运行 sh core/test.sh，分别启动 ArkTest 与 MemoryToolsTest，两次均用独立 JVM 的合成样例。原 T01–T08 在核心运行，接口测试另查三月、四月双视角和六月。增量首轮通过，无新增失败。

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
```

权限测试使用本地模拟策略，覆盖同名对象越界、外部修改范围、独立权限和撤销、禁止检索候选与原话、追加候选前后历史与来源一致。未验证并发撤权、真实身份认证、MCP 服务或客户端、Android、持久化和 M2。仅同步 core 和 docs 下工程文件，history.bundle 用于本地审计。未修改远端 README。
