package com.hassanstudio.nada;
import java.util.*;
final class SpeechPlan {
 static String[] languages(String first){
  LinkedHashSet<String> langs=new LinkedHashSet<>();
  if(first!=null&&first.startsWith("ar"))langs.add(first);
  Collections.addAll(langs,"ar-SA","ar-EG","ar-IQ","ar");
  return langs.toArray(new String[0]);
 }
}