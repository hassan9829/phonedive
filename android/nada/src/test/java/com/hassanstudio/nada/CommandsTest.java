package com.hassanstudio.nada;
import org.junit.Test;
import static org.junit.Assert.*;
public class CommandsTest {
@Test public void controls(){
assertEquals("search",Commands.action("اضغط على زر البحث"));
assertEquals("ytButton",Commands.action("افتح يوتيوب واضغط على زر البحث"));
assertEquals("yt:بغداد",Commands.action("ابحث في يوتيوب عن بغداد"));
assertEquals("search",Commands.action(Commands.wake("يا مساعد دوس على البحث")));
assertEquals("write",Commands.action("اكتب صباح الخير"));
assertEquals("",Commands.action("اضغط على زر إرسال"));
assertEquals("",Commands.action("اضغط حذف"));
assertEquals("up",Commands.action("صعد فوك"));
}
@Test public void dialect(){
 for(String s:new String[]{"ممكن تفتحلي اليوتيوب؟","ودّيني على اليوتيوب","شغل لي برنامج يو تيوب","روح على يوتيوب","اريدك تفتح تطبيق يوتيوب لو سمحت","يوتيوب","يا ندا افتحي يوتوب"})assertEquals(s,"com.google.android.youtube",Commands.pkg(Commands.target(s)));
 for(String s:new String[]{"دوسلي على زر البحث","اضغط على العدسة","اكبس ع البحث","ممكن تضغط على البحث"})assertEquals(s,"search",Commands.action(s));
 for(String s:new String[]{"دورلي على سيارات باليوتيوب","افتح اليوتيوب وابحث عن سيارات","فتشلي باليوتيوب عن سيارات","شوفلي سيارات عاليوتيوب"})assertEquals(s,"yt:سيارات",Commands.action(s));
 assertEquals("up",Commands.action("صعد فوگ"));
 assertEquals("down",Commands.action("نزل شويه جوه"));
 assertEquals("quieter",Commands.action("وطي الصوت شوي"));
 assertEquals("back",Commands.action("رجعني ورا"));
 assertEquals("",Commands.action("لا تفتح يوتيوب"));
 assertEquals("",Commands.target("لا تفتح يوتيوب"));
}
@Test public void memory(){
 assertEquals("رحمه رياض",Brain.query("ابحث عن رحمه رياض",true));
 assertEquals("",Brain.query("ابحث عن رحمه رياض",false));
 assertEquals("",Brain.safe("0"));assertEquals("",Brain.safe("1;send"));assertEquals("",Brain.safe("99"));
 java.util.HashMap<String,String> data=new java.util.HashMap<>();
 data.put("وقت المشاهده","افتح يوتيوب");
 assertEquals("افتح يوتيوب",Brain.predict("وقت المشاهدة هسه",data));
 assertEquals("",Brain.predict("لا وقت المشاهدة",data));
 assertEquals("",Brain.predict("التقط صورة",data));
 data.put("وقت المشاهدة","افتح واتساب");
 assertEquals("",Brain.predict("وقت المشاهدة",data));
 for(String s:Brain.actions)assertTrue(s,!Commands.action(s).isEmpty()||!Commands.target(s).isEmpty());
}
@Test public void speechFallback(){
 assertArrayEquals(new String[]{"ar-IQ","ar-SA","ar-EG","ar"},SpeechPlan.languages("ar-IQ"));
 assertArrayEquals(new String[]{"ar-SA","ar-EG","ar-IQ","ar"},SpeechPlan.languages("ar-SA"));
 assertFalse(java.util.Arrays.asList(SpeechPlan.languages(null)).contains("en-US"));
}
@Test public void routes(){
assertEquals("com.google.android.youtube",Commands.pkg(Commands.target(Commands.wake("يا مساعد، افتح اليوتيوب"))));
assertEquals("com.whatsapp",Commands.pkg(Commands.target("إفتح واتس آب")));
assertNull(Commands.wake("افتح يوتيوب"));
assertEquals("",Commands.wake("يا مساعد"));
assertEquals("",Commands.pkg(Commands.target("افتح يوتيوب وارسل رسالة")));
}}