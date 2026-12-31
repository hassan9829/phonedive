package com.hassanstudio.nada;
import android.content.*;
import android.security.keystore.*;
import android.util.Base64;
import java.security.KeyStore;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.charset.StandardCharsets;
final class Vault {
 static final String NAME="nada.gemini.key";
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("gemini",0);}
 static SecretKey secret()throws Exception{
  KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
  if(ks.containsAlias(NAME))return (SecretKey)ks.getKey(NAME,null);
  KeyGenerator g=KeyGenerator.getInstance("AES","AndroidKeyStore");
  g.init(new KeyGenParameterSpec.Builder(NAME,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
  return g.generateKey();
 }
 static void save(Context c,String key)throws Exception{
  Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,secret());
  byte[] value=cipher.doFinal(key.getBytes(StandardCharsets.UTF_8));
  prefs(c).edit().putString("iv",Base64.encodeToString(cipher.getIV(),2)).putString("data",Base64.encodeToString(value,2)).apply();
 }
 static String read(Context c){
  if(!prefs(c).contains("data"))return "";
  try{
   Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
   cipher.init(Cipher.DECRYPT_MODE,secret(),new GCMParameterSpec(128,Base64.decode(prefs(c).getString("iv",""),2)));
   return new String(cipher.doFinal(Base64.decode(prefs(c).getString("data",""),2)),StandardCharsets.UTF_8);
  }catch(Exception e){return "";}
 }
}