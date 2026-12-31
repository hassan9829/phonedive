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
 static String status="متوقف";
 static String execute(Context c,String raw){
 if(c.getSystemService(KeyguardManager.class).isDeviceLocked())return "افتح قفل الهاتف";
 Control ctl=Control.active;
 if(ctl!=null)ctl.cancel();
 String alias=c.getSharedPreferences("shortcuts",0).getString(Commands.norm(raw),null);
 if(alias!=null)raw=alias;
 String key=Commands.action(raw);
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
 if(a.isEmpty())return "ما فهمت «"+raw+"». اربطها بأمر من علّم ندا";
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
 Handler h=new Handler(Looper.getMainLooper());WindowManager wm;Button bubble;SpeechRecognizer sr;boolean wake;String lang;int errors;int generation;
 public IBinder onBind(Intent i){return null;}
 void show(String m){status=m;Toast.makeText(this,m,Toast.LENGTH_SHORT).show();}
 void clear(){generation++;h.removeCallbacksAndMessages(null);if(sr!=null){sr.destroy();sr=null;}}
 public int onStartCommand(Intent in,int flags,int id){
 clear();wake=in.getBooleanExtra("wake",false);lang=in.getStringExtra("lang");errors=0;
 NotificationManager nm=getSystemService(NotificationManager.class);
 nm.createNotificationChannel(new NotificationChannel("ear","الميكروفون",NotificationManager.IMPORTANCE_LOW));
 if("stop".equals(in.getAction())){stopSelf();return START_NOT_STICKY;}
 PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,Ear.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
 startForeground(5,new Notification.Builder(this,"ear").setSmallIcon(R.drawable.mic).setContentTitle("ندا").setContentText("اضغط هنا لإيقاف الفقاعة والميكروفون").setContentIntent(stop).setOngoing(true).build());
 if(!android.provider.Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
 if(bubble==null)attach();
 if(wake&&!SpeechRecognizer.isOnDeviceRecognitionAvailable(this)){wake=false;show("التنبيه المحلي غير متاح. استخدم الضغط");}
 if(wake)listen(false);else idle();
 return START_NOT_STICKY;
 }
 void attach(){
 wm=getSystemService(WindowManager.class);bubble=new Button(this);bubble.setTextColor(-1);bubble.setTextSize(14);bubble.setPadding(0,0,0,0);
 GradientDrawable bg=new GradientDrawable();bg.setColor(0xff096e64);bg.setCornerRadius(120);bubble.setBackground(bg);
 int size=(int)(76*getResources().getDisplayMetrics().density);
 WindowManager.LayoutParams p=new WindowManager.LayoutParams(size,size*2/3,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,android.graphics.PixelFormat.TRANSLUCENT);
 p.gravity=Gravity.LEFT|Gravity.TOP;p.x=32;p.y=450;
 bubble.setOnClickListener(v->{errors=0;listen(true);});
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
 void next(){clear();idle();if(wake)h.postDelayed(()->listen(false),450);}
 void fail(String msg){clear();wake=false;idle();show(msg);}
 void listen(boolean command){
 clear();final int token=generation;
 try{
 sr=wake?SpeechRecognizer.createOnDeviceSpeechRecognizer(this):SpeechRecognizer.createSpeechRecognizer(this);
 sr.setRecognitionListener(new RecognitionListener(){
 public void onReadyForSpeech(Bundle b){if(token==generation)bubble.setText(command?"أسمعك":"يا مساعد");}
 public void onBeginningOfSpeech(){}public void onRmsChanged(float f){}public void onBufferReceived(byte[] b){}public void onEndOfSpeech(){}public void onPartialResults(Bundle b){}public void onEvent(int e,Bundle b){}
 public void onError(int e){
 if(token!=generation)return;
 if(e==6||e==7){if(command)show("ما سمعت أمراً");next();return;}
 if(e==12||e==13){fail("اللغة غير متاحة. جرّب العربية السعودية أو نزّل حزمة الصوت");return;}
 if(wake&&++errors<3){clear();h.postDelayed(()->listen(false),1800);return;}
 fail("توقّف التعرّف الصوتي، رمز "+e+"، اضغط للمحاولة");
 }
 public void onResults(Bundle b){
 if(token!=generation)return;
 errors=0;ArrayList<String> list=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
 String t=list==null||list.isEmpty()?"":list.get(0);
 String after=Commands.wake(t);
 if(!command&&after==null){next();return;}
 if(after!=null&&after.isEmpty()){clear();bubble.setText("أسمعك");h.postDelayed(()->listen(true),180);return;}
 if(!getSystemService(KeyguardManager.class).isDeviceLocked())show(execute(Ear.this,after==null?t:t.replaceFirst("^\\s*يا\\s*مساعد[،,:.\\s]*","")));
 next();
 }});
 Intent r=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE,lang).putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,wake);
 bubble.setText(command?"أسمعك":"يا مساعد");status=command?"أسمعك":"بانتظار يا مساعد";sr.startListening(r);
 h.postDelayed(()->{if(token==generation){if(command)show("انتهت مهلة الاستماع");next();}},15000);
 }catch(Exception e){fail("تعذّر تشغيل محرّك الصوت");}
 }
 public void onDestroy(){if(Control.active!=null)Control.active.cancel();clear();if(bubble!=null)wm.removeView(bubble);status="متوقف";super.onDestroy();}
}