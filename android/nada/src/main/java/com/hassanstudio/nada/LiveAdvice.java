package com.hassanstudio.nada;
import okhttp3.*;
import org.json.*;
import java.util.concurrent.*;
final class LiveAdvice {
 static final OkHttpClient client=new OkHttpClient.Builder().connectTimeout(6,TimeUnit.SECONDS).followRedirects(false).build();
 static String ask(String prompt,String text,String key)throws Exception{
  ArrayBlockingQueue<String> result=new ArrayBlockingQueue<>(1);
  JSONObject args=new JSONObject().put("type","OBJECT").put("properties",new JSONObject().put("choice",new JSONObject().put("type","INTEGER"))).put("required",new JSONArray().put("choice"));
  JSONObject fn=new JSONObject().put("name","suggest_action").put("description","Propose a single numbered command to the user for confirmation. No direct execution.").put("parameters",args);
  JSONObject setup=new JSONObject().put("model","models/gemini-4-live")
    .put("generationConfig",new JSONObject().put("responseModalities",new JSONArray().put("AUDIO")))
    .put("systemInstruction",new JSONObject().put("parts",new JSONArray().put(new JSONObject().put("text",prompt.replace("Return only one integer.","Always call suggest_action with one integer choice. Do not speak.")))))
    .put("tools",new JSONArray().put(new JSONObject().put("functionDeclarations",new JSONArray().put(fn))));
  String hello=new JSONObject().put("setup",setup).toString();
  JSONObject turn=new JSONObject().put("role","user").put("parts",new JSONArray().put(new JSONObject().put("text",text)));
  String input=new JSONObject().put("clientContent",new JSONObject().put("turns",new JSONArray().put(turn)).put("turnComplete",true)).toString();
  Request req=new Request.Builder().url("wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent").header("x-goog-api-key",key).build();
  WebSocket ws=client.newWebSocket(req,new WebSocketListener(){
   public void onOpen(WebSocket w,Response r){w.send(hello);}
   public void onFailure(WebSocket w,Throwable e,Response r){result.offer("خطأ "+(r==null?"اتصال":r.code()));}
   public void onClosing(WebSocket w,int code,String reason){result.offer("خطأ "+code);}
   public void onMessage(WebSocket w,okio.ByteString b){onMessage(w,b.utf8());}
   public void onMessage(WebSocket w,String packet){
    try{
     JSONObject m=new JSONObject(packet);
     if(m.has("setupComplete")){w.send(input);return;}
     if(m.has("error")){result.offer("خطأ "+m.getJSONObject("error").optInt("code"));return;}
     if(m.has("toolCall")){
      JSONArray calls=m.getJSONObject("toolCall").getJSONArray("functionCalls");
      if(calls.length()!=1){result.offer("");return;}
      JSONObject call=calls.getJSONObject(0);
      result.offer("suggest_action".equals(call.optString("name"))?Brain.safe(call.getJSONObject("args").optString("choice")):"");return;
     }
     JSONObject sc=m.optJSONObject("serverContent");
     if(sc!=null&&sc.optBoolean("turnComplete"))result.offer("");
    }catch(Exception ex){result.offer("خطأ في الرد");}
   }
  });
  try{String answer=result.poll(16,TimeUnit.SECONDS);return answer==null?"خطأ مهلة الاتصال":answer;}
  finally{ws.cancel();}
 }
}