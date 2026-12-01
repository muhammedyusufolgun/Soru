package com.asistan.soruhazirlama;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.UUID;
public final class PeerRegistry {
 private final SharedPreferences prefs;
 public PeerRegistry(Context context) {
  prefs=context.getSharedPreferences("lan_peers",Context.MODE_PRIVATE);
 }
 public synchronized String deviceId() {
  String id=prefs.getString("device_id",null);
  if(id==null){id=UUID.randomUUID().toString();prefs.edit().putString("device_id",id).commit();}
  return id;
 }
 public boolean remember(String id,String fingerprint) {
  if(id==null||fingerprint==null||id.equals(deviceId())||!id.matches("[a-fA-F0-9-]{36}")||!fingerprint.matches("[a-fA-F0-9]{64}"))return false;
  return prefs.edit().putString("peer_"+id,fingerprint.toLowerCase(java.util.Locale.ROOT)).commit();
 }
 public boolean trusted(String id,String fingerprint){
  if(id==null||fingerprint==null)return false;
  String expected=prefs.getString("peer_"+id,null);
  return expected!=null&&java.security.MessageDigest.isEqual(expected.getBytes(java.nio.charset.StandardCharsets.US_ASCII),fingerprint.toLowerCase(java.util.Locale.ROOT).getBytes(java.nio.charset.StandardCharsets.US_ASCII));
 }
 public void forget(String id){prefs.edit().remove("peer_"+id).apply();}
}
