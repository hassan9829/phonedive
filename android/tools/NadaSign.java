import com.android.apksig.ApkSigner;
import com.android.apksig.ApkVerifier;
import java.io.*;
import java.util.*;
import java.security.*;
import java.security.cert.X509Certificate;
public class NadaSign {
 public static void main(String[] args) throws Exception {
  File apk=new File(args[0]);
  X509Certificate expected=null;
  if(args.length==3){
   char[] pwd=new BufferedReader(new InputStreamReader(System.in)).readLine().toCharArray();
   KeyStore ks=KeyStore.getInstance("PKCS12");
   try(InputStream in=new FileInputStream(args[1])){ks.load(in,pwd);}
   expected=(X509Certificate)ks.getCertificate("nada");
   var config=new ApkSigner.SignerConfig.Builder("nada",(PrivateKey)ks.getKey("nada",pwd),List.of(expected)).build();
   Arrays.fill(pwd,' ');
   File target=new File(args[2]);
   new ApkSigner.Builder(List.of(config)).setInputApk(apk).setOutputApk(target)
    .setV1SigningEnabled(false).setV2SigningEnabled(true).setV3SigningEnabled(true).build().sign();
   apk=target;
  }
  var check=new ApkVerifier.Builder(apk).build().verify();
  if(!check.isVerified())throw new SecurityException(check.getErrors().toString());
  var cert=check.getSignerCertificates().get(0);
  if(expected!=null&&!cert.equals(expected))throw new SecurityException();
  System.out.println("Verified "+apk+" "+HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(cert.getEncoded())));
 }
}
