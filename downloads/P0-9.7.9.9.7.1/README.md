# P0-9.7.9.9.7.1 — SystemUI被动浮层分类修复候选

版本：naozho_wake **1.6.1 / 18**。时钟继续使用原 **0.6.28-dev / 43**，本轮没有构建或修改APK。

仅修复Root唤醒Guard1将小型、不可聚焦、边界可确认的SystemUI浮层归入unreviewed_overlay的问题。新增 `class=decor class_reason=verified_passive_overlay actual_blocker=false`。不按DisplayFloatingWindow名称或微信包名放行，不扩大第三方应用白名单。

## 当前验证状态

- 代码完成、模块构建完成，86项定向生产代码断言通过。
- 6窗**构造模型**：旧分类器 `VETO=additional_visible_window`，新分类器 `VETO=null`；decor 4→5，interactive 2→1，blocking 1→0，unknown 1→0。
- 原有装饰窗口/拒绝规则53项对照通过。
- 已收到DSH调查报告、旧探针输出、历史时间线及哈希清单，3份有清单记录的附件逐字节哈希核对通过。
- **尚未收到 `10-window-visible-raw.txt`。历史17:21完整原始快照回放未完成；不把模型回归冒充该回放。**
- 新模块未安装、未启用，微信真机完整链路未验证。旧模块的一次成功记录中浮层已销毁、前台回落Freeme，不能作为此次修复成功证据。

当前发布供代码审查；补齐现存原始快照并回放通过后，再按审核批准进入一次微信真机验收。无需重采已有数据。

## 文件

- `naozho_wake-1.6.1.zip`：候选模块。
- `naozho_wake-1.6.0-rollback.zip`：完整原版回滚模块。
- `P0-9.7.9.9.7.1-source.zip`：完整源码，含共享分类器、构建脚本及测试。
- `Foreground.java`、`WindowGeometry.java`、`VisibleWindowDump.java`：本次生产代码的独立副本。
- `classifier-before-1.6.0.jar`、`classifier-after-1.6.1.jar`：只在电脑JRE11+运行的回放工具，无ADB、无Android上下文、无进程执行能力。
- `baseline-classifier-source-1.6.0.zip`：旧分类器三份原始源码，来自记录的基线Git提交，可复现对照工具。
- `classifier-*-synthetic.log`：构造六窗模型对照，不是私人设备原始数据。
- `offline-regression.log`、`existing-decor-regression.log`：生产代码测试结果。
- `artifact-verification.json`、`evidence-status.json`：未变项及证据状态。
- `修复与回归报告.md`、`DSH安装验收回滚.md`、`SHA256SUMS.txt`。

所有设备原始附件留在私有工作区，不上传公开仓库。本包不含新APK，不改变天气、方向守护或唤醒状态机。
