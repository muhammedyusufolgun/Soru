package com.asistan.soruhazirlama;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
public class MainActivity extends Activity {
 private WebView web;
 private PeerRegistry peerRegistry;
 private LanDiscovery lanDiscovery;
 private ValueCallback<Uri[]> picker;
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  peerRegistry=new PeerRegistry(this);
  lanDiscovery=new LanDiscovery(this,peerRegistry);
  web=new WebView(this);
  setContentView(web);
  web.setOnApplyWindowInsetsListener((v,insets)->{
   if(android.os.Build.VERSION.SDK_INT>=30){
    android.graphics.Insets i=insets.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout());
    v.setPadding(i.left,i.top,i.right,i.bottom);
   }else v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
   return insets;
  });
  web.requestApplyInsets();
  web.getSettings().setJavaScriptEnabled(true);
  web.addJavascriptInterface(new QuizStore(this),"QuizStore");
  web.addJavascriptInterface(new DocumentReader(this),"DocumentReader");
  web.getSettings().setDomStorageEnabled(true);
  web.getSettings().setAllowFileAccess(false);
  web.getSettings().setAllowContentAccess(true);
  web.getSettings().setBlockNetworkLoads(true);
  web.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){return true;}
  });
  web.setWebChromeClient(new WebChromeClient(){
   @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){
    if(picker!=null)picker.onReceiveValue(null);
    picker=cb;
    try{startActivityForResult(p.createIntent(),42);}catch(Exception e){picker.onReceiveValue(null);picker=null;}
    return true;
   }
  });
  if(state==null || web.restoreState(state)==null)web.loadUrl("file:///android_asset/index.html");
 }
 @Override protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request==42 && picker!=null){picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result,data));picker=null;}
 }
 @Override protected void onDestroy(){if(lanDiscovery!=null)lanDiscovery.stop();super.onDestroy();}
 @Override protected void onSaveInstanceState(Bundle state){web.saveState(state);super.onSaveInstanceState(state);}
}
