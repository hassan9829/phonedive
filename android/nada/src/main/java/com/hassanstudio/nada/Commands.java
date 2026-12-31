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
}