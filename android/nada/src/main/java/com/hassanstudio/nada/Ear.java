package com.hassanstudio.nada;
import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.view.*;
import android.speech.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.util.*;
public class Ear extends Service {
 static Ear current;
 static boolean running=false;
 static String status="متوقف";
 static String execute(Context c,String raw){
 if(c.getSystemService(KeyguardManager.class).isDeviceLocked())return "افتح قفل الهاتف";
 Control ctl=Control.active;
 if(ctl!=null)ctl.cancel();
 String alias=c.getSharedPreferences("shortcuts",0).getString(Commands.norm(raw),null);
 if(alias!=null)raw=alias;
 return perform(c,raw);
 }
 static String perform(Context c,String raw){
 if(c.getSystemService(KeyguardManager.class).isDeviceLocked())return "افتح قفل الهاتف";
 Control ctl=Control.active;
 String key=Commands.action(raw);
 if(key.isEmpty()&&ctl!=null){
  android.view.accessibility.AccessibilityNodeInfo root=ctl.getRootInActiveWindow();
  String query=Brain.query(raw,root!=null&&Control.YT.equals(String.valueOf(root.getPackageName())));
  if(!query.isEmpty())key="yt:"+query;
 }
 if(key.startsWith("yt:")||key.equals("ytButton")){
  if(key.equals("ytButton")&&ctl==null)return "فعّل خدمة ندا في إمكانية الوصول";
  Intent yt=key.startsWith("yt:")?new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://www.youtube.com/results").buildUpon().appendQueryParameter("search_query",key.substring(3)).build()).setPackage(Control.YT):c.getPackageManager().getLaunchIntentForPackage(Control.YT);
  if(yt==null)return "لم أجد يوتيوب";
  try{c.startActivity(yt.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}
  catch(Exception e){return "تعذّر فتح يوتيوب";}
  if(key.equals("ytButton"))ctl.timer.postDelayed(()->ctl.whenReady(18),250);
  return "فتح بحث يوتيوب";
 }
 if(key.equals("louder")||key.equals("quieter")){
  android.media.AudioManager audio=c.getSystemService(android.media.AudioManager.class);
  try{audio.adjustStreamVolume(android.media.AudioManager.STREAM_MUSIC,key.equals("louder")?1:-1,1);return "تم تعديل صوت الوسائط";}catch(Exception ex){return "تعذّر تغيير الصوت";}
 }
 if(!key.isEmpty())return ctl==null?"فعّل ندا من إمكانية الوصول ثم التطبيقات المثبتة":ctl.run(key,raw);
 String a=Commands.target(raw);
 if(a.isEmpty())return "ما فهمت «"+raw+"»";
 PackageManager pm=c.getPackageManager();Intent i=null;
 String pkg=Commands.pkg(a);
 if(!pkg.isEmpty())i=pm.getLaunchIntentForPackage(pkg);
 else if(a.equals("اعدادات"))i=new Intent(android.provider.Settings.ACTION_SETTINGS);
 else if(a.equals("حاسبه")||a.equals("حاسبة"))i=Intent.makeMainSelectorActivity(Intent.ACTION_MAIN,Intent.CATEGORY_APP_CALCULATOR);
 if(i==null){
 for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
 if(Commands.norm(r.loadLabel(pm).toString()).replace(" ","").replaceFirst("^ال","").equals(a)){
 if(i!=null)return "أكثر من تطبيق بنفس الاسم";
 i=Intent.makeMainActivity(new ComponentName(r.activityInfo.packageName,r.activityInfo.name));
 }}}
 if(i==null)return "ما لقيت التطبيق: "+a;
 try{c.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));return "طلبت فتح "+a;}catch(Exception ex){return "تعذّر الفتح: "+a;}
 }
 Handler h=new Handler(Looper.getMainLooper());WindowManager wm;Orb bubble;SpeechRecognizer sr;boolean wake;String lang;int errors;volatile int generation;
 public IBinder onBind(Intent i){return null;}
 void show(String m){status=m;Toast.makeText(this,m,Toast.LENGTH_SHORT).show();}
 boolean follow,filter,activeLoop,systemSpeech;
 String preferred;int languageIndex;
 void fallback(boolean command){
  String[] choices=SpeechPlan.languages(preferred);
  if(++languageIndex>=choices.length){
   if(systemSpeech){fail("لا يتوفر تعرّف عربي. راجع خدمة الإدخال الصوتي في الهاتف");return;}
   systemSpeech=true;languageIndex=0;
   if(wake){wake=false;show("تعذّر التنبيه المحلي. اضغط الفقاعة لاستخدام صوت الهاتف");}
   if(!command){clear();idle();return;}
   show("أستخدم محرّك الهاتف للعربية، قد يحتاج الإنترنت");
  }
  lang=choices[languageIndex];clear();h.postDelayed(()->listen(command),350);
 } CleanMic mic;
 AlertDialog prompt;
 boolean youtube(){
  if(Control.active==null)return false;
  android.view.accessibility.AccessibilityNodeInfo root=Control.active.getRootInActiveWindow();
  return root!=null&&Control.YT.equals(String.valueOf(root.getPackageName()));
 }
 boolean locked(){return getSystemService(KeyguardManager.class).isDeviceLocked();}
 void ask(String title,String msg,String yes,Runnable run){
  if(Vault.prefs(this).getBoolean("auto",false)&&!locked()){run.run();return;}
  clear();int id=generation;
  prompt=new Panels(this).setTitle(title).setMessage(msg).setPositiveButton(yes,(d,i)->{if(id!=generation)return;prompt=null;if(locked()){pauseLoop();return;}run.run();})
  .setNegativeButton("إلغاء",(d,i)->{if(id==generation)next();}).setOnCancelListener(d->{if(id==generation)next();}).create();
  prompt.getWindow().setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
  prompt.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  prompt.show();bubble.setText("إلغاء");
  h.postDelayed(()->{if(id==generation)next();},25000);
 }
 void teach(String said,String option,boolean yt){
  if(option.isEmpty()||option.startsWith("خطأ")){
   show(option.isEmpty()?"ما عرفت قصدك. جرّب صياغة ثانية":option+" من Gemini");next();return;
  }
  ask("هذا قصدك؟","«"+said+"»\n← "+option+"\nراح أتذكرها لهذا السياق على هاتفك.","نعم، نفّذ وتذكّر",()->{
   if(locked()||!Arrays.asList(Brain.actions).contains(option)||yt!=youtube()){show("تغيّرت الشاشة. أعد الطلب");next();return;}
   String result=execute(this,option);
   if(result.startsWith("تم")||result.startsWith("طلبت فتح")||result.startsWith("فتح بحث")){
    getSharedPreferences(yt?"ytMemory":"memory",0).edit().putString(Brain.norm(said),option).apply();
   }
   show(option+" • "+result);next();
  });
 }
 void handle(String said){
  if(locked()){pauseLoop();return;}
  String norm=Commands.norm(said);
  if(norm.matches("كافي|توقف|توقفي|اسكت|وقف الاستماع|توقف عن الاستماع|stop")){pauseLoop();return;}
  if(norm.isEmpty()){next();return;}
  boolean yt=youtube();
  SharedPreferences memory=getSharedPreferences(yt?"ytMemory":"memory",0);
  String saved=memory.getString(Brain.norm(said),null);
  if(!Brain.blocked(said)&&said.length()<=220&&!Commands.norm(said).matches("^(اكتب|اكتبلي|اكتبي|type) .*")){
   String direct=Plan.validate(said,Plan.shortcut(said,yt));
   if(!direct.isEmpty()){new Steps(this,direct,"",false).run();return;}
   if(ModelStore.active(this)&&Plan.compound(said)&&!getSharedPreferences("shortcuts",0).contains(Commands.norm(said))){planLocal(said,yt);return;}
  }
  String result=execute(this,said);
  if(!result.startsWith("ما فهمت")&&!result.startsWith("ما لقيت التطبيق")){show(result);next();return;}
  if(Brain.blocked(said)||said.matches("(?i).*(https?://|@|api.key|sk-|AIza|رمز|كلمه المرور|كلمة المرور|رقم بطاق).*")||norm.length()<3||said.length()>140||said.matches(".*[0-9٠-٩]{4,}.*")){
   show("ما نفّذت الأمر. جرّب صياغة أخرى");next();return;}
  if(saved!=null&&Arrays.asList(Brain.actions).contains(saved)){show(execute(this,saved));next();return;}
  if(ModelStore.active(this)){planLocal(said,yt);return;}
  String local=Brain.predict(said,memory.getAll());
  if(!local.isEmpty()){teach(said,local,yt);return;}
  String key=Vault.read(this);
  if(key.isEmpty()){show("ما فهمت «"+said+"». اربط Gemini من ندا");next();return;}
  ask("أستعين بالذكاء الاصطناعي؟","إرسال «"+said+"» وحالة فتح يوتيوب فقط إلى Google Gemini؟","استفسر",()->{
   clear();int id=generation;bubble.setText("أفكّر");
   h.postDelayed(()->{if(id==generation){show("انتهت مهلة المساعد");next();}},19000);
   new Thread(()->{
    String answer;
    try{answer=Adviser.ask(said,key,yt,Vault.prefs(Ear.this).getBoolean("live",true));}catch(Exception e){answer="خطأ اتصال";}
    String choice=answer;
    h.post(()->{if(id==generation){if(locked())pauseLoop();else teach(said,choice,yt);}});
   },"NadaAdvice").start();
  });
 }
 void planLocal(String said,boolean yt){
  clear();int id=generation;String key=(yt?"yt:":"general:")+Brain.norm(said);
  status="الوكيل المحلي يخطّط…";bubble.setText("أفكّر");
  h.postDelayed(()->{if(id==generation){show("انتهت مهلة الوكيل");next();}},105000);
  ModelStore.pool.execute(()->{
   if(id!=generation)return;
   try{
    String cached=Experience.get(this).lookup(key);
    String input=(yt?"YouTube visible. ":"")+"User: "+said;
    String answer=cached!=null?cached:LocalEngine.infer(ModelStore.file(this),getCacheDir(),Plan.rules(),input);
    String plan=Plan.validate(said,answer);
    h.post(()->{
     if(id!=generation)return;
     if(locked()||!ModelStore.active(this)||yt!=youtube()){show("تغيرت الشاشة أو توقف الوكيل");next();return;}
     if(plan.isEmpty()){show("لم أجد خطة مدعومة. لم أرسل طلبك للخارج.");next();return;}
     Runnable go=()->{if(!locked()&&yt==youtube()&&ModelStore.active(this))new Steps(this,plan,key,cached==null).run();else next();};
     if(cached!=null&&Vault.prefs(this).getBoolean("auto",false))go.run();else ask("خطة ندا على الهاتف",Plan.describe(plan),"تنفيذ",go);
    });
   }catch(Throwable ex){
    h.post(()->{if(id==generation){show("تعذر تشغيل النموذج المحلي: "+ex.getClass().getSimpleName());next();}});
   }
  });
 }
 void pauseLoop(){activeLoop=false;clear();idle();if(wake&&!locked())h.postDelayed(()->listen(false),600);}
 void clear(){generation++;if(prompt!=null){prompt.dismiss();prompt=null;}if(mic!=null){mic.close();mic=null;}h.removeCallbacksAndMessages(null);if(sr!=null){sr.destroy();sr=null;}}
 public int onStartCommand(Intent in,int flags,int id){
 clear();activeLoop=false;follow=in.getBooleanExtra("follow",false);filter=in.getBooleanExtra("filter",false);wake=in.getBooleanExtra("wake",false);preferred=lang=in.getStringExtra("lang");languageIndex=0;systemSpeech=!(wake||follow)||!SpeechRecognizer.isOnDeviceRecognitionAvailable(this);errors=0;
 NotificationManager nm=getSystemService(NotificationManager.class);
 nm.createNotificationChannel(new NotificationChannel("ear","الميكروفون",NotificationManager.IMPORTANCE_LOW));
 if("stop".equals(in.getAction())){stopSelf();return START_NOT_STICKY;}
 PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,Ear.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
 startForeground(5,new Notification.Builder(this,"ear").setSmallIcon(R.drawable.mic).setContentTitle("ندا").setContentText("اضغط هنا لإيقاف الفقاعة والميكروفون").setContentIntent(stop).setOngoing(true).build());
 if(!android.provider.Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
 if(Control.active==null){stopSelf();return START_NOT_STICKY;}if(bubble==null)attach();running=true;current=this;
 if(wake&&!SpeechRecognizer.isOnDeviceRecognitionAvailable(this)){wake=false;show("التنبيه المحلي غير متاح. استخدم الضغط");}
 if(wake)listen(false);else idle();
 return START_NOT_STICKY;
 }
 void attach(){
 wm=getSystemService(WindowManager.class);bubble=new Orb(this);
 int size=(int)(66*getResources().getDisplayMetrics().density);
 WindowManager.LayoutParams p=new WindowManager.LayoutParams(size,size,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,android.graphics.PixelFormat.TRANSLUCENT);
 p.gravity=Gravity.LEFT|Gravity.TOP;p.x=32;p.y=450;
 bubble.setOnClickListener(v->{errors=0;if(activeLoop||prompt!=null||"أفكّر".contentEquals(bubble.getText())){pauseLoop();return;}listen(true);});
 bubble.setOnTouchListener(new View.OnTouchListener(){
 float x,y;int ox,oy;boolean drag;
 public boolean onTouch(View v,MotionEvent e){
 float dx=e.getRawX()-x,dy=e.getRawY()-y;
 switch(e.getActionMasked()){
 case MotionEvent.ACTION_DOWN:x=e.getRawX();y=e.getRawY();ox=p.x;oy=p.y;drag=false;break;
 case MotionEvent.ACTION_MOVE:if(Math.hypot(dx,dy)>20)drag=true;if(drag){p.x=ox+(int)dx;p.y=oy+(int)dy;wm.updateViewLayout(v,p);}break;
 case MotionEvent.ACTION_UP:if(!drag){if(e.getEventTime()-e.getDownTime()>700)stopSelf();else v.performClick();}break;
 }return true;}});
 wm.addView(bubble,p);
 }
 void idle(){bubble.setText("تكلّم");status="الفقاعة جاهزة";}
 void next(){clear();if(activeLoop&&!locked()){bubble.setText("متابعة");h.postDelayed(()->listen(true),450);return;}activeLoop=false;idle();if(wake&&!locked())h.postDelayed(()->listen(false),450);}
 void fail(String msg){clear();activeLoop=false;wake=false;idle();show(msg);}
 void listen(boolean command){
 clear();if(Control.active==null){stopSelf();return;}if(locked()){activeLoop=false;idle();return;}
 boolean available=SpeechRecognizer.isOnDeviceRecognitionAvailable(this);
 if(command&&follow)activeLoop=true;

 final int token=generation;
 try{
 sr=!systemSpeech?SpeechRecognizer.createOnDeviceSpeechRecognizer(this):SpeechRecognizer.createSpeechRecognizer(this);
 sr.setRecognitionListener(new RecognitionListener(){
 public void onReadyForSpeech(Bundle b){if(token==generation)bubble.setText(command?"أسمعك":"يا مساعد");}
 public void onBeginningOfSpeech(){}public void onRmsChanged(float f){if(token==generation)bubble.amplitude(f);}public void onBufferReceived(byte[] b){}public void onEndOfSpeech(){}public void onPartialResults(Bundle b){}public void onEvent(int e,Bundle b){}
 public void onError(int e){
 if(token!=generation)return;
 if(mic!=null&&(e==3||e==5||e==8||e==4)){filter=false;show("تعذّر العزل، رجعت للميكروفون العادي");clear();h.postDelayed(()->listen(command),500);return;}
 if(e==6||e==7){if(command&&!activeLoop)show("ما سمعت أمراً");next();return;}
 if(e==12||e==13){fallback(command);return;}
 if((wake||activeLoop)&&++errors<3){clear();h.postDelayed(()->listen(command),1800);return;}
 fail("توقّف التعرّف الصوتي، رمز "+e+"، اضغط للمحاولة");
 }
 public void onResults(Bundle b){
 if(token!=generation)return;
 errors=0;ArrayList<String> list=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
 String t=list==null||list.isEmpty()?"":list.get(0);
 String after=Commands.wake(t);
 if(!command&&after!=null&&follow)activeLoop=true;
 if(!command&&after==null){next();return;}
 if(after!=null&&after.isEmpty()){clear();bubble.setText("أسمعك");h.postDelayed(()->listen(true),180);return;}
 handle(after==null?t:t.replaceFirst("^\\s*يا\\s*مساعد[،,:.\\s]*",""));
 }});
 Intent r=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE,lang).putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,!systemSpeech);
 if(filter){
  CleanMic clean=new CleanMic();
  if(clean.open(r))mic=clean;
  else {filter=false;show("عزل الضوضاء غير متاح، استخدمت الميكروفون العادي");}
 }
 bubble.setText(command?"أسمعك":"يا مساعد");status=command?"أسمعك":"بانتظار يا مساعد";sr.startListening(r);
 h.postDelayed(()->{if(token==generation){if(mic!=null){filter=false;show("تعذّر استقبال الصوت المعزول. رجعت للوضع العادي");}else if(command&&!activeLoop)show("انتهت مهلة الاستماع");next();}},15000);
 }catch(Exception e){fail("تعذّر تشغيل محرّك الصوت");}
 }
 public void onDestroy(){current=null;running=false;ModelStore.pool.execute(()->{try{LocalEngine.unload();}catch(Throwable ignored){}});if(Control.active!=null)Control.active.cancel();clear();if(bubble!=null)wm.removeView(bubble);status="متوقف";super.onDestroy();}
}