package com.hassanstudio.nada;
import org.junit.Test;
import static org.junit.Assert.*;
public class CommandsTest {
@Test public void routes(){
assertEquals("com.google.android.youtube",Commands.pkg(Commands.target(Commands.wake("يا مساعد، افتح اليوتيوب"))));
assertEquals("com.whatsapp",Commands.pkg(Commands.target("إفتح واتس آب")));
assertNull(Commands.wake("افتح يوتيوب"));
assertEquals("",Commands.wake("يا مساعد"));
assertEquals("",Commands.pkg(Commands.target("افتح يوتيوب وارسل رسالة")));
}}