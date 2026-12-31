package com.hassanstudio.nada;
import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.*;
import android.os.*;
import android.app.KeyguardManager;
import android.widget.Toast;
import java.util.*;

public class Control extends AccessibilityService {
 static Control active;
 static final String YT="com.google.android.youtube";
 final Handler timer=new Handler(Looper.getMainLooper());
 public void onServiceConnected(){active=this;}
 public void onAccessibilityEvent(AccessibilityEvent e){}
 public void onInterrupt(){cancel();}
 public void onDestroy(){cancel();if(active==this)active=null;super.onDestroy();}
 void cancel(){timer.removeCallbacksAndMessages(null);}
 boolean locked(){return getSystemService(KeyguardManager.class).isDeviceLocked();}
 void whenReady(int remaining){
  if(locked()||active!=this)return;
  AccessibilityNodeInfo root=getRootInActiveWindow();
  if(root!=null&&YT.contentEquals(String.valueOf(root.getPackageName()))&&click(nodes(root),"search"))return;
  if(remaining>0)timer.postDelayed(()->whenReady(remaining-1),250);
  else Toast.makeText(this,"ما لكيت زر البحث. جرّب ابحث في يوتيوب عن بغداد",Toast.LENGTH_LONG).show();
 }
 static List<AccessibilityNodeInfo> nodes(AccessibilityNodeInfo root){
  ArrayList<AccessibilityNodeInfo> a=new ArrayList<>();a.add(root);
  for(int i=0;i<a.size()&&a.size()<450;i++){
   AccessibilityNodeInfo n=a.get(i);
   if(n.isPassword())continue;
   for(int k=0;k<n.getChildCount()&&a.size()<450;k++){
    AccessibilityNodeInfo child=n.getChild(k);
    if(child!=null&&child.isVisibleToUser()&&!child.isPassword())a.add(child);
   }
  }return a;
 }
 static String label(CharSequence v){return v==null?"":Commands.norm(v.toString());}
 static boolean matches(String key,String s){
  switch(key){
   case "search":return s.matches("بحث|البحث|بحث في يوتيوب|البحث في يوتيوب|بحث في youtube|البحث في youtube|search|search youtube|search button|زر البحث");
   case "subscriptions":return s.matches("الاشتراكات|اشتراكات|subscriptions");
   case "library":return s.matches("المكتبه|المكتبة|library");
   case "shorts":return s.matches("shorts|فيديوهات shorts|شورتس");
   case "fullscreen":return s.matches("full screen|fullscreen|enter fullscreen|ملء الشاشة|تكبير الشاشة|ملء الشاشه");
   case "pause":return s.matches("pause|ايقاف مؤقت|ايقاف الفيديو مؤقتا");
   case "play":return s.matches("play|تشغيل|استئناف");
   case "skip":return s.matches("skip ad|skip ads|تخطي الاعلان|تخطي الاعلانات");
  }return false;
 }
 static boolean click(List<AccessibilityNodeInfo> all,String key){
  for(AccessibilityNodeInfo n:all){
   if(!n.isEnabled()||n.isEditable())continue;
   String id=String.valueOf(n.getViewIdResourceName());
   if(!(key.equals("search")&&id.matches(".+:id/(menu_item_search|search_button|action_search|search_menu|search_icon)"))&&
     !matches(key,label(n.getContentDescription()))&&!matches(key,label(n.getText())))continue;
   AccessibilityNodeInfo button=n;
   for(int i=0;i<3&&button!=null;i++,button=button.getParent()){
    if(button.isClickable()&&button.isEnabled()&&button.isVisibleToUser())
      return button.performAction(AccessibilityNodeInfo.ACTION_CLICK);
   }
  }return false;
 }
 String run(String key,String raw){
  if(locked())return "افتح قفل الهاتف أولاً";
  int g=0;
  switch(key){
   case "home":g=GLOBAL_ACTION_HOME;break;
   case "back":g=GLOBAL_ACTION_BACK;break;
   case "recent":g=GLOBAL_ACTION_RECENTS;break;
   case "notifications":g=GLOBAL_ACTION_NOTIFICATIONS;break;
  }
  if(g!=0)return performGlobalAction(g)?"تم":"تعذّر التنقل";
  AccessibilityNodeInfo root=getRootInActiveWindow();
  if(root==null||root.isPassword())return "ما أقدر أقرأ هذه النافذة";
  String pkg=String.valueOf(root.getPackageName());
  List<AccessibilityNodeInfo> all=nodes(root);
  if(key.equals("down")||key.equals("up")){
   int action=key.equals("down")?AccessibilityNodeInfo.ACTION_SCROLL_FORWARD:AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD;
   for(AccessibilityNodeInfo n:all)if(n.isScrollable()&&n.performAction(action))return "تم التمرير";
   return "ما لكيت قائمة قابلة للتمرير";
  }
  if(key.equals("write")||key.equals("submitSearch")){
   for(AccessibilityNodeInfo n:all)if(n.isEditable()&&n.isFocused()&&!n.isPassword()&&n.isEnabled()){
    if(key.equals("submitSearch")){
     if(!pkg.equals(YT)||!String.valueOf(n.getViewIdResourceName()).contains("search"))return "نفّذ البحث يدوياً";
     return n.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.getId())?"تم البحث":"اضغط بحث من لوحة المفاتيح";
    }
    String value=raw.trim().replaceFirst("(?iu)^.*?(?:[اأإ]كتب لي|[اأإ]كتبلي|[اأإ]كتبي?|type)\\s+","").trim();
    if(value.isEmpty()||value.equals(raw.trim()))return "قل اكتب ثم النص";
    if(!n.isShowingHintText()&&n.getText()!=null&&n.getText().length()>0)return "الحقل فيه نص. فرّغه أولاً";
    Bundle data=new Bundle();data.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,value);
    return n.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,data)?"كتبت النص بدون إرسال":"تعذّرت الكتابة";
   }return "حدد حقل كتابة فارغاً أولاً";
  }
  if(!key.equals("search")&&!pkg.equals(YT))return "هذا الأمر مخصص ليوتيوب";
  return click(all,key)?"تم الضغط":"الزر غير ظاهر أو التطبيق لا يتيح التحكم به";
 }
}