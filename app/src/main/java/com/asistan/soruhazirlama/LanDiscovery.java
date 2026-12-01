package com.asistan.soruhazirlama;
import android.content.Context;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import java.util.concurrent.ConcurrentHashMap;
import java.util.ArrayList;
public final class LanDiscovery {
 private static final String TYPE="_soruhazirla._tcp.";
 private final NsdManager manager;
 private final String name;
 private final ConcurrentHashMap<String,NsdServiceInfo> peers=new ConcurrentHashMap<>();
 private NsdManager.RegistrationListener registration;
 private NsdManager.DiscoveryListener discovery;
 public LanDiscovery(Context c,PeerRegistry registry){
  manager=(NsdManager)c.getSystemService(Context.NSD_SERVICE);
  name="Soru-"+registry.deviceId();
 }
 public synchronized void start(int port){
  stop();
  NsdServiceInfo info=new NsdServiceInfo();
  info.setServiceName(name);info.setServiceType(TYPE);info.setPort(port);
  registration=new NsdManager.RegistrationListener(){
   public void onServiceRegistered(NsdServiceInfo i){}
   public void onRegistrationFailed(NsdServiceInfo i,int e){}
   public void onServiceUnregistered(NsdServiceInfo i){}
   public void onUnregistrationFailed(NsdServiceInfo i,int e){}
  };
  manager.registerService(info,NsdManager.PROTOCOL_DNS_SD,registration);
  discovery=new NsdManager.DiscoveryListener(){
   public void onDiscoveryStarted(String t){}
   public void onDiscoveryStopped(String t){}
   public void onStartDiscoveryFailed(String t,int e){}
   public void onStopDiscoveryFailed(String t,int e){}
   public void onServiceFound(NsdServiceInfo i){
    if(!i.getServiceName().startsWith("Soru-")||i.getServiceName().equals(name))return;
    manager.resolveService(i,new NsdManager.ResolveListener(){
     public void onResolveFailed(NsdServiceInfo service,int error){android.util.Log.w("SoruLAN","Resolve failed: "+error);}
     public void onServiceResolved(NsdServiceInfo service){if(discovery==null)return; if(service.getHost()!=null && service.getPort()>0)peers.put(service.getServiceName(),service);}
    });
   }
   public void onServiceLost(NsdServiceInfo i){peers.remove(i.getServiceName());}
  };
  manager.discoverServices(TYPE,NsdManager.PROTOCOL_DNS_SD,discovery);
 }
 public ArrayList<NsdServiceInfo> snapshot(){return new ArrayList<>(peers.values());}
 public synchronized void stop(){
  if(discovery!=null){try{manager.stopServiceDiscovery(discovery);}catch(Exception ignored){}discovery=null;}
  if(registration!=null){try{manager.unregisterService(registration);}catch(Exception ignored){}registration=null;}
  peers.clear();
 }
}
