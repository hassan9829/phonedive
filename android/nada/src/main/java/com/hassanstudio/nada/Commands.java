package com.hassanstudio.nada;
import java.util.*;
class Commands {
 static String norm(String s){return s.toLowerCase(Locale.ROOT).replaceAll("[ً-ْـٰ]","").replaceAll("[أإآٱ]","ا").replaceAll("[^\\p{L}\\p{N}]+"," ").trim();}
 static String wake(String s){String t=norm(s);return t.matches("^يا ?مساعد( .*)?$")?t.replaceFirst("^يا ?مساعد","").trim():null;}
 static String target(String raw){
 String t=norm(raw);
 String a=t.replaceFirst("^(افتح لي|افتحلي|افتح|فتحلي|شغل|open|launch) (تطبيق |برنامج )?","");
 if(a.equals(t))return "";
 return a.replace(" ","").replaceFirst("^ال","");
 }
 static String pkg(String a){
 switch(a){
 case "يوتيوب":case "youtube":return "com.google.android.youtube";
 case "واتساب":case "واتس":case "whatsapp":return "com.whatsapp";
 case "تيليجرام":case "تليكرام":case "تلغرام":case "تليجرام":case "telegram":return "org.telegram.messenger";
 case "انستغرام":case "انستا":case "انستقرام":case "instagram":return "com.instagram.android";
 case "فيسبوك":case "facebook":return "com.facebook.katana";
 case "كروم":case "chrome":return "com.android.chrome";
 default:return "";
 }
 }

 static String action(String raw){
  String t=norm(raw).replaceFirst("^يا ندا ","");
  if(t.matches("(ارجع|رجوع|ارجع للخلف|ارجع ورا|رجعني|back)"))return "back";
  if(t.matches("(هوم|الرئيسيه|الرئيسية|ارجع للرئيسي[هة]|الشاش[هة] الرئيسي[هة]|home)"))return "home";
  if(t.matches("(التطبيقات (الاخيره|الاخيرة|المفتوحه|المفتوحة)|recent apps)"))return "recent";
  if(t.matches("(افتح |نزل )?(الاشعارات|الاشعارات السريعه|notifications)"))return "notifications";
  if(t.matches("(انزل|نزل|مرر|اسحب)( لتحت| للاسفل| جوه| تحت)?|scroll down"))return "down";
  if(t.matches("(اصعد|صعد|اطلع|مرر|اسحب) (لفوق|فوك|فوق|للاعلى)|اصعد|اطلع|scroll up"))return "up";
  if(t.matches("(ارفع|زيد|علي|عليلي|صعد) الصوت"))return "louder";
  if(t.matches("(قلل|خفض|وطي|نزل) الصوت"))return "quieter";
  if(t.matches("(افتح|شغل) (ال)?(يوتيوب|يو تيوب|youtube) (و ?|ثم )(افتح|اضغط|دوس)( على)? (زر )?(ال)?بحث"))return "ytButton";
  String q=t.replaceFirst("^(?:افتح (?:ال)?(?:يوتيوب|يو تيوب|youtube) (?:و ?|ثم ))?(?:ابحث|دور|فتش)(?: لي|لي)? (?:في |على |ب)(?:ال)?(?:يوتيوب|يو تيوب|youtube) (?:عن )?","");
  if(q.equals(t))q=t.replaceFirst("^افتح (?:ال)?(?:يوتيوب|يو تيوب|youtube) (?:و ?|ثم )(?:ابحث|دور|فتش) (?:عن )?","");
  if(!q.equals(t)&&!q.isEmpty())return "yt:"+q;
  if(t.matches("(اكتب|اكتبلي|اكتب لي|اكتبي|type) .+"))return "write";
  if(t.matches("(تم|نفذ البحث|ابدا البحث|ابحث الان|اضغط انتر)"))return "submitSearch";
  String b=t.replaceFirst("^(?:اضغط|اضغطلي|دوس|انقر|اكبس|افتح|click|tap) (?:على |علي |ع )?(?:زر |ايقون[هة] )?","");
  if(!b.equals(t)||t.matches("بحث|البحث|search")){
   switch(b.replaceFirst("^ال","")){
    case "بحث":case "search":case "بحث في يوتيوب":return "search";
    case "اشتراكات":case "subscriptions":return "subscriptions";
    case "شورتس":case "shorts":return "shorts";
    case "مكتبتي":case "مكتبه":case "مكتبة":case "library":return "library";
    case "شاشه كامله":case "شاشة كاملة":case "ملء الشاشة":case "تكبير الشاشة":return "fullscreen";
    case "ايقاف مؤقت":case "pause":return "pause";
    case "تشغيل":case "استئناف":case "play":return "play";
    case "تخطي الاعلان":case "تخطي الاعلانات":case "skip ad":return "skip";
   }
  }
  return "";
 }
}