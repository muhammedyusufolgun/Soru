package com.asistan.soruhazirlama;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import android.util.Xml;
import org.xmlpull.v1.XmlPullParser;
final class OfficeReader {
 static String read(String name,byte[] bytes)throws Exception{
  Map<String,byte[]> parts=new TreeMap<>();long total=0;
  try(ZipInputStream z=new ZipInputStream(new ByteArrayInputStream(bytes))){
   ZipEntry e;while((e=z.getNextEntry())!=null){String n=e.getName();if(!n.equals("word/document.xml")&&!n.equals("xl/sharedStrings.xml")&&!n.matches("xl/worksheets/sheet[0-9]+\\.xml"))continue;
    ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] buf=new byte[8192];int count;while((count=z.read(buf))!=-1){total+=count;if(total>25000000)throw new IOException("Belge çok büyük");b.write(buf,0,count);}parts.put(n,b.toByteArray());}
  }
  if(name.endsWith(".docx"))return word(parts.get("word/document.xml"));
  List<String> shared=new ArrayList<>();byte[] ss=parts.get("xl/sharedStrings.xml");
  if(ss!=null){XmlPullParser p=parser(ss);StringBuilder item=new StringBuilder();for(int e=p.getEventType();e!=XmlPullParser.END_DOCUMENT;e=p.next()){if(e==XmlPullParser.START_TAG&&p.getName().equals("si"))item.setLength(0);if(e==XmlPullParser.START_TAG&&p.getName().equals("t"))item.append(p.nextText());if(e==XmlPullParser.END_TAG&&p.getName().equals("si"))shared.add(item.toString());}}
  StringBuilder out=new StringBuilder();for(String n:parts.keySet())if(n.startsWith("xl/worksheets/")){XmlPullParser p=parser(parts.get(n));String type="";for(int e=p.getEventType();e!=XmlPullParser.END_DOCUMENT;e=p.next()){if(e==XmlPullParser.START_TAG&&p.getName().equals("c"))type=p.getAttributeValue(null,"t");if(e==XmlPullParser.START_TAG&&(p.getName().equals("v")||p.getName().equals("t"))){String v=p.nextText();if("s".equals(type))v=shared.get(Integer.parseInt(v));out.append(v).append(' ');}if(e==XmlPullParser.END_TAG&&p.getName().equals("row"))out.append('\n');}}return out.toString();
 }
 static XmlPullParser parser(byte[] b)throws Exception{if(b==null)throw new IOException("Belge içeriği bulunamadı");XmlPullParser p=Xml.newPullParser();p.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES,true);p.setInput(new ByteArrayInputStream(b),null);return p;}
 static String word(byte[] b)throws Exception{XmlPullParser p=parser(b);StringBuilder s=new StringBuilder();for(int e=p.getEventType();e!=XmlPullParser.END_DOCUMENT;e=p.next()){if(e==XmlPullParser.START_TAG&&p.getName().equals("t"))s.append(p.nextText());if(e==XmlPullParser.END_TAG&&p.getName().equals("p"))s.append('\n');}return s.toString();}
}
