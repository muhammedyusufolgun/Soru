package com.asistan.soruhazirlama;
import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.webkit.JavascriptInterface;
public final class QuizStore extends SQLiteOpenHelper {
 public QuizStore(Context c){super(c,"quiz.db",null,1);}
 @Override public void onCreate(SQLiteDatabase db){db.execSQL("CREATE TABLE kv (k TEXT PRIMARY KEY, v TEXT NOT NULL)");}
 @Override public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion){}
 private boolean allowed(String k){return "records".equals(k)||"history".equals(k)||"session".equals(k)||"wrong".equals(k);}
 @JavascriptInterface public String get(String k){if(!allowed(k))return null;try(Cursor c=getReadableDatabase().query("kv",new String[]{"v"},"k=?",new String[]{k},null,null,null)){return c.moveToFirst()?c.getString(0):null;}}
 @JavascriptInterface public boolean put(String k,String v){if(!allowed(k)||v==null)return false;ContentValues c=new ContentValues();c.put("k",k);c.put("v",v);return getWritableDatabase().insertWithOnConflict("kv",null,c,SQLiteDatabase.CONFLICT_REPLACE)!=-1;}
}
