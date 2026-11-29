# P0-9.7.9.9.6.2.2 — 系统输入法方向候选版

已完成代码、构建和离线验证，尚未安装或验收 CPDAY10。不能将本候选版称为“真机输入法横屏已通过”。

- APK：com.naozho.clock 0.6.28-dev / 43，继续使用原证书。
- 模块：naozho_wake 1.6.0 / 17，精确验证35～43，包含独立 rotation.jar。
- 原因：42只变换 Compose 内容，系统 IME 是独立窗口，不属于 Compose 变换树。
- 修复：四个可见 Activity 请求真实 landscape；共享渲染容器按真实 Display.rotation 补偿剩余角度，真实旋转为1时不再追加90°。Dialog使用同一规则。
- Root：事件驱动的独立方向守护，默认关闭，读取能力核验后可启用。优先接受已生效的原生方向；固件忽略 Activity 请求时，才使用 WindowManager 临时旋转租约。只有43、正确签名/完整APK/UID/Owner/受保护Receiver/Root专用只读租约均通过时才允许改变方向。
- 不改变：weather.sh、天气算法、唤醒状态机、RETURN/COMMIT/DeliveryProof、接收器权限、Device Owner、LockTask策略、原有数据库。

## 文件

- `naozho-0.6.28-dev.apk`、`naozho_wake-1.6.0.zip`：候选安装文件。
- `naozho-0.6.27-dev-rollback.apk`、`naozho_wake-1.5.9-rollback.zip`：逐字节原始回滚文件。
- `P0-9.7.9.9.6.2.2-source.zip`：完整源码，含测试与构建脚本。
- `安装与回滚.md`：部署门槛、停用、异常恢复与保留数据降级。
- `技术与验证报告.md`：固件证据、实际调用、权限、测试结果与未知项。
- `真机输入验收表.md`：键盘截图、中文候选、其他输入与Freeme恢复，全部待DSH填写。
- `cpday10_ime_inspect.py`：最小范围只读检查，原始 dumpsys 不落盘、不包含输入内容。
- `offline-tests.json`、`artifact-verification.json`、`firmware-api-evidence.json`：机器可读验证。
- `SHA256SUMS.txt`：公开文件完整校验值。

当前默认IME包名、Service、其自定义窗口参数和横屏能力尚无本轮实机输出；提供检查工具，不冒充已识别。真实键盘截图、中文拼音和Freeme方向恢复均待DSH。未经审查不安装、不启用Root方向守护。
