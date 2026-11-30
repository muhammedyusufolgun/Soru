package com.asistan.soruhazirlama;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;
import com.tom_roush.pdfbox.rendering.PDFRenderer;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.google.android.gms.tasks.Tasks;
import java.util.concurrent.TimeUnit;
public final class DocumentReader {
 public DocumentReader(Context c){PDFBoxResourceLoader.init(c);}
 private String ocr(Bitmap b)throws Exception{
  if(b==null)throw new IllegalArgumentException("Görüntü okunamadı");
  com.google.mlkit.vision.text.TextRecognizer reader=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
  try{return Tasks.await(reader.process(InputImage.fromBitmap(b,0)),60,TimeUnit.SECONDS).getText();}
  finally{reader.close();b.recycle();}
 }
 @JavascriptInterface public String extract(String name,String data){
  try{
   if(data.length()>40000000)throw new IllegalArgumentException("Dosya çok büyük");
   byte[] bytes=Base64.decode(data,Base64.DEFAULT);
   String lower=name.toLowerCase(java.util.Locale.ROOT);if(lower.endsWith(".docx")||lower.endsWith(".xlsx"))return OfficeReader.read(lower,bytes);
   if(name.toLowerCase(java.util.Locale.ROOT).endsWith(".pdf")){
    try(PDDocument doc=PDDocument.load(bytes)){
     PDFTextStripper s=new PDFTextStripper();PDFRenderer renderer=new PDFRenderer(doc);StringBuilder out=new StringBuilder();
     if(doc.getNumberOfPages()>200)throw new IllegalArgumentException("En fazla 200 sayfa");
     for(int i=0;i<doc.getNumberOfPages();i++){s.setStartPage(i+1);s.setEndPage(i+1);String t=s.getText(doc);if(t.trim().length()<15)t=ocr(renderer.renderImageWithDPI(i,150));out.append(t).append('\n');}
     return out.toString();
    }
   }
   BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(bytes,0,bytes.length,o);o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>2400)o.inSampleSize*=2;o.inJustDecodeBounds=false;
   return ocr(BitmapFactory.decodeByteArray(bytes,0,bytes.length,o));
  }catch(Exception e){return "ERROR: "+e.getMessage();}
 }
}
