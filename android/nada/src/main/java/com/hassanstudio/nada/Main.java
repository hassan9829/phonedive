package com.hassanstudio.nada;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.provider.Settings;
import android.graphics.drawable.GradientDrawable;
public class Main extends Activity {
 int dp(int a){return Math.round(a*getResources().getDisplayMetrics().density);}
 LinearLayout box; Switch wake,follow,filter; TextView state; Spinner language;
 final int ink=0xff17244b,blue=0xff404fc3,muted=0xff495978;
 LinearLayout home,settings,page;ScrollView scroll;Button run,ai;TextView title,controlState;
 GradientDrawable shape(int c,int radius){GradientDrawable bg=new GradientDrawable();bg.setCornerRadius(dp(radius));bg.setColor(c);return bg;}
 LinearLayout column(LinearLayout parent){
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);parent.addView(l,-1,-2);return l;
 }
 void card(){
  box=column(page);box.setBackground(shape(0xeaffffff,24));box.setPadding(dp(16),dp(8),dp(16),dp(16));
  ((LinearLayout.LayoutParams)box.getLayoutParams()).topMargin=dp(14);
 }
 TextView label(String s,int size){
  TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(size>=19?ink:muted);
  if(size>=19)v.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
  v.setPadding(0,dp(6),0,dp(5));box.addView(v,-1,-2);return v;
 }
 Button btn(String s,int color,Runnable r){
  Button b=new Button(this);b.setText(s);b.setTextSize(16);b.setAllCaps(false);b.setStateListAnimator(null);b.setElevation(0);b.setTranslationZ(0);b.setTextColor(color==0?blue:-1);
  b.setBackground(shape(color==0?0xffedf0ff:color,18));b.setOnClickListener(v->r.run());
  LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2);l.topMargin=dp(9);b.setMinHeight(dp(52));box.addView(b,l);return b;
 }
 class Wave extends View{
  android.graphics.Paint paint=new android.graphics.Paint(1);
  Wave(){super(Main.this);setContentDescription("تشغيل أو إيقاف ندا");setOnClickListener(v->primary());}
  protected void onDraw(android.graphics.Canvas c){
   float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)*.70f;
   paint.setShader(null);paint.setStyle(android.graphics.Paint.Style.FILL);
   paint.setColor(0x124349d7);c.drawCircle(x,y,r*1.39f,paint);paint.setColor(0x224349d7);c.drawCircle(x,y,r*1.19f,paint);
   paint.setShader(new android.graphics.LinearGradient(x-r,y-r,x+r,y+r,new int[]{0xff14c2ba,0xff4466e3,0xff783adc},null,android.graphics.Shader.TileMode.CLAMP));
   c.drawCircle(x,y,r,paint);paint.setShader(null);paint.setColor(-1);paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);paint.setStrokeWidth(r*.089f);
   float[] bars={.10f,.29f,.19f,.48f,.32f,.21f,.08f};
   for(int i=0;i<bars.length;i++){float z=x+(i-3)*r*.17f,h=r*bars[i]*(Ear.running?(.8f+.25f*(float)Math.sin(i+android.os.SystemClock.uptimeMillis()/170.0)) :1f);c.drawLine(z,y-h,z,y+h,paint);}
   if(Ear.running)postInvalidateDelayed(48);
  }
 }
 Wave wave;
 void primary(){if(needed()>=0){checkGate();return;}if(Ear.running){stopService(new Intent(this,Ear.class));}else start();state.postDelayed(this::refresh,450);}
 void display(boolean prefs){if(current>=0)return;home.setVisibility(prefs?8:0);settings.setVisibility(prefs?0:8);scroll.scrollTo(0,0);refresh();}
 public void onBackPressed(){if(settings.getVisibility()==0)display(false);else super.onBackPressed();}
 void refresh(){
  title.setText(Ear.running?"ندا وياك":"شنو تحب أسوّي؟");
  state.setText(Ear.running?Ear.status:"اضغط لتشغيل الفقاعة الصوتية");
  run.setText(Ear.running?"إيقاف الميكروفون والفقاعة":"ابدأ التحكم الصوتي");
  run.setBackground(shape(Ear.running?0xff943b58:blue,20));
  ai.setText(Vault.prefs(this).contains("data")?(Vault.prefs(this).getBoolean("live",true)?"Gemini 4 Live":"Gemini 3.8 Flash")+"  •  المفتاح محفوظ":"ربط Gemini  ✦");
  controlState.setText(Control.active==null?"تفعيل التحكم داخل التطبيقات":"التحكم مفعّل  •  إدارة الصلاحية");
  wave.invalidate();
 }
 LinearLayout gate;TextView stepTitle,stepInfo,progress;Button grant;int current=-2;boolean chaining;
 int needed(){
  if(Control.active==null)return 0;
  if(!Settings.canDrawOverlays(this))return 1;
  if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=0)return 2;
  if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=0)return 3;
  return -1;
 }
 void darkIcons(){
  android.view.WindowInsetsController c=getWindow().getInsetsController();
  int flags=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
  if(c!=null)c.setSystemBarsAppearance(flags,flags);
 }
 void checkGate(){
  int step=needed();if(step==current)return;
  int previous=current;current=step;
  if(step<0){gate.setVisibility(8);chaining=false;display(false);return;}
  if(Ear.running)stopService(new Intent(this,Ear.class));
  home.setVisibility(8);settings.setVisibility(8);gate.setVisibility(0);scroll.scrollTo(0,0);
  progress.setText("الخطوة "+(step+1)+" من "+(Build.VERSION.SDK_INT>=33?4:3));
  stepTitle.setText(new String[]{"التحكم داخل التطبيقات","الظهور فوق التطبيقات","الوصول للميكروفون","إشعار الاستماع"}[step]);
  stepInfo.setText(new String[]{"افتح التطبيقات المثبّتة في إمكانية الوصول، اختر «ندا المحلي — التحكم الصوتي» وفعّل الخدمة ثم ارجع. تتيح قراءة عناصر الشاشة والضغط والكتابة نيابة عنك.","اختر ندا المحلي من القائمة واسمح له بعرض الفقاعة فوق التطبيقات، ثم ارجع هنا.","اختر السماح أثناء استخدام التطبيق لتشغيل الأوامر الصوتية. تستطيع إيقاف الاستماع من الفقاعة.","اسمح بإظهار إشعار ندا حتى تقدر توقف الاستماع في أي وقت."}[step]);
  grant.setText(new String[]{"فتح إمكانية الوصول","السماح بالظهور","طلب الميكروفون","السماح بالإشعارات"}[step]);
  if(chaining&&previous>=0&&step>previous)grant.postDelayed(()->{if(current==step&&hasWindowFocus())requestStep();},450);
 }
 void requestStep(){
  int step=needed();if(step!=current||step<0){checkGate();return;}chaining=true;
  try{
   if(step==0){access();return;}
   if(step==1){startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,android.net.Uri.parse("package:"+getPackageName())));return;}
   String perm=step==2?android.Manifest.permission.RECORD_AUDIO:android.Manifest.permission.POST_NOTIFICATIONS;
   if(getPreferences(0).getBoolean("asked"+step,false)&&!shouldShowRequestPermissionRationale(perm)){details();return;}
   getPreferences(0).edit().putBoolean("asked"+step,true).apply();requestPermissions(new String[]{perm},42);
  }catch(Exception e){details();}
 }
 void details(){startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+getPackageName())));}
 protected void onCreate(Bundle b){super.onCreate(b);
  getSharedPreferences("advisor",0).edit().remove("key").apply();
  scroll=new ScrollView(this);scroll.setFillViewport(true);
  scroll.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xffccf6f6,0xffeef2ff,0xffeae2ff,0xfff9fbff}));
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setLayoutDirection(1);
  root.setPadding(dp(20),dp(45),dp(20),dp(48));scroll.addView(root);setContentView(scroll);darkIcons();root.setClipToPadding(false);root.setClipChildren(false);scroll.setClipToPadding(false);
  home=column(root);settings=column(root);gate=column(root);gate.setVisibility(8);box=page=gate;
  label("إعداد ندا المحلي",30);label("نجهّز الأذونات بالتسلسل. تقدر ترجع لهنا بعد كل خطوة.",16);
  card();progress=label("",15);stepTitle=label("",21);stepInfo=label("",16);grant=btn("",blue,this::requestStep);btn("معلومات التطبيق",0,this::details);
  box=page=home;
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);home.addView(row,-1,-2);
  TextView brand=new TextView(this);brand.setText("ندا المحلي");brand.setTextSize(29);brand.setTextColor(ink);brand.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);row.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
  Button gear=new Button(this);gear.setText("الإعدادات");gear.setStateListAnimator(null);gear.setElevation(0);gear.setTextColor(ink);gear.setBackground(shape(0xccffffff,24));gear.setOnClickListener(v->display(true));row.addView(gear,dp(108),dp(48));
  wave=new Wave();home.addView(wave,-1,dp(195));
  title=label("",26);title.setGravity(Gravity.CENTER);state=label("",15);state.setGravity(Gravity.CENTER);
  run=btn("",blue,this::primary);agent=btn("الوكيل المحلي",0,this::manager);ai=btn("",0,this::setupAI);
  card();label("جرّب أمراً",19);
  EditText e=new EditText(this);e.setHint("مثلاً، افتح يوتيوب");e.setTextColor(ink);e.setSingleLine();e.setImeOptions(4);box.addView(e,-1,dp(54));
  TextView result=label("",15);result.setVisibility(8);
  Runnable send=()->{String s=e.getText().toString().trim();if(!s.isEmpty()){result.setVisibility(0);if(ModelStore.active(this)){if(Ear.current==null)result.setText("شغّل الفقاعة أولاً لتنفيذ خطة محلية");else {result.setText("تابع التنفيذ من الفقاعة");Ear.current.handle(s);}}else result.setText(Ear.execute(this,s));}};
  e.setOnEditorActionListener((v,i,event)->{if(i==4){send.run();return true;}return false;});
  btn("تنفيذ الأمر المكتوب",0,send);
  controlState=btn("",0,this::access);
  box=page=settings;btn("العودة للرئيسية",0,()->display(false));
  card();label("الصوت والاستماع",21);
  language=new Spinner(this);language.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"العربية العراقية","العربية السعودية","العربية المصرية"}));language.setSelection(getPreferences(0).getInt("lang",0));box.addView(language,-1,dp(52));
  wake=toggle("التنبيه بعبارة «يا مساعد»","wake",false);
  follow=toggle("متابعة الأوامر بعد التحدّث","follow",true);
  filter=toggle("عزل الضوضاء التجريبي","filter",false);
  label("التنبيه محلي. إذا تعذّر التعرّف المحلي تستخدم المتابعة محرّك الهاتف الذي قد يرسل الصوت عبر الإنترنت. قل «كافي» للانتظار أو اضغط مطوّلاً للإيقاف.",14);
  btn("حفظ إعدادات الصوت",blue,()->{persist();if(Ear.running)start();display(false);});
  card();label("التحكم بالشاشة",20);label("تسمح إمكانية الوصول لندا بقراءة عناصر الشاشة والضغط والتمرير والكتابة عند طلبك.",15);
  btn("إعدادات إمكانية الوصول",0,this::access);
  card();label("الذكاء والذاكرة",20);
 Switch auto=toggle("التعلّم التلقائي مع Gemini","autoLearn",false);
 auto.setChecked(Vault.prefs(this).getBoolean("auto",false));
 auto.setOnCheckedChangeListener((v,on)->Vault.prefs(this).edit().putBoolean("auto",on).apply());
 label("عند التفعيل، تُرسل العبارة غير المفهومة وحالة يوتيوب إلى Google تلقائياً أثناء الاستماع، حتى لو التقط كلاماً عابراً. ينفّذ ندا الأوامر المدعومة ويحفظ أمثلتها محلياً. أوقفه للعودة للتأكيد.",14);
 btn("إعدادات Gemini",0,this::setupAI);btn("ذاكرة ندا",0,this::memories);btn("اختصاراتي",0,this::saved);btn("إضافة عبارة",0,()->teach(""));
  card();label("أوامر للتجربة",20);label("وديني على اليوتيوب\nدورلي على سيارات باليوتيوب\nاضغط على زر البحث\nصعد فوگ • ارجع • ارفع الصوت",16);
  label("ندا  0.8",14);checkGate();
 }
 void access(){startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));}
 void persist(){getPreferences(0).edit().putBoolean("wake",wake.isChecked()).putInt("lang",language.getSelectedItemPosition()).putBoolean("follow",follow.isChecked()).putBoolean("filter",filter.isChecked()).apply();}
 Switch toggle(String title,String name,boolean def){
 Switch sw=new Switch(this);sw.setText(title);sw.setTextSize(16);sw.setMinHeight(dp(52));sw.setChecked(getPreferences(0).getBoolean(name,def));box.addView(sw);return sw;
 }
 TextView modelState,probe;Button exportModel,download,remove,importModel,tryModel,agent;Switch enabled;
 void manager(){
  LinearLayout old=box;ScrollView shell=new ScrollView(this);box=new LinearLayout(this);box.setLayoutDirection(1);box.setOrientation(1);box.setPadding(dp(20),dp(16),dp(20),dp(16));shell.addView(box);
  label("الوكيل المحلي • 0.9",23);label("Gemma 4 E2B  •  LiteRT-LM",16);
  modelState=label("",16);
  label("بعد التثبيت تُخطّط المهام على الهاتف دون Gemini. التعرّف الصوتي والبحث على الإنترنت خدمتان منفصلتان. اترك ٥٫٦ غيغابايت فارغة مؤقتاً.",14);
  download=btn("",blue,()->{
   if(ModelStore.id(this)>=0){ModelStore.cancel(this);modelRefresh();return;}
   new Panels(this).setTitle("تنزيل ٢٫٤٨ غيغابايت").setMessage("من مستودع LiteRT على Hugging Face. ارجع إلى ندا بعد التنزيل لإتمام التحقق.").setPositiveButton("واي فاي",(d,i)->ModelStore.download(this,true)).setNegativeButton("إلغاء",null).setNeutralButton("أي شبكة",(d,i)->ModelStore.download(this,false)).show();
  });
  importModel=btn("استيراد ملف ‎.litertlm",0,()->startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),97));
  enabled=new Switch(this);enabled.setText("استخدم الوكيل المحلي");enabled.setTextSize(16);enabled.setMinHeight(dp(54));enabled.setChecked(ModelStore.active(this));box.addView(enabled);
  enabled.setOnCheckedChangeListener((v,on)->{
   if(!ModelStore.ready(this))return;
   ModelStore.prefs(this).edit().putBoolean("enabled",on).apply();
   if(!on)ModelStore.pool.execute(()->{try{LocalEngine.unload();}catch(Throwable ignored){}});
   refresh();
  });
  label("معالج النموذج • التلقائي يجرّب GPU ثم CPU",14);
  RadioGroup processors=new RadioGroup(this);processors.setOrientation(0);
  String[] modes={"auto","gpu","cpu"};
  for(String m:modes){
   RadioButton opt=new RadioButton(this);opt.setText(m.equals("auto")?"تلقائي":m.toUpperCase(java.util.Locale.ROOT));
   opt.setTextColor(ink);opt.setId(View.generateViewId());opt.setTag(m);processors.addView(opt,new RadioGroup.LayoutParams(0,dp(52),1));
   if(m.equals(ModelStore.prefs(this).getString("backend","auto")))processors.check(opt.getId());
  }
  box.addView(processors);
  processors.setOnCheckedChangeListener((g,id)->{
   String mode=(String)g.findViewById(id).getTag();
   ModelStore.prefs(this).edit().putString("backend",mode).apply();
   LocalEngine.configure(mode);
   ModelStore.pool.execute(()->{try{LocalEngine.unload();}catch(Exception ignored){}});
   probe.setVisibility(8);
  });
  probe=label(LocalEngine.status(),15);probe.setTextIsSelectable(true);probe.setVisibility(LocalEngine.status().isEmpty()?8:0);
  tryModel=btn("اختبار النموذج دون تنفيذ",blue,()->{
   Button b=tryModel;TextView view=probe;b.setEnabled(false);view.setVisibility(0);view.setText("جارٍ تحميل النموذج واختبار فهم عبارة ودّيني لليوتيوب…");
   ModelStore.pool.execute(()->{
    String note;
    try{String test="وديني لليوتيوب";String answer=LocalEngine.infer(ModelStore.file(this),getCacheDir(),Plan.rules(),test);
     String p=Plan.validate(test,answer);note=p.equals("1")?"نجح الاختبار • فهم فتح يوتيوب":"اشتغل النموذج لكن لم يطابق الأمر المتوقع";}
    catch(Throwable e){note="تعذر تشغيل النموذج • "+e.getClass().getSimpleName();}
    note+="\n"+LocalEngine.status();
    String done=note;runOnUiThread(()->{view.setText(done);b.setEnabled(true);});
   });
  });
  btn("مسح ذاكرة الخطط المحلية",0,()->new Panels(this).setMessage("نسيان خطط الوكيل المحفوظة؟").setPositiveButton("مسح",(d,i)->ModelStore.pool.execute(()->Experience.get(this).clear())).setNegativeButton("إلغاء",null).show());
  exportModel=btn("تصدير نسخة من النموذج",0,()->{
   try{startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/octet-stream").putExtra(Intent.EXTRA_TITLE,ModelStore.FILE),98);}
   catch(ActivityNotFoundException e){Toast.makeText(this,"تعذر فتح مدير الملفات",1).show();}
  });
  label("النسخة تشمل النموذج فقط. اختر التنزيلات وابقَ هنا حتى يكتمل التحقق. للاستعادة اختر استيراد ملف عند عدم وجود نموذج.",14);
  remove=btn("حذف ملف النموذج",0,()->new Panels(this).setMessage("حذف النموذج من الهاتف؟").setPositiveButton("حذف",(d,i)->ModelStore.remove(this)).setNegativeButton("إلغاء",null).show());
  box=old;modelRefresh();new Panels(this).setView(shell).setNegativeButton("إغلاق",null).show();
 }
 protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request==98&&result==RESULT_OK&&data!=null)ModelStore.exportModel(getApplicationContext(),data.getData());
  if(request==97&&result==RESULT_OK&&data!=null&&data.getData()!=null&&!ModelStore.ready(this)&&ModelStore.id(this)<0)ModelStore.install(getApplicationContext(),data.getData(),-1);
 }
 void modelRefresh(){
  String msg=ModelStore.poll(this);boolean ok=ModelStore.ready(this),busy=ModelStore.checking.get(),moving=ModelStore.id(this)>=0;
  agent.setText(ok?(ModelStore.active(this)?"الوكيل المحلي  •  مفعّل":"الوكيل المحلي  •  متوقف"):moving||busy?msg:"تنزيل الوكيل المحلي  •  Gemma 4");
  if(modelState==null)return;
  modelState.setText(msg);enabled.setVisibility(ok?0:8);enabled.setChecked(ModelStore.active(this));
  download.setVisibility(ok||busy?8:0);download.setText(moving?"إلغاء التنزيل":"تنزيل النموذج");
  exportModel.setVisibility(ok&&!busy?0:8);remove.setVisibility(ok&&!busy?0:8);tryModel.setVisibility(ok&&!busy?0:8);importModel.setVisibility(ok||busy||moving?8:0);
 }
 void setupAI(){
  boolean has=Vault.prefs(this).contains("data");
  LinearLayout old=box;box=new LinearLayout(this);box.setOrientation(1);box.setLayoutDirection(1);box.setPadding(dp(20),dp(12),dp(20),dp(14));box.setBackgroundColor(0xfff8faff);
  label("مساعد Gemini",21);
  RadioGroup models=new RadioGroup(this);
  for(String model:new String[]{"Gemini 4 Live","Gemini 3.8 Flash"}){RadioButton item=new RadioButton(this);item.setText(model);item.setTextColor(ink);item.setId(View.generateViewId());item.setMinHeight(dp(46));models.addView(item);}
  models.check(models.getChildAt(Vault.prefs(this).getBoolean("live",true)?0:1).getId());box.addView(models);
  label("يستقبل النموذجان نص الأمر عند الحاجة، دون بث الميكروفون.",14);
  label("في وضع التعلّم التلقائي أو بعد موافقتك يرسل ندا نص العبارة وحالة فتح يوتيوب فقط إلى Google. الحصة المجانية محدودة. اختر مشروعاً بدون فوترة لتجنّب الرسوم.",14);
  btn("الحصول على مفتاح من Google AI Studio ↗",blue,()->{
   try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://aistudio.google.com/api-keys")));}catch(Exception ex){Toast.makeText(this,"تعذر فتح المتصفح",1).show();}
  });
  EditText k=new EditText(this);k.setHint(has?"الصق مفتاحاً لاستبدال المحفوظ":"الصق مفتاح Gemini هنا");k.setInputType(129);k.setTextColor(ink);k.setHintTextColor(muted);k.setSingleLine();k.setLayoutDirection(0);k.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);k.setSaveEnabled(false);box.addView(k,-1,dp(60));
  label(has?"المفتاح محفوظ مشفّراً على هذا الهاتف":"المفتاح يبقى مشفّراً على هذا الهاتف",14);
  ScrollView panel=new ScrollView(this);panel.addView(box);box=old;
  AlertDialog.Builder builder=new Panels(this).setView(panel).setPositiveButton("حفظ",null).setNegativeButton("إغلاق",null);
  if(has)builder.setNeutralButton("إزالة المفتاح",(d,i)->{Vault.prefs(this).edit().clear().apply();refresh();});
  AlertDialog dialog=builder.create();dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);dialog.show();
  dialog.getButton(-1).setOnClickListener(v->{
   String token=k.getText().toString().trim();
   boolean live=models.getCheckedRadioButtonId()==models.getChildAt(0).getId();
   if(token.isEmpty()&&has){Vault.prefs(this).edit().putBoolean("live",live).apply();dialog.dismiss();refresh();return;}
   if(token.length()<20||token.startsWith("sk-")||!token.matches("[A-Za-z0-9._-]+")){k.setError("تحقق من مفتاح Google AI Studio");return;}
   try{Vault.save(this,token);Vault.prefs(this).edit().putBoolean("live",live).apply();k.setText("");dialog.dismiss();refresh();Toast.makeText(this,"تم حفظ المفتاح",1).show();}
   catch(Exception ex){k.setError("تعذر تشفير المفتاح على الجهاز");}
  });
 }
 void memories(){
 java.util.ArrayList<String> labels=new java.util.ArrayList<>(),names=new java.util.ArrayList<>(),keys=new java.util.ArrayList<>();
 for(String name:new String[]{"memory","ytMemory"})for(java.util.Map.Entry<String,?> e:getSharedPreferences(name,0).getAll().entrySet()){
 labels.add((name.equals("ytMemory")?"يوتيوب • ":"عام • ")+e.getKey()+" ← "+e.getValue());names.add(name);keys.add(e.getKey());}
 if(labels.isEmpty()){Toast.makeText(this,"ستظهر هنا العبارات بعد تأكيدها",0).show();return;}
 new Panels(this).setTitle("اختر عبارة لنسيانها").setItems(labels.toArray(new String[0]),(d,i)->new Panels(this).setMessage(labels.get(i)).setPositiveButton("نسيان",(b,k)->getSharedPreferences(names.get(i),0).edit().remove(keys.get(i)).apply()).setNegativeButton("إلغاء",null).show()).setNegativeButton("إغلاق",null).show();
 }
 void saved(){
 String[] keys=getSharedPreferences("shortcuts",0).getAll().keySet().toArray(new String[0]);
 java.util.Arrays.sort(keys);
 if(keys.length==0){Toast.makeText(this,"ما عندك عبارات محفوظة بعد",0).show();return;}
 new Panels(this).setTitle("اختر عبارة لتعديلها أو حذفها").setItems(keys,(d,i)->teach(keys[i])).setNegativeButton("إغلاق",null).show();
 }
 void teach(String old){
 SharedPreferences sp=getSharedPreferences("shortcuts",0);
 LinearLayout form=new LinearLayout(this);form.setOrientation(1);form.setPadding(dp(24),dp(12),dp(24),0);form.setLayoutDirection(1);
 EditText phrase=new EditText(this),command=new EditText(this);
 phrase.setHint("عبارتي، مثلاً وقت المشاهدة");phrase.setText(old);form.addView(phrase);
 command.setHint("الأمر المدعوم، مثلاً افتح يوتيوب");command.setText(sp.getString(old,""));form.addView(command);
 AlertDialog.Builder builder=new Panels(this).setTitle("علّم ندا").setView(form).setPositiveButton("حفظ",null).setNegativeButton("إلغاء",null);
 if(!old.isEmpty())builder.setNeutralButton("حذف",(d,i)->sp.edit().remove(old).apply());
 AlertDialog dialog=builder.create();dialog.show();
 dialog.getButton(-1).setOnClickListener(v->{
 String key=Commands.norm(phrase.getText().toString()),to=command.getText().toString().trim();
 if(key.length()<2||Commands.wake(key)!=null){phrase.setError("اكتب عبارتك بدون يا مساعد");return;}
 if(!key.equals(old)&&sp.contains(key)){phrase.setError("العبارة محفوظة، عدّلها من عباراتي");return;}
 if(Commands.action(to).isEmpty()&&Commands.target(to).isEmpty()){command.setError("اختر أمراً معروفاً مثل افتح يوتيوب أو ارفع الصوت");return;}
 SharedPreferences.Editor editor=sp.edit();if(!old.isEmpty())editor.remove(old);
 editor.putString(key,to).apply();dialog.dismiss();Toast.makeText(this,"تم حفظ العبارة",0).show();
 });
 }
 final Runnable sync=new Runnable(){public void run(){if(!isFinishing()){modelRefresh();checkGate();if(Ear.running!=run.getText().toString().startsWith("إيقاف"))refresh();if(Ear.running)state.setText(Ear.status);state.postDelayed(this,900);}}};
 protected void onResume(){super.onResume();darkIcons();checkGate();refresh();state.removeCallbacks(sync);state.post(sync);}
 protected void onPause(){state.removeCallbacks(sync);super.onPause();}
 void start(){if(needed()>=0){checkGate();return;}
 if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=0){requestPermissions(Build.VERSION.SDK_INT>=33?new String[]{"android.permission.RECORD_AUDIO","android.permission.POST_NOTIFICATIONS"}:new String[]{"android.permission.RECORD_AUDIO"},1);return;}
 if(!Settings.canDrawOverlays(this)){Toast.makeText(this,"اسمح لندا بالظهور فوق التطبيقات ثم ارجع واضغط تشغيل",1).show();startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,android.net.Uri.parse("package:"+getPackageName())));return;}
 int i=language.getSelectedItemPosition();getPreferences(0).edit().putBoolean("wake",wake.isChecked()).putInt("lang",i).putBoolean("follow",follow.isChecked()).putBoolean("filter",filter.isChecked()).apply();
 startForegroundService(new Intent(this,Ear.class).putExtra("follow",follow.isChecked()).putExtra("filter",filter.isChecked()).putExtra("wake",wake.isChecked()).putExtra("lang",new String[]{"ar-IQ","ar-SA","ar-EG"}[i]));
 state.setText("اضغط الفقاعة للتحدث");
 }
 public void onRequestPermissionsResult(int code,String[] p,int[] results){super.onRequestPermissionsResult(code,p,results);if(results.length==0||results[0]!=0)chaining=false;checkGate();}
}