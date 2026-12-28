# 自我方舟 M2 · 测试交付

状态为源码与 APK 候验，尚无手机端通过结论。远端 M1 基线 938af47c7859989cbe0cb85bdc97edeaf510a20a 仅供项目经理同步参考。独立本地分支 m2 继承 7249367，保留 m1 和 m1-mcp。未登录、推送、覆盖首页或进入 M3。

## 复现

在工程根目录运行以下命令。Android SDK 路径由 ANDROID_HOME 指定，构建不联网。输出 SelfArk-M2.apk，独立测试签名密钥仅在构建临时目录短暂存在。每次构建签名不同，不能直接更新到另一测试包。未使用发布签名。

```sh
sh core/test.sh
bash android/build.sh
bash android/check.sh
```

使用 Debian OpenJDK 21.0.13.1 编译模块、运行时与 keytool（GPL-2.0 + Classpath Exception），Java 17 源码和字节码。Android SDK Platform 35 与 Build Tools 35.0.0 提供 Android API、aapt2、D8、zipalign、apksigner、aapt，按 Android SDK 许可及随附 NOTICE 使用，未分发工具。Python 3.12.16（PSF-2.0）与 SQLite 3.55.0（公有领域）只用于桌面测试。Info-ZIP Zip 3.0（Info-ZIP 许可）用于封装。无应用第三方依赖或新增服务。

## 实测结果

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
Verifies
Verified using v1 scheme (JAR signing): false
Verified using v2 scheme (APK Signature Scheme v2): false
Verified using v3 scheme (APK Signature Scheme v3): true
Verified using v3.1 scheme (APK Signature Scheme v3.1): false
Verified using v4 scheme (APK Signature Scheme v4): false
Verified for SourceStamp: false
Number of signers: 1
      A: android:allowBackup(0x01010280)=(type 0x12)0x0
      A: android:fullBackupContent(0x010104eb)=(type 0x12)0x0
      A: android:usesCleartextTraffic(0x010104ec)=(type 0x12)0x0
      A: android:dataExtractionRules(0x0101063e)=@0x7f030000
        A: android:name(0x01010003)="selfark.Main" (Raw: "selfark.Main")
Lselfark/Main;
PASS APK signature, alignment, no permission requests, backup flags, launcher
c33588bacadc77c0a9345a7b36713390a4adb404f08d3808ce8f728a7c6ef9fd  SelfArk-M2.apk
```

- A01 继承同名不合并、别名、原文和主题检索测试。界面支持多词取交集，单对象选段。未在设备验证点选。
- A02 规则识别 E1 双主题、月相、索引、诗歌和待分类。纯函数重跑不写库，人工选择独立保存。16 个领域与 10 类内容为本地初始词表，可手动添加标签。尚无完整词表编辑器、多对象一次关联或按句自动切分。
- A03 原 T01–T08 及手机演示 Sample 在桌面 SQLite 重开后均通过。三月分享隔离、候选、关闭、写入顺序和版本修正由 JVM 覆盖。没有搜索缓存。历史入口只读。
- A04 E1 结构化会话与 E2 文本走应用共用解析和写入方法。三月预览限制 300 字，本地 Java 接收器核对内容与取消零发送。尚未验证 Android 系统接收、文件选择、分享面板和实际接收应用。
- A05 检查稳定请求、冲突、空白、纯链接、损坏文件、未知角色、同刻顺序、时区、认证失败和 SQLite 回滚。桌面测试通过临时管道传递随机测试密钥，两个 JVM 进程之间只持久化密文，抽检数据库中五个明文片段均未找到。此测试没有运行 Android Keystore 或 SQLiteOpenHelper。未核实实际进程重启、系统备份、键盘或设备日志。A06 与正式发布未执行。
- 修改 core/Ark.java 增加内部快照与标签访问，原回归及 MobileTest、RestartTest 验证。修改 core/test.sh 串行运行全部测试。新增 Flow、Json、Seal、Sample 由上述两个新增测试和 restart.py 覆盖。MemoryTools 与原测试代码不变。

## 构建排障与限制

D8 8.6.2-dev 对 --min-api 35 报不支持，改用 34 生成兼容字节码，应用清单仍要求 Android 15/API 35，目标 35。初版 DEX 改写 record 后无预期反射元数据，改为逐字段编解码并复测。尝试 javac --system none 时找不到 java.lang，恢复 JDK 编译加 android.jar 类路径，另核对 SDK 中 Stream.toList、readNBytes、strip、isBlank。编译仍提示旧 Activity 回调 API。未找到 adb、emulator 和 /dev/kvm，未完成安装、启动、截图、录屏、触摸、SAF 外部文件往返或真机隐私检查。签名与静态检查不能证明启动成功。

## 设备待验路径

1. Android 15 或更高版本打开「自我方舟」，选择「体验观星课」，进入时间轴，2026-04 分别关闭和打开今天回看，核对 V2、筹备与试讲、北极星候选。查看三月，仅勾选 V1 原话，取消一次，再向本地接收端确认一次。
2. 退出演示。收录 android/samples/sky-001.json，确认两个主题，填写标题「观星课怎么上」、别名「星图课」、观点「先讲星图，再找北斗」，主动勾选采纳。粘贴 sky-002.txt，手动关联原 ID，填写新观点再采纳。普通导入按实际时间写入，历史样例使用独立模拟时钟。
3. 查找对象，追加候选，测试采纳或关闭。更正阶段时取消筹备并添加试讲，检查补录标识。重启后核对记录。通过我的仓库导出全部明文 JSON，选段页预览 Markdown，自选本地位置。暂不导入外部备份。
