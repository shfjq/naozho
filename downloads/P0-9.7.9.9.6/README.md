# 念晴 CPDAY10 · P0-9.7.9.9.6

固定顺时针90°钟面，保持原设计；物理测量交换宽/高并使用同一Compose层处理触摸逆变换。设置、地区选择、退出确认及Freeme不做钟面旋转。

- [新版APK：0.6.26-dev /41](naozho-0.6.26-dev.apk)
- [配套模块：naozho_wake 1.5.8 /15](naozho_wake-1.5.8.zip)
- [完整配套包](P0-9.7.9.9.6-release-bundle.zip) / [完整源码](P0-9.7.9.9.6-source.zip)
- [安装、验收与回滚](安装与回滚.md) / [验证报告](验证报告.md)
- [旋转前后对照](界面对照.html) / [修改前图片](clock-before.png) / [修改后图片](clock-after-90cw.png)
- [修改文件清单](修改文件清单.txt) / [SHA256SUMS](SHA256SUMS.txt) / [签名与权限核验](offline-verification.json)
- 原件回滚：[APK40](naozho-0.6.25-dev-rollback.apk) / [模块1.5.7](naozho_wake-1.5.7-rollback.zip)

先更新模块，再覆盖安装APK41。回滚时顺序相反：先恢复APK40，再恢复旧模块；也可暂留兼容40的1.5.8。用户已单独批准wake.jar仅增加41的精确身份支持，weather.sh和全部其他运行脚本逐字节不变。

17项针对性应用/生命周期回归和46条模块身份/派发断言通过。对照图来自Robolectric API35原生渲染，不是CPDAY10照片。云端未连接手机；真实方向、触摸、ROM遵从portrait、息屏和重启仍待DSH批准部署后验收。
