package com.hassanstudio.nada;
import java.util.*;
import java.util.regex.*;
final class Brain {
 static final String[] actions={"افتح يوتيوب","افتح واتساب","افتح تلغرام","افتح انستا","افتح فيسبوك","افتح كروم","افتح الخرائط","افتح الاعدادات","افتح الحاسبة","افتح الكاميرا","افتح تيك توك","افتح متجر بلاي","افتح ويز","افتح شات جي بي تي","افتح سناب","افتح ماسنجر","اضغط على زر البحث","ارجع","الشاشة الرئيسية","التطبيقات المفتوحة","افتح الاشعارات","انزل","اصعد فوك","ارفع الصوت","وطي الصوت","وقف الفيديو","كمل الفيديو","تخطي الاعلان","كبر الشاشة","افتح يوتيوب واضغط على زر البحث","اضغط الاشتراكات","اضغط شورتس"};
 static String query(String s,boolean yt){
  if(!yt)return "";
  Matcher m=Pattern.compile("^(?:ابحث|دور|فتش|شوف|طلع|جيب|سوي بحث|بحث|لكي|لكيلي|search)(?:لي| لي)? (?:عن |على |علي |ع |for )?(.+)$").matcher(Commands.phrase(s));
  if(!m.matches())return "";
  String q=m.group(1);
  return q.matches("(?:(?:في |على |ب|بال|عال)?"+Commands.Y+"|الان|عن|على|لي)")?"":q;
 }
 static String safe(String json){
  if(!json.matches("[0-9]{1,2}"))return "";
  int i=Integer.parseInt(json);
  return i>0&&i<=actions.length?actions[i-1]:"";
 }
 static String norm(String s){return Commands.norm(s).replace('ة','ه').replace('گ','ك').replace('ى','ي');}
 static Set<String> features(String s){
  Set<String> f=new HashSet<>();
  for(String w:norm(s).split(" ")){
   f.add("="+w);
   String z="^"+w+"$";
   for(int i=0;i+3<=z.length();i++)f.add(z.substring(i,i+3));
  }return f;
 }
 static boolean blocked(String raw){
  return Commands.norm(raw).matches(".*(?:^| )(?:لا|مو|لاتفتح|ممنوع|الغاء|الغي|توقف|توقفي|بس|كافي|احذف|امسح|ارسل|دز|ادفع|اشتري|كلمة السر|رمز التحقق|باسورد|password|otp|pin|cancel|stop|dont|not)(?: |$).*");
 }
 static String predict(String raw,Map<String,?> samples){
  if(blocked(raw))return "";
  Set<String> x=features(raw);
  Map<String,Double> scores=new HashMap<>();
  for(Map.Entry<String,?> e:samples.entrySet()){
   String v=String.valueOf(e.getValue());
   if(!Arrays.asList(actions).contains(v))continue;
   Set<String> y=features(e.getKey());int size=x.size()+y.size();y.retainAll(x);
   double score=2.0*y.size()/size;
   scores.put(v,Math.max(scores.getOrDefault(v,0.0),score));
  }
  String best="";double top=0,second=0;
  for(Map.Entry<String,Double> e:scores.entrySet()){
   if(e.getValue()>top){second=top;top=e.getValue();best=e.getKey();}
   else second=Math.max(second,e.getValue());
  }
  return top>=0.60&&top-second>=0.12?best:"";
 }
}