package com.hassanstudio.nada;
import android.view.accessibility.*;
import android.content.*;
import android.net.Uri;
import java.util.*;
final class Steps {
 final Ear ear;final int token;final String plan,key;final boolean remember;
 int step=0;
 Steps(Ear ear,String plan,String key,boolean remember){
  this.ear=ear;this.plan=plan;this.key=key;this.remember=remember;ear.clear();token=ear.generation;
 }
 boolean valid(){
  if(ear.generation!=token)return false;
  if(ear.locked()||Control.active==null){ear.pauseLoop();return false;}
  return true;
 }
 void finish(String message,boolean success){
  if(!valid())return;
  if(success&&remember&&!plan.contains(":")){
   Context ctx=ear.getApplicationContext();
   ModelStore.pool.execute(()->{
    try{Experience.Item it=new Experience.Item();it.phrase=key;it.plan=plan;it.lastUsed=System.currentTimeMillis();
     Experience.History db=Experience.get(ctx);db.save(it);db.trim();
    }catch(Exception ignored){}
   });
  }
  ear.show(message);ear.next();
 }
 void run(){
  if(!valid())return;
  ear.bubble.setText("أفكّر");
  if(plan.contains(":")){
   try{
    ear.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.youtube.com/results").buildUpon().appendQueryParameter("search_query",plan.substring(2)).build()).setPackage(Control.YT).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    ear.h.postDelayed(()->results(18),850);
   }catch(Exception e){finish("تعذر فتح يوتيوب",false);}
   return;
  }
  advance();
 }
 void advance(){
  if(!valid())return;
  String[] ids=plan.split(",");
  if(step>=ids.length){finish("أنجزت الخطوات",true);return;}
  String action=Brain.safe(ids[step++]);
  Ear.status=step+" / "+ids.length+" • "+action;
  String target=Commands.target(action);
  String pkg=Commands.pkg(target);
  if(ids[step-1].equals("30"))pkg=Control.YT;
  String result=Ear.perform(ear,action);
  if(!result.startsWith("تم")&&!result.startsWith("فتح بحث")&&!result.startsWith("طلبت فتح")){finish(result,false);return;}
  if(!pkg.isEmpty())awaitPackage(pkg,20);else ear.h.postDelayed(this::advance,480);
 }
 void awaitPackage(String pkg,int tries){
  if(!valid())return;
  AccessibilityNodeInfo root=Control.active.getRootInActiveWindow();
  if(root!=null&&pkg.equals(String.valueOf(root.getPackageName()))){ear.h.postDelayed(this::advance,500);return;}
  if(tries==0){finish("لم أتمكن من تأكيد فتح التطبيق. توقفت.",false);return;}
  ear.h.postDelayed(()->awaitPackage(pkg,tries-1),250);
 }
 void results(int remaining){
  if(!valid())return;
  AccessibilityNodeInfo root=Control.active.getRootInActiveWindow();
  if(root!=null&&Control.YT.equals(String.valueOf(root.getPackageName()))){
   if(plan.startsWith("Y:")){finish("فتحت بحث يوتيوب",true);return;}
   List<AccessibilityNodeInfo> all=Control.nodes(root);
   String term=Commands.norm(plan.substring(2));
   boolean matched=false;
   for(AccessibilityNodeInfo n:all){
    String id=String.valueOf(n.getViewIdResourceName());
    if((n.isEditable()||id.contains("search")||Control.label(n.getText()).equals(term))&&
       (Control.label(n.getText()).equals(term)||Control.label(n.getContentDescription()).equals(term)))matched=true;
   }
   if(matched)for(AccessibilityNodeInfo n:all){
    String desc=Control.label(n.getContentDescription())+" "+Control.label(n.getText());
    if(n.isClickable()&&n.isEnabled()&&!n.isEditable()&&n.isVisibleToUser()&&desc.matches(".*(?:مشاهد|views|دقيق|minutes|ثوان|seconds).*")&&
       !desc.matches(".*(?:اعلان|ممول|برعاي|sponsored|promoted|اشتراك|shorts|channel|purchase|اشترك|شراء).*")&&
       n.performAction(AccessibilityNodeInfo.ACTION_CLICK)){
     ear.h.postDelayed(()->verifyVideo(10),700);return;
    }
   }
  }
  if(remaining>0)ear.h.postDelayed(()->results(remaining-1),400);
  else finish("تعذّر تحديد النتيجة بأمان. اختر الفيديو بنفسك.",false);
 }
 void verifyVideo(int n){
  if(!valid())return;
  AccessibilityNodeInfo root=Control.active.getRootInActiveWindow();
  if(root!=null&&Control.YT.equals(String.valueOf(root.getPackageName())))for(AccessibilityNodeInfo item:Control.nodes(root)){
   if(Control.matches("pause",Control.label(item.getContentDescription()))){finish("بدأ التشغيل",true);return;}
  }
  if(n==0)finish("اخترت النتيجة ولم أتمكن من تأكيد التشغيل",false);
  else ear.h.postDelayed(()->verifyVideo(n-1),350);
 }
}