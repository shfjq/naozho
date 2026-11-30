package com.naozho.clock.preview

import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Looper
import android.view.View
import android.view.WindowManager
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.*
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSettings
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],application=Application::class)
class ClockPreviewBuildTest {
 private val context get()=RuntimeEnvironment.getApplication()
 private fun current():View? {
  val f=Class.forName("com.naozho.clock.preview.ClockPreviewOverlay").getDeclaredField("view")
  f.isAccessible=true;return f.get(null) as? View
 }
 private fun windows():Int {
  val global=Class.forName("android.view.WindowManagerGlobal").getMethod("getInstance").invoke(null)
  val f=global.javaClass.getDeclaredField("mViews");f.isAccessible=true
  return (f.get(global) as List<*>).count { ((it as? View)?.layoutParams as? WindowManager.LayoutParams)?.title?.toString()==ClockPreviewReceiver.WINDOW_TITLE }
 }
 private fun send(action:String){ClockPreviewReceiver().onReceive(context,Intent(action))}
 @After fun clean(){send(ClockPreviewReceiver.ACTION_CANCEL);Shadows.shadowOf(Looper.getMainLooper()).idle()}
 @Test fun permissionDeniedDoesNotCreateWindowOrActivity(){
  ShadowSettings.setCanDrawOverlays(false);send(ClockPreviewReceiver.ACTION_SHOW)
  Shadows.shadowOf(Looper.getMainLooper()).idle();assertNull(current());assertNull(Shadows.shadowOf(context).nextStartedActivity)
 }
 @Test fun windowUsesNonFocusNonTouchOverlayFlags(){
  ShadowSettings.setCanDrawOverlays(true);send(ClockPreviewReceiver.ACTION_SHOW)
  Shadows.shadowOf(Looper.getMainLooper()).runOneTask()
  val view=requireNotNull(current());val p=view.layoutParams as WindowManager.LayoutParams
  assertEquals(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,p.type)
  for(flag in listOf(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL)) assertTrue(p.flags and flag!=0)
  assertNull(Shadows.shadowOf(context).nextStartedActivity)
 }
 @Test fun showSurvivesImmediateQueueAndThenTimesOut(){
  ShadowSettings.setCanDrawOverlays(true);send(ClockPreviewReceiver.ACTION_SHOW)
  Shadows.shadowOf(Looper.getMainLooper()).idle()
  assertNotNull("SHOW must not remove its own newly created overlay",current())
  Shadows.shadowOf(Looper.getMainLooper()).idleFor(5001,TimeUnit.MILLISECONDS);assertNull(current())
 }
 @Test fun repeatedShowKeepsExactlyOneLivePreviewUntilCancellation(){
  ShadowSettings.setCanDrawOverlays(true)
  repeat(3){send(ClockPreviewReceiver.ACTION_SHOW);Shadows.shadowOf(Looper.getMainLooper()).idle();assertNotNull(current());assertEquals(1,windows())}
  send(ClockPreviewReceiver.ACTION_CANCEL);Shadows.shadowOf(Looper.getMainLooper()).idle();assertNull(current())
 }
 @Test fun cancellationRemovesWindow(){
  ShadowSettings.setCanDrawOverlays(true);send(ClockPreviewReceiver.ACTION_SHOW);Shadows.shadowOf(Looper.getMainLooper()).runOneTask()
  send(ClockPreviewReceiver.ACTION_CANCEL);Shadows.shadowOf(Looper.getMainLooper()).idle();assertNull(current())
 }
 @Test fun manifestRegistersActionsAndOverlayPermission(){
  val p=context.packageManager.getPackageInfo(context.packageName,PackageManager.GET_PERMISSIONS or PackageManager.GET_RECEIVERS)
  assertTrue(p.requestedPermissions!!.contains("android.permission.SYSTEM_ALERT_WINDOW"))
  val r=p.receivers!!.single{it.name.endsWith(".preview.ClockPreviewReceiver")};assertTrue(r.exported);assertEquals("android.permission.STATUS_BAR_SERVICE",r.permission)
 }
}
