# Freeme退出与方向保护

离线生产流程已验证：真实七次合成触摸（前6次无确认框）→横向退出确认→取消保持LOCKED；再次七次→确认→NONE、ANDROID模式和Freeme显式启动Intent。Owner保留，独立锁定启用状态保留。

离线夹具先设置非默认user_rotation=2、accelerometer_rotation=1，进入闹钟和退出后两个值保持原样。此设置仅存在Robolectric测试环境，未操作手机。生产代码没有写这两个系统旋转设置，也未改Freeme组件或配置；可见自有Activity的portrait只约束本应用承载窗口。

未在云端运行原厂Freeme，因此“Freeme真实可见方向、正常停留、再点图标回到横向闹钟”均待DSH真机确认。不能用Intent投递或NONE状态冒充桌面方向验收。测试不涉及恢复出厂、Owner重配或系统固件修改。
