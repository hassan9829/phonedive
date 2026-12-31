package com.hassanstudio.nada;
import org.junit.Test;
import static org.junit.Assert.*;
public class PlanTest {
 @Test public void valid(){
 assertEquals("1,24",Plan.validate("افتح يوتيوب وارفع الصوت","1, 24"));
 assertEquals("P:سيارات",Plan.shortcut("دورلي على سيارات باليوتيوب وشغل أول فيديو",false));
 assertEquals("P:سيارات",Plan.validate("ابحث عن سيارات وشغل اول فيديو","P:سيارات"));
 assertEquals("Y:رحمه رياض",Plan.validate("ابحث عن رحمه رياض","Y:رحمه رياض"));
 }
 @Test public void rejected(){
 for(String p:new String[]{"0","99","1,2,3,4,5","Y:other","P:سيارات","1,1","1;send",""})assertEquals("",Plan.validate("سيارات",p));
 assertEquals("",Plan.validate("لا تفتح يوتيوب","1"));
 assertEquals("",Plan.validate("احذف ملف","2"));
 }
}