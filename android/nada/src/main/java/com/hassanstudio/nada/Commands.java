package com.hassanstudio.nada;
import java.util.*;
class Commands {
 static String norm(String s){return s.toLowerCase(Locale.ROOT).replaceAll("[ً-ْـٰ]","").replaceAll("[أإآٱ]","ا").replaceAll("[^\\p{L}\\p{N}]+"," ").trim();}
 static String wake(String s){String t=norm(s);return t.matches("^يا ?مساعد( .*)?$")?t.replaceFirst("^يا ?مساعد","").trim():null;}
 static String phrase(String raw){
 String s=norm(raw);
 s=s.replaceFirst("^(?:(?:يا ندا|يا ندي|يا مساعد|ندا|ندي|ممكن|يلا|هسه|لو سمحت|اذا ممكن|اريدك|اريدج|اريد|رجاء|رجاءا|من فضلك|بلا زحمه|بلا زحمة|بلازحمه|بلازحمة|تقدر|تگدر|تكدر|please) )+","");
 if(s.matches("(اكتب|اكتبلي|اكتبي|type) .+"))return s;
 s=s.replaceFirst(" (?:لو سمحت|اذا ممكن|رجاء|من فضلك|هسه|بسرعه|بسرعة|بلا زحمه|بلا زحمة|please)$","");
 s=s.replaceFirst("^(?:تفتحلي|تفتح|فتحلي|افتحيلي|افتحي|فتح|شغليلي|شغلي|شغللي|تشغل|شغل|تشغلي|افتحلي|افتح|روح|فوت|ادخل|وديني|اخذني|خليني ادخل|دش|انتقل|طلعلي|جيبلي|launch|start|open) (?:(?:لي|على|علي|ع|الى|الي|ل|عند|برنامج|تطبيق|البرنامج|التطبيق|مال) )*","افتح ");
 s=s.replaceFirst("^(?:دوسلي|دوسي|اضغطي|تضغط|طك|اكبسلي|انقري|انقرلي|اضغطلي|دوس|اضغط|اكبس) (?:(?:لي|على|علي|ع|زر|الزر|علامة|علامه|ايقونة|ايقونه|خانة|خانه|خيار|رمز|مال) )*","اضغط ");
 s=s.replaceFirst("^(افتح|اضغط) (?:عالبحث|السيرج|السيرش|سيرش|العدسه|العدسة|عدسة البحث|عدسه البحث|مكان البحث|مربع البحث|شريط البحث|علامة البحث|ايقونة البحث|البحث مال اليوتيوب)$","$1 البحث");
 return s;
 }
 static final String Y="(?:ال)?(?:يو ?تيوب|يوتوب|يو ?توب|يوتيوب|youtube)";
 static String dialect(String t){
 if(t.matches("(?:رجعني|رجع|ارجع|ارجعي|عود|ارجعني|ردني)(?: (?:ورا|وراء|للخلف|خطوه|خطوة|صفحه|صفحة|للصفحة السابقة|لورا|للصفحه السابقه))?|للخلف|للوراء|باك"))return "back";
 if(t.matches("(?:(?:رجعني|ارجع|طلعني|افتح|وديني) )?(?:ل|لل|عال|ال)?(?:هوم|رئيسي[هة]|شاش[هة] الرئيسي[هة]|واجه[هة] الرئيسي[هة]|صفح[هة] الرئيسي[هة]|بداي[هة])"))return "home";
 if(t.matches("(?:افتح |عرض |وريني )?(?:كل )?(?:ال)?(?:برامج|تطبيقات) (?:ال)?(?:شغال[هة]|مفتوح[هة]|اخير[هة]|بالخلفي[هة])"))return "recent";
 if(t.matches("(?:افتح|نزل|اسحب|طلع|وريني) (?:شريط |لوح[هة] )?(?:ال)?(?:تنبيهات|اشعارات)"))return "notifications";
 if(t.matches("(?:نزل|نزلي|نزللي|انزلي|انزل|مرر|سكرول|نزّل|اسحب)(?: (?:الشاش[هة]|الصفح[هة]|لي|شوي[هة]?|ل?تحت|ل?جوه|ل?جوا|ل?لاسفل|ل?اسفل|بعد|اكثر))*"))return "down";
 if(t.matches("(?:اصعد|صعد|صعدلي|اطلع|اطلعلي|طلع|ارفع|مرر|سكرول|اسحب) (?:الصفح[هة] |الشاش[هة] |شوي )?(?:ل?فو[كقگ]|للاعلى|للاعلي|للاعلى|اعلى|اعلي)(?: شوي[هة]?)?|صعد|فوك|لفوك"))return "up";
 if(t.matches("(?:علي|عليلي|ارفع|زيد|عليلي|صعد|كبر|قوي|ارفعلي|زيدلي) (?:لي )?(?:ال)?صوت(?: شوي[هة]?)?|الصوت اعلي"))return "louder";
 if(t.matches("(?:قصر|نزل|وطي|وطيلي|خفض|خفف|قلل|نقص|اخفض|خفضلي) (?:لي )?(?:ال)?صوت(?: شوي[هة]?)?|الصوت اوطي"))return "quieter";
 if(t.matches("(?:وكف|وقف|وقفلي|اوقف|طفي|وقفلي) (?:الفيديو|المقطع|التشغيل)|ايقاف مؤقت|pause"))return "pause";
 if(t.matches("(?:كمل|افتح|استمر|استئنف) (?:الفيديو|المقطع|التشغيل)|كمل|استئناف|play"))return "play";
 if(t.matches("(?:كبر|وسع) (?:الفيديو|الشاش[هة]|المقطع)|ملء الشاش[هة]"))return "fullscreen";
 if(t.matches("(?:تخطي|عبر|تجاوز|سوي سكيب|تخط) (?:ال)?اعلان(?:ات)?"))return "skip";
 String lead="افتح "+Y+" (?:و ?|ثم |وبعدين |بعدين )";
 String q=t.replaceFirst("^"+lead,"");
 if(!q.equals(t)&&phrase(q).matches("(?:اضغط|افتح) (?:ال)?بحث"))return "ytButton";
 String v="(?:ابحث|ابحثلي|دور|دورلي|فتش|فتشلي|سوي بحث|بحث|ابحثي|دوري|لكيلي|شوفلي)(?: لي)? ";
 String where="(?:في |على |علي |ع |ب |ب|بال|عالموقع |عال|علي ال)"+Y;
 String what="(?:(?:عن|على|علي|ع) )?";
 String r=q.replaceFirst("^"+v+where+" "+what,"");
 if(r.equals(q)&&q.matches(v+".+ "+where))r=q.replaceFirst("^"+v+what,"").replaceFirst(" "+where+"$","");
 if(r.equals(q)&&!q.equals(t))r=q.replaceFirst("^"+v+what,"");
 if(!r.equals(q)&&!r.isEmpty())return "yt:"+r;
 if(t.matches(v+where))return "ytButton";
 return "";
 }
 static String target(String raw){
 String t=phrase(raw);
 String a=t.replaceFirst("^(افتح لي|افتحلي|افتح|فتحلي|شغل|open|launch) (تطبيق |برنامج )?","");
 if(a.equals(t)&&pkg(t.replace(" ","").replaceFirst("^ال","")).isEmpty())return "";
 return a.replace(" ","").replaceFirst("^ال","");
 }
 static String pkg(String a){
 switch(a){
 case "يوتوب":case "يوتيوب":case "youtube":return "com.google.android.youtube";
 case "وتساب":case "واتسآب":case "واتساب":case "واتس":case "whatsapp":return "com.whatsapp";
 case "تليگرام":case "تلگرام":case "تلكرام":case "تليغرام":case "تيليغرام":case "تيليكرام":case "تيليجرام":case "تليكرام":case "تلغرام":case "تليجرام":case "telegram":return "org.telegram.messenger";
 case "انستغرام":case "انستا":case "انستقرام":case "instagram":return "com.instagram.android";
 case "فيسبوك":case "facebook":return "com.facebook.katana";
 case "كاميرا":case "كامره":case "كامرة":return "com.sec.android.app.camera";
 case "تيكتوك":case "tiktok":return "com.zhiliaoapp.musically";
 case "سناب":case "سنابشات":return "com.snapchat.android";
 case "خرائط":case "خرائطكوكل":case "خرائطجوجل":case "خرائطغوغل":return "com.google.android.apps.maps";
 case "متجربلاي":case "بلايستور":return "com.android.vending";
 case "اوبردرايفر":case "اوبركابتن":return "com.ubercab.driver";
 case "شاتجيبيتي":case "chatgpt":return "com.openai.chatgpt";
 case "ماسنجر":case "مسنجر":return "com.facebook.orca";
 case "ويز":return "com.waze";
 case "كروم":case "chrome":return "com.android.chrome";
 default:return "";
 }
 }

 static String action(String raw){
  String t=phrase(raw); String d=dialect(t); if(!d.isEmpty())return d;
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