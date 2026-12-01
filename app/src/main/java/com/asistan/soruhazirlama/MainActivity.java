package com.asistan.soruhazirlama;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
public class MainActivity extends Activity {
 private WebView web;
 private LanShare lanShare;
 private ValueCallback<Uri[]> picker;
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  lanShare=new LanShare(this);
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
  web.addJavascriptInterface(new Object(){
   @JavascriptInterface public void vibrate(){runOnUiThread(()->{android.os.Vibrator v=(android.os.Vibrator)getSystemService(VIBRATOR_SERVICE);if(v!=null&&v.hasVibrator()){if(android.os.Build.VERSION.SDK_INT>=26)v.vibrate(android.os.VibrationEffect.createOneShot(1000,android.os.VibrationEffect.DEFAULT_AMPLITUDE));else v.vibrate(1000);}});}
 @JavascriptInterface public void pair(){runOnUiThread(()->lanShare.pair());}
   @JavascriptInterface public void send(String json){if(json==null||json.length()>8*1024*1024)return;runOnUiThread(()->{try{lanShare.send(new org.json.JSONObject(json));}catch(org.json.JSONException e){toast("Kayıt biçimi geçersiz");}});}
  },"SoruLan");
  web.addJavascriptInterface(new DocumentReader(this),"DocumentReader");
  web.getSettings().setDomStorageEnabled(true);
  web.getSettings().setAllowFileAccess(false);
  web.getSettings().setAllowContentAccess(true);
  web.getSettings().setBlockNetworkLoads(true);
  web.setWebViewClient(new WebViewClient(){
   @Override public void onPageFinished(WebView v,String url){
    super.onPageFinished(v,url);
    if(!"file:///android_asset/index.html".equals(url))return;
    try(java.io.InputStream in=getAssets().open("soru-lan.js")){
     java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();
     byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);
     v.evaluateJavascript(out.toString("UTF-8"),null);
    }catch(java.io.IOException e){toast("Ağ arayüzü yüklenemedi");}
   }
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){return true;}
  });
  web.setWebChromeClient(new WebChromeClient(){
   @Override public boolean onJsPrompt(WebView v,String url,String message,String initial,JsPromptResult result){
    if(!url.startsWith("file:///android_asset/")){result.cancel();return true;}
    android.widget.EditText field=new android.widget.EditText(MainActivity.this);field.setText(initial);field.setSingleLine(true);
    new android.app.AlertDialog.Builder(MainActivity.this).setTitle(message).setView(field).setPositiveButton("Kaydet",(d,w)->result.confirm(field.getText().toString())).setNegativeButton("İptal",(d,w)->result.cancel()).setOnCancelListener(d->result.cancel()).show();return true;
   }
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
 @Override protected void onDestroy(){if(lanShare!=null)lanShare.stop();super.onDestroy();}
 void toast(String msg){android.widget.Toast.makeText(this,msg,android.widget.Toast.LENGTH_LONG).show();}
 boolean receiveRecord(org.json.JSONObject record){
  try{if(record.optJSONArray("questions")==null||record.optJSONArray("questions").length()==0)return false;
   QuizStore store=new QuizStore(this);String old=store.get("records");org.json.JSONArray list=new org.json.JSONArray(old==null?"[]":old);list.put(record);boolean ok=store.put("records",list.toString());store.close();if(ok)web.evaluateJavascript("window.soruRefresh && window.soruRefresh()",null);return ok;
  }catch(Exception e){return false;}
 }
 @Override protected void onStart(){super.onStart();if(lanShare!=null)lanShare.start();}
 @Override protected void onStop(){if(lanShare!=null)lanShare.stop();super.onStop();}
 @Override protected void onSaveInstanceState(Bundle state){web.saveState(state);super.onSaveInstanceState(state);}
}
