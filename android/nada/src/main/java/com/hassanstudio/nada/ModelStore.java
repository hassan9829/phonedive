package com.hassanstudio.nada;
import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import java.io.*;
import java.security.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
final class ModelStore {
 static final String FILE="gemma-4-E2B-it.litertlm", HASH="3bbd6af6e175fec302cf1a0ebbbf13a0dd15a446215e20abec980042d9f27415";
 static final String URL="https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm/resolve/main/"+FILE;
 static final ExecutorService pool=Executors.newSingleThreadExecutor();
 static final AtomicBoolean checking=new AtomicBoolean();
 static volatile String message="";
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("local_agent",0);}
 static File file(Context c){return new File(c.getNoBackupFilesDir(),FILE);}
 static File temp(Context c){return new File(c.getNoBackupFilesDir(),"import.part");}
 static boolean ready(Context c){return file(c).length()>2000000000L;}
 static boolean active(Context c){LocalEngine.configure(prefs(c).getString("backend","auto"));return ready(c)&&prefs(c).getBoolean("enabled",true);}
 static long id(Context c){return prefs(c).getLong("download",-1);}
 static void download(Context c,boolean wifi){
  if(ready(c)||checking.get()||id(c)>=0)return;
  try{
   temp(c).delete();
   if(c.getNoBackupFilesDir().getUsableSpace()<5600000000L){message="وفّر ٥٫٦ غيغابايت مؤقتاً للتنزيل والتحقق";return;}
   if(c.getExternalFilesDir(null)==null)throw new IOException();
   new File(c.getExternalFilesDir(null),FILE).delete();
   DownloadManager.Request req=new DownloadManager.Request(Uri.parse(URL)).setTitle("ندا • Gemma 4 E2B")
    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
    .setAllowedOverMetered(!wifi).setAllowedOverRoaming(false).setDestinationInExternalFilesDir(c,null,FILE);
   if(wifi)req.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI);
   long n=c.getSystemService(DownloadManager.class).enqueue(req);
   prefs(c).edit().putLong("download",n).apply();message="";
  }catch(Exception e){message="تعذر بدء التنزيل. يمكنك استيراد الملف يدوياً";}
 }
 static volatile String backup="";
 static void exportModel(Context c,Uri uri){
  if(!ready(c)||uri==null||!checking.compareAndSet(false,true))return;
  backup="تحضير النسخة…";
  pool.execute(()->{
   try{
    ContentResolver resolver=c.getContentResolver();
    long size=file(c).length();
    byte[] buf=new byte[512*1024];
    try(InputStream in=new FileInputStream(file(c));OutputStream out=resolver.openOutputStream(uri,"wt")){
     if(out==null)throw new IOException();
     long count=0;int len;
     while((len=in.read(buf))!=-1){
      out.write(buf,0,len);count+=len;
      backup="نسخ النموذج • "+(count*100/size)+"%";
     }
     out.flush();
    }
    MessageDigest hash=MessageDigest.getInstance("SHA-256");
    try(InputStream in=resolver.openInputStream(uri)){
     if(in==null)throw new IOException();
     int len;long count=0;
     while((len=in.read(buf))!=-1){
      hash.update(buf,0,len);count+=len;
      backup="التحقق من النسخة • "+(count*100/size)+"%";
     }
    }
    StringBuilder digest=new StringBuilder();
    for(byte b:hash.digest())digest.append(String.format(java.util.Locale.US,"%02x",b&255));
    backup=HASH.equals(digest.toString())?"تم حفظ النسخة والتحقق منها ✓":"النسخة لا تطابق النموذج. لا تحذف الأصل";
   }catch(Exception e){backup="تعذر نسخ الملف أو التحقق منه. لا تحذف الأصل. جرّب مجلد التنزيلات مع مساحة كافية";}
   finally{checking.set(false);}
  });
 }
 static String poll(Context c){
  if(ready(c)&&!backup.isEmpty())return backup;
  if(checking.get())return "جارٍ فحص الملف وتثبيته…";
  if(ready(c))return active(c)?"النموذج مثبّت • الوكيل مفعّل":"النموذج مثبّت • متوقف";
  long n=id(c);if(n<0)return message.isEmpty()?"تنزيل واحد • ٢٫٤٨ غيغابايت":message;
  DownloadManager dm=c.getSystemService(DownloadManager.class);
  try(Cursor row=dm.query(new DownloadManager.Query().setFilterById(n))){
   if(row==null||!row.moveToFirst()){prefs(c).edit().remove("download").apply();return "التنزيل غير موجود";}
   int st=row.getInt(row.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
   if(st==DownloadManager.STATUS_SUCCESSFUL){install(c.getApplicationContext(),dm.getUriForDownloadedFile(n),n);return "جارٍ التحقق…";}
   if(st==DownloadManager.STATUS_FAILED){String err="فشل التنزيل: "+row.getInt(row.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))+"، أعد المحاولة أو استورد الملف";cancel(c);message=err;return err;}
   long bytes=row.getLong(row.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
   return (st==DownloadManager.STATUS_RUNNING?"جارٍ التنزيل":"بانتظار الشبكة")+" • "+bytes/1000000+" / 2480 MB";
  }catch(Exception e){return "افتح مدير التنزيلات للتحقق من الملف";}
 }
 static void cancel(Context c){
  if(checking.get())return;
  long n=id(c);if(n>=0)try{c.getSystemService(DownloadManager.class).remove(n);}catch(Exception ignored){}
  prefs(c).edit().remove("download").apply();message="";
 }
 static void install(Context c,Uri uri,long n){
  if(!checking.compareAndSet(false,true))return;
  pool.execute(()->{
   try{
    MessageDigest hash=MessageDigest.getInstance("SHA-256");
    if(uri==null)throw new IOException();
    try(InputStream in=c.getContentResolver().openInputStream(uri);FileOutputStream out=new FileOutputStream(temp(c))){
     byte[] buf=new byte[1024*512];int len;long size=0;
     while((len=in.read(buf))!=-1){size+=len;if(size>2700000000L)throw new SecurityException();hash.update(buf,0,len);out.write(buf,0,len);}
     out.getFD().sync();
    }
    StringBuilder digest=new StringBuilder();for(byte b:hash.digest())digest.append(String.format(java.util.Locale.US,"%02x",b&255));
    if(!HASH.equals(digest.toString()))throw new SecurityException();
    if(!temp(c).renameTo(file(c)))throw new IOException();
    prefs(c).edit().putBoolean("enabled",true).apply();message="";
   }catch(SecurityException e){message="الملف لا يطابق البصمة المنشورة. لم يتم تشغيله";}
    catch(Exception e){message="تعذر تثبيت الملف. تحقق من المساحة والملف ثم حاول مجدداً";}
    finally{
     temp(c).delete();
     if(n>=0){prefs(c).edit().remove("download").apply();try{c.getSystemService(DownloadManager.class).remove(n);}catch(Exception ignored){}}
     checking.set(false);
    }
  });
 }
 static void remove(Context c){
  if(!checking.compareAndSet(false,true))return;
  backup="";prefs(c).edit().putBoolean("enabled",false).apply();
  pool.execute(()->{try{LocalEngine.unload();message=file(c).delete()?"حُذف النموذج":"تعذر الحذف";}finally{checking.set(false);}});
 }
}