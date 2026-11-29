# DSH定向回放、部署与回滚

## 当前门槛

本包为审查候选，暂不安装：先补齐DSH已保存的 `10-window-visible-raw.txt`（清单SHA为cdf364e9fcf2ea37c86e2ef915ecaf955211c15f7e4d75e16baa7cae5f7e8efd），完成确定性回放。无需重新开机或采集；不要用23号探针输出/13号时间线替代原始输入。

DSH可直接补传原文件，由Codex完成回放。也可在已有JRE11+电脑运行预编译工具，不需编写或编译代码、不使用ADB：

```powershell
Get-FileHash .\10-window-visible-raw.txt -Algorithm SHA256
java -jar .\classifier-before-1.6.0.jar .\10-window-visible-raw.txt 63f219 > .\replay-before-private.txt
java -jar .\classifier-after-1.6.1.jar .\10-window-visible-raw.txt 63f219 > .\replay-after-private.txt
```

预期旧版additional_visible_window，新版VETO=null且小浮层decor/verified_passive_overlay，微信app/focused_application。若仍拒绝，保留原输出交Codex定位，不修改原件、不删除窗口块、不再触发实体唤醒。日志只在本地保存，不能直接上传公开GitHub。

不传文件参数运行工具会使用明确标记的合成6窗模型；它不能算实际快照回放。JAR仅电脑使用，不上传手机，不用app_process执行。

## 获批准后的部署

1. 校验候选、回滚模块与SHA清单。APK继续原43，不安装/卸载APK、不清数据。
2. 按现有七连击确认退出流程进入NONE+正常Android；核对包名/version43、实际UID、Owner精确组件、Enforcing及原模块版本。记录原模块启用状态。保持Root方向守护关闭，本轮不改方向。
3. 停止原wake观察器：`adb shell su -c "sh /data/adb/modules/naozho_wake/stop.sh"`。不要动天气调度、naozho_boot、ADB-Enabler或其他模块。
4. 用KernelSU管理器安装naozho_wake-1.6.1.zip，按已验证的模块更新流程生效；若需要重启，只执行获批准的那次。不覆盖单个wake.jar做非正式热更新。
5. 确认1.6.1/18，按原Action启用一次wake观察器；新功能没有新配置项。确认唯一观察进程、APK43身份正常，weather.sh/身份表/rotation.jar与旧版一致。不启用power_daily或Root方向补偿。

## 只做一次微信定向验收

1. 打开微信真实正常聊天页，不使用浏览器或SplashActivity替代。核对真正前台及对应窗口。
2. 记录小浮层是否实际存在。手动按电源键息屏、再正常唤醒一次。
3. 检查Guard1、正式RETURN和COMMIT各一次、Root ATM、真实时钟焦点、LOCKED+80、唯一允许包com.naozho.clock，以及真实触摸。
4. 核对微信Task保留。确认现有开发退出正常。
5. 若本轮浮层未出现，如实记录“完整链路通过，但未现场复现浮层”；历史真实快照回放单列，不能合并冒充现场浮层通过。
6. 若失败，立即停止，只定位实际失败阶段，不重复唤醒、不重复浏览器测试。focus_id_unknown保留独立记录，本候选未修复它。

原流程可能在Guard1之前记录RETURN_PENDING_AT；它不是正式投递。不得为迎合时间线而重排既有业务，正式发送次数以原RETURN/COMMIT投递记录核对。

## 停用与回滚

- 停wake：使用原stop.sh。分类修复没有新守护进程、权限或配置文件。
- 当前Root方向守护原本为关闭；保持原状态。如果实际被启用，应先按其原手册rotation.sh disable/recover并确认恢复，再禁用/卸载整个模块，防止方向租约遗留。
- 用KernelSU管理器覆盖回滚为naozho_wake-1.6.0-rollback.zip，按已验证流程生效及恢复原启用状态。APK43与其身份完全兼容，不需要卸载或降级APK。
- 不删除应用数据、天气缓存或Owner；不修改SELinux、系统分区、系统旋转设置或计时。
- 原模块完整SHA：d37a142b4bd6012fc9fe33dfb43419fca2abdbc22788795e34d3983a54e068a2。

## 本轮真实验收状态

尚未部署1.6.1；没有1.6.1微信真机验收日志、触摸或返回通过证据。完成后由DSH保存：浮层是否出现、Guard1分类、RETURN/COMMIT次数、真实焦点、LOCKED/80/允许包、触摸和Task保留结果。不要以仅发送成功替代完整验收。
