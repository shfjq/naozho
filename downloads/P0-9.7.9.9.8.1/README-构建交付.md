# 0.6.29-dev / 44 原签名APK构建交付

本轮只整合、审查、构建与测试，未连接手机，未构建Root模块，未修改身份表。

## 来源和完整性

源码仓库 /tmp/naozho-9798-app，基线c5abc41a9bfb9c5814cbab6029d87fb586f3a4dc。DSH补丁实际20个文件（15修改、5新增），全部基线及应用后的SHA与changed-files.txt逐个一致。单独ClockQuiet.java与补丁新增文件逐字节相同。没有重复应用，没有手改DSH代码。整合提交015fdf880c9fccd5cd1089bac78835532b6a5810。

补丁只更新Gradle版本，不改Manifest。最终APK保留ClockDeviceAdmin、ConfirmedPowerReceiver及其STATUS_BAR_SERVICE权限、PowerClockEntry、ModuleBootReceiver、RotationLeaseProvider。weather.sh与clock-identities.tsv保持原样。

## 构建与签名

复用原JDK17、Gradle8.11.1、Android SDK35与缓存，使用--offline，没有重新下载依赖。
任务为 :app:assembleDevelopment。Gradle基础versionName=0.6.29，development变体真实最终versionName=0.6.29-dev，versionCode=44，applicationId=com.naozho.clock。选择deployment会关闭现有development功能，故未选择它。

原密钥在原ANDROID_USER_HOME的既有debug.keystore中找到；keytool公有证书指纹与43、44两份APK的apksigner结果完全一致：
801bc9dd5ea1144377f8e4520e1bb8bf6950e9e8d22733bba0465076df1c9578。

新APK v1、v2签名验证通过。没有生成或替换密钥；交付包不含密钥文件或口令。包名相同、版本码递增、证书相同，具备覆盖升级的签名/包管理条件；未进行真机安装，不能保证原厂安装器的实际表现，也未声称Owner/数据保留已真机验收。

APK身份、大小和完整SHA见APK-identity.json。assemble-only.log记录单独构建成功。联合构建与测试命令因测试失败退出，不能把它写成全部检查成功。

## 测试实际结果

Android应用测试254项，234通过、20失败、0跳过、0 errors。失败明细见android-tests.json和junit-xml.zip：
ConfirmedPowerReturnTest 10；ClockDisplayTest 4；DevelopmentClockHandoffTest 2；RetainedClockWindowTest 2；ClockLockScreenTest 1；DevelopmentModeTest 1。

返回测试已有fixture只写wake-epoch.proof，而新路径还要求root-return.state，可解释部分授权相关失败；显示/旧View强制转换等另有失败。未在原基线上重跑全套，不能将20项全部认定为本补丁新引入，也不能全部当作无关而忽略。没有修改生产代码或测试来掩盖失败。

Root侧编译全部已有测试源码后，运行以下现有测试：
- ClockQuietTest：100项断言通过。
- WakeOrdinaryTest：67项通过（含通话策略）。
- SnapshotBoundaryTest：67项通过。
- WakePipelineTest：18项通过。
- WakeFlowTest：33项通过。

这些JVM断言使用生产类或共享实现，不能与Android测试数量混算，亦不等于CPDAY10功能通过。补丁未提供独立WakeSession生命周期、AlarmRingState或新rootReturnAuthorized的专用Android测试，相关能力不能标为完整自动化验收通过。

## 功能源码审查与未闭合事项

WRS v2：session绑定epoch并生成唯一request，12秒预算、有界快照重试/焦点回收；原WakeDispatch管道继续一次RETURN/COMMIT，回收复用请求不重复正式投递。ModeState对同一receipt增加幂等接受，不移除既有时效、模式与票据限制。

AlarmRingState在真实player.start之后写入应用私有filesDir；包含ring/plan/boot/session/uid；替代player刷新session，停止/超时/取消/销毁清理，服务启动清理残留。组件未新增导出入口；普通不同UID应用不能直接写此私有文件。Root同时检查clock UID、USAGE_ALARM、前台状态、boot和记录时限，不是只凭USAGE_ALARM放行。

但当前补丁存在以下审查限制，未擅自修改：
1. ClockQuiet.ActivePlayback只有UID/usage/state，没有实际sessionId；alarmReason未将record.sessionId与实际播放配置匹配。记录中的session_id仅要求非空，未严格拒绝-1，不能声称已证明“准确绑定指定闹铃音频会话”。
2. 播放state未知(-1)不被hasAuthorizedPlayback拒绝，需DSH确认固件API与实际活动语义。
3. root-return.state含request_id，但应用rootReturnAuthorized仅比对状态/emergency/boot/时间，不比对此ID与当前WakeTicket；票据仍有既有独立认证，但不能声称此文件具备请求ID强绑定。
4. emergencyCallInProgress反射异常时返回false，需结合Root通话门禁实际验证，不能宣称普通应用已可靠直接探测所有紧急通话。

这些发现不改变本轮“原样构建”结果，必须在配套模块审查/真机验收中处理，不能把签名兼容等同于功能安全通过。

## DSH后续配套

当前1.6.1身份表不接受44，拿到本APK后由DSH完成1.7.0/19。除增加44精确完整APK SHA，还需注意build.py、WakeApkIdentity中原允许版本集合固定35～43；仅追加TSV会失败。RotationDaemon还有限定43的旧条件，若需44的Root方向补偿，应单独核对；原生方向有效时该补偿非必要。

本轮没有替DSH更改这些逻辑，没有发布1.7.0模块或占位身份。不要单独安装44并把旧模块自动唤醒当作已兼容。完成配套模块与审核后才进入安装。本轮未执行ADB、安装、卸载、清数据、Owner/SELinux/系统设置修改。
