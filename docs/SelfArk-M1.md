# SelfArk 自我方舟 · i · M1 验收记录

依据 SelfArk-v1-Dot.md 第 4、7、8 节与 Overview 四页。仅含新增工程文件。私库 HTTPS 读取要求登录，未克隆或推送。独立 Git 分支 m1，基线 e6db12975090ea8d9db35b395af176bd37b28205 仅作同步参考。解压后在根目录执行 `sh core/test.sh`，任一断言失败返回非零。历史可用 `git clone history.bundle audit` 查看。向原仓库普通提交 core/Ark.java、core/ArkTest.java、core/test.sh 和 docs/SelfArk-M1.md，保留原文件，勿提交 bundle。

## 工程选择

普通 Java 内存仓库，以 UUID 区分对象，写入时钟由仓库持有。每条来源是一条独立消息，保留 ZonedDateTime，未知发生时间按写入时间过滤。关联变更先整批校验再在锁内提交。标题与别名来自选定的采纳快照。读取先限制事实和写入时间，再按生效、写入、顺序升序排列，history 末项为当前，候选另列。日月年取下一段当地起点前一纳秒并限制到现在。无缓存。E1 两个主题由测试显式关联。E4 同批两项补记在四月当时隐藏、今天回看可见。T01–08 每行同时断言两个主题仍在。

OpenJDK Debian 21.0.13.1（GPL-2.0 + Classpath Exception）提供 java.base 和 jdk.compiler 编译运行，无第三方依赖。Git 2.56.1（GPL-2.0）记录和打包。未指定项目许可证。发现 Android API 35 android.jar 和 Build Tools 35.0.0 aapt2，仅检查存在，未链接或再分发。PATH 未找到 javac、Gradle、Maven、sdkmanager、adb、emulator，无 /dev/kvm。未验证 Android 构建、安装、模拟器、真机、Java 17 运行环境。

## 失败与复测

测试先行时缺 Ark.java。实现后模块编译器缺 ct.sym，--release 17 失败，改为 -source 17 -target 17，未校验 Java 17 API 集。b64cd22 新测 unknown 失败，误从六月当前 V4 取四月补记 V6 的来源，a5b623e 按版本号在历史中核对，核心未改。以下为修正后实测。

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
```

M1 仅验证内存核心与合成数据。未实现手机界面、持久化、导入去重、自动分类、分享出口、备份恢复和删除，未验收 A01–A06 全流程，未发布。等待 M1 验收。
