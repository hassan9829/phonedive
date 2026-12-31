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
 TextView label(String s,int size){
 TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(0xff153835);v.setPadding(0,dp(10),0,dp(8));box.addView(v);return v;}
 void btn(String s,int color,Runnable r){
 Button b=new Button(this);b.setText(s);b.setTextSize(17);b.setTextColor(-1);GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(18));b.setBackground(d);b.setOnClickListener(v->r.run());LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,dp(55));l.topMargin=dp(12);box.addView(b,l);}
 protected void onCreate(Bundle b){super.onCreate(b);
 ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(0xfff1f8f5);box=new LinearLayout(this);box.setOrientation(1);box.setLayoutDirection(1);box.setPadding(dp(24),dp(50),dp(24),dp(60));scroll.addView(box);setContentView(scroll);
 ImageView icon=new ImageView(this);icon.setImageResource(R.drawable.mic);box.addView(icon,dp(68),dp(68));
 label("ندا",36);state=label("",16);
 label("اضغط الفقاعة وتكلّم، واسحبها لتغيير مكانها. ضغطة مطوّلة توقف الخدمة.",16);
 wake=new Switch(this);wake.setText("الاستماع لعبارة «يا مساعد»");wake.setTextSize(18);wake.setMinHeight(dp(54));box.addView(wake);
 wake.setChecked(getPreferences(0).getBoolean("wake",false));
 label("التنبيه تجريبي ويستهلك البطارية. يستخدم التعرّف على الجهاز فقط. في وضع الضغط قد يستخدم محرّك الهاتف الإنترنت.",14);
 language=new Spinner(this);language.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"العربية العراقية","العربية السعودية","العربية المصرية"}));language.setSelection(getPreferences(0).getInt("lang",0));box.addView(language,-1,dp(52));
 follow=toggle("متابعة الأوامر بعد أول ضغطة أو تنبيه","follow",true);
 filter=toggle("عزل الضوضاء التجريبي","filter",false);
 label("المتابعة تتطلب لغة مثبتة على الجهاز. قل كافي أو اضغط الفقاعة للعودة للانتظار. لإيقاف الميكروفون تماماً اضغط مطولاً. إذا لم يلتقط الصوت عطّل العزل.",15);
 btn("تشغيل الفقاعة أو تطبيق التغييرات",0xff096e64,this::start);
 btn("إيقاف الميكروفون والفقاعة",0xff38515b,()->{stopService(new Intent(this,Ear.class));state.setText("تم الإيقاف");});
 label("التحكم داخل التطبيقات",21);
 label("تسمح خدمة إمكانية الوصول لندا بقراءة عناصر الشاشة والضغط والتمرير والكتابة عند طلبك. تتم المعالجة داخل الهاتف. تقدر تعطلها بأي وقت من الإعدادات.",15);
 btn("إعدادات إمكانية الوصول",0xff38515b,()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
 label("فهم العبارات الجديدة",22);
 label("يحاول ندا فهم كلامك من الأمثلة التي أكّدتها. إذا احتاج مساعدة يسألك قبل مشاركة نص العبارة وحالة يوتيوب مع OpenRouter. لا يرسل صور الشاشة. يتم حفظ المفتاح في بيانات التطبيق الخاصة.",15);
 btn("إعداد مفتاح OpenRouter المجاني",0xff096e64,this::setupAI);
 btn("ذاكرة ندا",0xff38515b,this::memories);
 label("الاختصارات اليدوية الاختيارية",20);
 label("ربط عبارة من عندك بأمر مدعوم على هذا الهاتف. مثلاً «وقت المشاهدة» تفتح يوتيوب. لا تخزّن معلومات حساسة.",15);
 btn("إضافة عبارة أو تعديلها",0xff096e64,()->teach(""));
 btn("عباراتي المحفوظة",0xff38515b,this::saved);
 label("جرّب بالصوت",21);
 label("افتح يوتيوب واضغط على زر البحث\nابحث في يوتيوب عن أخبار السيارات\nاكتب صباح الخير • انزل • اصعد فوك\nارجع • الشاشة الرئيسية • ارفع الصوت",17);
 label("وديني على اليوتيوب • دورلي على سيارات باليوتيوب • صعد فوگ • وطي الصوت شوي",16);
 EditText e=new EditText(this);e.setHint("اكتب أمراً لتجربته");box.addView(e);
 btn("تنفيذ مكتوب",0xff096e64,()->state.setText(Ear.execute(this,e.getText().toString())));
 }
 Switch toggle(String title,String name,boolean def){
 Switch sw=new Switch(this);sw.setText(title);sw.setTextSize(16);sw.setMinHeight(dp(52));sw.setChecked(getPreferences(0).getBoolean(name,def));box.addView(sw);return sw;
 }
 void setupAI(){
 SharedPreferences sp=getSharedPreferences("advisor",0);
 EditText key=new EditText(this);key.setHint("sk-or-…");key.setInputType(129);key.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
 AlertDialog dialog=new AlertDialog.Builder(this).setTitle(sp.contains("key")?"المفتاح محفوظ":"المساعدة اختيارية").setMessage("الطلبات تستخدم openrouter/free ضمن حدوده. أدخل مفتاحاً جديداً للحفظ.").setView(key)
 .setPositiveButton("حفظ",(d,i)->{String k=key.getText().toString().trim();if(k.startsWith("sk-or-")&&k.length()>20){sp.edit().putString("key",k).apply();Toast.makeText(this,"تم الحفظ",0).show();}else Toast.makeText(this,"تحقق من المفتاح",1).show();})
 .setNeutralButton("إزالة المفتاح",(d,i)->sp.edit().clear().apply()).setNegativeButton("إلغاء",null).create();
 dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);dialog.show();
 }
 void memories(){
 java.util.ArrayList<String> labels=new java.util.ArrayList<>(),names=new java.util.ArrayList<>(),keys=new java.util.ArrayList<>();
 for(String name:new String[]{"memory","ytMemory"})for(java.util.Map.Entry<String,?> e:getSharedPreferences(name,0).getAll().entrySet()){
 labels.add((name.equals("ytMemory")?"يوتيوب • ":"عام • ")+e.getKey()+" ← "+e.getValue());names.add(name);keys.add(e.getKey());}
 if(labels.isEmpty()){Toast.makeText(this,"ستظهر هنا العبارات بعد تأكيدها",0).show();return;}
 new AlertDialog.Builder(this).setTitle("اختر عبارة لنسيانها").setItems(labels.toArray(new String[0]),(d,i)->new AlertDialog.Builder(this).setMessage(labels.get(i)).setPositiveButton("نسيان",(b,k)->getSharedPreferences(names.get(i),0).edit().remove(keys.get(i)).apply()).setNegativeButton("إلغاء",null).show()).setNegativeButton("إغلاق",null).show();
 }
 void saved(){
 String[] keys=getSharedPreferences("shortcuts",0).getAll().keySet().toArray(new String[0]);
 java.util.Arrays.sort(keys);
 if(keys.length==0){Toast.makeText(this,"ما عندك عبارات محفوظة بعد",0).show();return;}
 new AlertDialog.Builder(this).setTitle("اختر عبارة لتعديلها أو حذفها").setItems(keys,(d,i)->teach(keys[i])).setNegativeButton("إغلاق",null).show();
 }
 void teach(String old){
 SharedPreferences sp=getSharedPreferences("shortcuts",0);
 LinearLayout form=new LinearLayout(this);form.setOrientation(1);form.setPadding(dp(24),dp(12),dp(24),0);form.setLayoutDirection(1);
 EditText phrase=new EditText(this),command=new EditText(this);
 phrase.setHint("عبارتي، مثلاً وقت المشاهدة");phrase.setText(old);form.addView(phrase);
 command.setHint("الأمر المدعوم، مثلاً افتح يوتيوب");command.setText(sp.getString(old,""));form.addView(command);
 AlertDialog.Builder builder=new AlertDialog.Builder(this).setTitle("علّم ندا").setView(form).setPositiveButton("حفظ",null).setNegativeButton("إلغاء",null);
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
 protected void onResume(){super.onResume();state.setText(Ear.status+"  •  التحكم "+(Control.active==null?"غير مفعّل":"مفعّل"));}
 void start(){
 if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=0){requestPermissions(Build.VERSION.SDK_INT>=33?new String[]{"android.permission.RECORD_AUDIO","android.permission.POST_NOTIFICATIONS"}:new String[]{"android.permission.RECORD_AUDIO"},1);return;}
 if(!Settings.canDrawOverlays(this)){Toast.makeText(this,"اسمح لندا بالظهور فوق التطبيقات ثم ارجع واضغط تشغيل",1).show();startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,android.net.Uri.parse("package:"+getPackageName())));return;}
 int i=language.getSelectedItemPosition();getPreferences(0).edit().putBoolean("wake",wake.isChecked()).putInt("lang",i).putBoolean("follow",follow.isChecked()).putBoolean("filter",filter.isChecked()).apply();
 startForegroundService(new Intent(this,Ear.class).putExtra("follow",follow.isChecked()).putExtra("filter",filter.isChecked()).putExtra("wake",wake.isChecked()).putExtra("lang",new String[]{"ar-IQ","ar-SA","ar-EG"}[i]));
 state.setText("اضغط الفقاعة للتحدث");
 }
 public void onRequestPermissionsResult(int code,String[] p,int[] results){super.onRequestPermissionsResult(code,p,results);if(results.length>0&&results[0]==0)start();else state.setText("يلزم إذن الميكروفون");}
}