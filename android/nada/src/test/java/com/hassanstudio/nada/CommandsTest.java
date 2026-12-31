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
@Test public void routes(){
assertEquals("com.google.android.youtube",Commands.pkg(Commands.target(Commands.wake("يا مساعد، افتح اليوتيوب"))));
assertEquals("com.whatsapp",Commands.pkg(Commands.target("إفتح واتس آب")));
assertNull(Commands.wake("افتح يوتيوب"));
assertEquals("",Commands.wake("يا مساعد"));
assertEquals("",Commands.pkg(Commands.target("افتح يوتيوب وارسل رسالة")));
}}