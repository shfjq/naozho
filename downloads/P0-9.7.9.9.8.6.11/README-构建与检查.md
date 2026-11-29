# APK45 原签名构建交付

## 整合范围

实际整合基线是APK44提交015fdf880c9fccd5cd1089bac78835532b6a5810；历史原始基线0ba11e1579b7096afb55c4af3ea04f3759cde89f已验证为祖先，并非在APK43上强行套用45补丁。

附件PATCH、changed-files和README的SHA均符合提供清单。四个文件原始SHA匹配后执行git apply --check，再应用一次；应用后四个新SHA完全匹配。没有手工改写补丁逻辑。

仅修改app/build.gradle.kts、AlarmRingState.kt、AlarmRingService.kt、AlarmSounds.kt。Manifest、权限、签名配置、天气、旋转及全部Root模块代码/身份表均未修改。没有生成新密钥或交付签名私钥。

## 任务选择

使用原JDK17/SDK35/Gradle缓存离线运行：

    ./gradlew --offline -I <原离线测试环境配置> :app:assembleDevelopment :app:testDevelopmentUnitTest --tests 'com.naozho.clock.alarm.*'

项目没有testDevelopmentDebugUnitTest这个变体任务；实际对应testDevelopmentUnitTest。未运行其他包的大规模测试。版本为com.naozho.clock / 0.6.30-dev / 45。

## prepare→授权→READY→start静态检查

AlarmSounds.newPlayer()先设置USAGE_ALARM、数据源并完成MediaPlayer.prepare()后返回；AlarmRingService.play()先取preparedSession（实际audioSessionId），有效时写phase=prepared，再awaitPolicy，最后才执行player.start()。start后读取actual session，随后写phase=started。

READY要求state=READY及相同ring_id、session_id；错误标识不会被当READY。失败文件匹配ring/session时返回FAILED。无匹配文件时以elapsedRealtime定义450ms逻辑预算，每次协程delay15ms，超时返回TIMEOUT。

TIMEOUT/FAILED正常路径会记录失败并继续走player.start()，没有因缺READY而主动取消闹铃的分支。注意450ms是逻辑等待预算，不是调度、文件IO及数据库审计都计算在内的硬实时上限；该检查不证明任意系统故障下都可听见铃声。player.start自身仍可能抛异常并走原有后备音源路径。实际音频路由和可听性由DSH真机验收，本轮未操作设备。

Session一致性：prepared>0且actual>0且二者不同时记录audio_session_mismatch并写session_mismatch失败；不会悄悄把不一致当READY。随后仍写入actual session的started状态。actual<=0没有进入这个不一致分支，也不会写started；现有补丁没有为此新增专用审计。源码按原件保留，这些边界不能写成全面验证通过。

停止、超时、失败及销毁沿用clear，删除alarm-ring.state、临时文件、audio-policy.ready和audio-policy.failed；已知ringId时避免清除其他新ring。

现有Alarm包测试不含本次awaitPolicy握手和MediaPlayer/Root联调的专用用例，测试通过不能替代该流程的真机验收。未重新研究AudioPolicyMix，未实现或修改Root helper。

## 签名与配套

使用原已存在的debug密钥，keytool指纹和APK44/45的apksigner完整SHA-256证书均须为801bc9dd5ea1144377f8e4520e1bb8bf6950e9e8d22733bba0465076df1c9578；实际验证输出随包交付。

APK满足同包名、同证书和递增版本码的覆盖升级条件，但本轮没有进行安装、卸载、清数据、Owner/系统设置修改。Root模块身份表未添加45，DSH需按真实APK SHA完成后续配套，不能把旧模块接受45视作已通过。

## 实际结果

assembleDevelopment与指定Alarm测试联合任务成功。4个Alarm测试类共23项、失败0、跳过0；未运行其他包测试。结果见tests.json及XML包。新旧证书及v2验证通过，最终APK身份见APK-identity.json。没有真机安装或响铃/Root READY实测。
