package com.example.shortsblocker
import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Rect
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
class ShortsAccessibilityService : AccessibilityService() {
 private val overlays=mutableListOf<View>()
 private var lastSignature=""
 override fun onAccessibilityEvent(event: AccessibilityEvent?) {
  if(event==null) return
  if(event.packageName?.toString()!=YOUTUBE_PACKAGE){ clearOverlays(); return }
  if(event.eventType !in setOf(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED,AccessibilityEvent.TYPE_VIEW_SCROLLED)) return
  val root=rootInActiveWindow ?: return
  val (sw,sh)=screenSize()
  val rects=mutableListOf<Rect>()
  scan(root,rects,sw,sh)
  val merged=deduplicate(rects)
  val signature=merged.joinToString("|") { "${it.left},${it.top},${it.right},${it.bottom}" }
  if(signature!=lastSignature){ lastSignature=signature; showOverlays(merged) }
 }
 private fun scan(node:AccessibilityNodeInfo?,out:MutableList<Rect>,sw:Int,sh:Int){
  if(node==null)return
  val label=(node.text?.toString() ?: "")+" "+(node.contentDescription?.toString() ?: "")
  if(isShortsLabel(label)){ val target=chooseContainer(node,sw,sh); if(target!=null && target.width()>28 && target.height()>18) out.add(target) }
  for(i in 0 until node.childCount) scan(node.getChild(i),out,sw,sh)
 }
 private fun isShortsLabel(raw:String):Boolean {
  val s=raw.trim().lowercase()
  return s=="shorts" || s=="쇼츠" || s.contains("shorts shelf") || s.contains("쇼츠 동영상")
 }
 private fun chooseContainer(node:AccessibilityNodeInfo,sw:Int,sh:Int):Rect?{
  var current:AccessibilityNodeInfo?=node
  var best:Rect?=null
  repeat(4){
   val n=current ?: return@repeat
   val r=Rect(); n.getBoundsInScreen(r)
   val w=r.width(); val h=r.height()
   val plausible=r.left>=0 && r.top>=0 && r.right<=sw+20 && r.bottom<=sh+80 && w>=35 && h>=20 && h<=(sh*0.72)
   if(plausible && (best==null || w.toLong()*h < best!!.width().toLong()*best!!.height())) best=Rect(r)
   current=n.parent
  }
  return best
 }
 private fun deduplicate(input:List<Rect>):List<Rect>{
  val result=mutableListOf<Rect>()
  for(r in input.sortedBy { it.width().toLong()*it.height() }){
   if(result.none { Rect.intersects(it,r) && containsMostly(it,r) }) result.add(Rect(r))
  }
  return result
 }
 private fun containsMostly(a:Rect,b:Rect):Boolean{
  val intersection=Rect()
  if(!intersection.setIntersect(a,b)) return false
  val areaB=b.width().toLong()*b.height()
  val areaI=intersection.width().toLong()*intersection.height()
  return areaB>0 && areaI*100/areaB>=85
 }
 private fun showOverlays(rects:List<Rect>){
  clearOverlays()
  val wm=getSystemService(WINDOW_SERVICE) as WindowManager
  for(r in rects){
   val cover=View(this).apply { setBackgroundColor(Color.BLACK) }
   val params=WindowManager.LayoutParams(r.width(),r.height(),WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.OPAQUE).apply {
     gravity=Gravity.TOP or Gravity.START; x=r.left; y=r.top
    }
   try { wm.addView(cover,params); overlays.add(cover) } catch(_:Exception){}
  }
 }
 private fun clearOverlays(){
  val wm=getSystemService(WINDOW_SERVICE) as WindowManager
  overlays.forEach { try { wm.removeView(it) } catch(_:Exception){} }
  overlays.clear(); lastSignature=""
 }
 private fun screenSize():Pair<Int,Int>{
  val metrics=DisplayMetrics()
  @Suppress("DEPRECATION") windowManager.defaultDisplay.getRealMetrics(metrics)
  return metrics.widthPixels to metrics.heightPixels
 }
 override fun onInterrupt(){ clearOverlays() }
 override fun onDestroy(){ clearOverlays(); super.onDestroy() }
 companion object { private const val YOUTUBE_PACKAGE="com.google.android.youtube" }
}