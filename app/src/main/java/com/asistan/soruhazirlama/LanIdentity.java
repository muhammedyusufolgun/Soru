package com.asistan.soruhazirlama;
import java.security.*;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
public final class LanIdentity {
 private static final String ALIAS="soru_lan_identity_v1";
 private final KeyStore store;
 public LanIdentity() throws GeneralSecurityException,java.io.IOException {
  store=KeyStore.getInstance("AndroidKeyStore");store.load(null);
  synchronized(LanIdentity.class){
   if(!store.containsAlias(ALIAS)){
    KeyPairGenerator g=KeyPairGenerator.getInstance("EC","AndroidKeyStore");
    g.initialize(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_SIGN|KeyProperties.PURPOSE_VERIFY).setAlgorithmParameterSpec(new java.security.spec.ECGenParameterSpec("secp256r1")).setDigests(KeyProperties.DIGEST_SHA256).build());
    g.generateKeyPair();
   }
  }
 }
 public byte[] publicKey() throws GeneralSecurityException{return store.getCertificate(ALIAS).getPublicKey().getEncoded();}
 public byte[] sign(byte[] challenge) throws GeneralSecurityException {
  Signature s=Signature.getInstance("SHA256withECDSA");s.initSign((PrivateKey)store.getKey(ALIAS,null));s.update(challenge);return s.sign();
 }
 public static boolean verify(byte[] key,byte[] challenge,byte[] signature) throws GeneralSecurityException {
  PublicKey p=KeyFactory.getInstance("EC").generatePublic(new java.security.spec.X509EncodedKeySpec(key));
  Signature s=Signature.getInstance("SHA256withECDSA");s.initVerify(p);s.update(challenge);return s.verify(signature);
 }
 public static String fingerprint(byte[] key) throws GeneralSecurityException {
  StringBuilder b=new StringBuilder();for(byte v:MessageDigest.getInstance("SHA-256").digest(key))b.append(String.format(java.util.Locale.ROOT,"%02x",v&255));return b.toString();
 }
}
