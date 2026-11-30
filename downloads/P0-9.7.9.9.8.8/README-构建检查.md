# APK46 构建与定向验证

APK：com.naozho.clock / 0.6.31-dev / 46，原证书签名。基线为APK45提交af04b4b8c37cf76979c18166f221427c8acba707；APK46-preview.patch在该基线git apply --check通过，新增文件完整包含在补丁中。

仅APK三处生产文件变更：版本配置、Manifest、新ClockPreviewReceiver.kt。上传Root补丁及Root开发ZIP仅作接口参考，没有应用、构建、修改或安装。天气、音频、现有横屏代码、MainActivity、正式RETURN/COMMIT、ModeState和LockTask实现均未修改。Root身份表未添加46，后续由DSH配套。

## 两处明确的补丁偏差

1. 原show的主线程任务调用异步hide，hide任务排在创建新view之后执行，立即撤销新预览。原补丁定向测试5项中1项复现失败。修复为同一主线程内hideNow同步清除旧窗口，再创建新窗口；对外hide仍排入主线程，所有窗口操作串行。
2. 原receiver exported=true但无权限保护，普通应用可发送SHOW/CANCEL，不能称为“仅Root观察器触发”。现为新receiver增加android.permission.STATUS_BAR_SERVICE保护，复用项目既有系统/Root广播边界，不改变Root命令、原Receiver或其他权限。并非声明只允许UID0；持有该权限的可信系统进程也可投递。真实Root模块能否在CPDAY10向新组件合法投递仍由DSH核验，不仅凭Root身份宣称通过。

以上只修预览自身生命周期和入口保护。source.patch给出相对于APK45的完整差异，ClockPreviewReceiver.kt为最终代码。没有隐瞒偏离DSH原补丁。

## 注册与运行条件

Manifest新增SYSTEM_ALERT_WINDOW用途声明；声明不等于已获悬浮窗授权。本轮没有授予appops或修改手机设置。ClockPreviewReceiver注册WAKE_PREVIEW和WAKE_PREVIEW_CANCEL，组件名与DSH接口一致。

SHOW在主线程执行，先Settings.canDrawOverlays，未授权不创建窗口，也不打开设置Activity。窗口TYPE_APPLICATION_OVERLAY，MATCH_PARENT，NOT_FOCUSABLE|NOT_TOUCHABLE|NOT_TOUCH_MODAL，固定标题NaozhoClockPreview；使用WindowManager.addView而非Activity。CANCEL与5秒超时均撤销窗口并清理tick及引用。重复SHOW先清除旧窗口，不累计并存预览。

接收器自身不判断GUARD1/正式请求epoch/维护暂停，依赖受保护的Root触发和撤销协议；本轮没有把Root侧资格验证搬入APK，也未伪造Android屏幕广播。

不调用startActivity、Task切换、startLockTask、RETURN或COMMIT。正式链路源码未修改。但新增overlay会改变系统窗口集合，是否被实际Root1.7.4守卫正确识别、是否造成covered、焦点/Root投递、预览与正式钟面连续性，均需真机验证，不能从APK编译或flags推定全链路通过。

NOT_TOUCHABLE意味着该窗口不接收触摸，不等于已证明不同UID底层窗口可穿透触摸；Android不可信覆盖窗口的遮挡安全策略仍可能拦截底层触摸。PixelFormat.TRANSLUCENT也不自动证明不会遮挡或阻断输入。没有为此降低系统安全规则或修改Root守卫。

新增预览是独立原生窗口，没有修改或复用现有Compose横屏容器；其实际物理显示方向与正式时钟的视觉一致性未真机验证。5秒为主线程延迟撤销机制，不是繁忙/冻结进程下的硬实时承诺；进程死亡时窗口清理由Android处理。

## 定向测试

复用原JDK17、SDK35、Gradle缓存，--offline。任务assembleDevelopment及testDevelopmentUnitTest，仅选择ClockPreviewBuildTest，没有运行历史大规模测试。测试源码通过临时外部sourceSet加入，未混入生产APK。

原补丁：5项、4通过、1失败，原始失败日志已保留。
修复后：6项、6通过，覆盖未授权拒绝、overlay类型/非焦点/非触摸flags、无Activity启动、SHOW不自撤销、5秒超时、显式取消、重复SHOW唯一窗口、Manifest注册及保护权限。

Robolectric SDK35不是CPDAY10，不能替代API36真机窗口/触摸和Root广播验收。没有手机在线测试、没有宣称预览500ms内出现或已经消除桌面闪现。

## 交付边界

新旧APK apksigner v2验证及证书匹配输出随包。签名证书为801bc9dd5ea1144377f8e4520e1bb8bf6950e9e8d22733bba0465076df1c9578。不包含私钥或口令。

没有连接手机、安装、重启、授予悬浮窗、更新Root模块或系统配置。DSH拿到真实APK SHA后更新配套模块身份，并审查新receiver权限投递；未完成配套前不要将原模块兼容46视为已通过。
