package com.infokuari.quran;
import android.app.Activity;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.webkit.*;
import java.io.*;
import java.net.*;

public class MainActivity extends Activity {
  WebView web; MediaPlayer player; volatile boolean busy;
  protected void onCreate(Bundle b){
    super.onCreate(b);
    web=new WebView(this); setContentView(web);
    web.getSettings().setJavaScriptEnabled(true);
    web.getSettings().setDomStorageEnabled(true);
    web.addJavascriptInterface(this,"App");
    web.loadUrl("file:///android_asset/index.html");
  }
  File file(int n){return new File(getFilesDir(),n+".mp3");}
  void say(String s){runOnUiThread(()->web.evaluateJavascript("status('"+s+"')",null));}
  void fetch(int n) throws Exception{
    if(file(n).exists())return;
    HttpURLConnection c=(HttpURLConnection)new URL("https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/"+n+".mp3").openConnection();
    c.setConnectTimeout(20000); c.setReadTimeout(30000);
    if(c.getResponseCode()!=200)throw new IOException("server");
    File t=new File(getFilesDir(),n+".part");
    try(InputStream in=c.getInputStream();OutputStream out=new FileOutputStream(t)){
      byte[] buf=new byte[65536];int r;while((r=in.read(buf))>0)out.write(buf,0,r);
    }
    if(!t.renameTo(file(n)))throw new IOException("simpan");
  }
  @JavascriptInterface public void download(int from,int to){
    if(busy){say("Masih mengunduh, tunggu selesai");return;}
    busy=true;
    new Thread(()->{
      try{for(int n=from;n<=to;n++){say("Mengunduh surah "+n);fetch(n);}say("Unduhan selesai");}
      catch(Exception e){say("Unduhan gagal. Cek internet dan ruang penyimpanan");}
      busy=false;
    }).start();
  }
  @JavascriptInterface public void play(int n){runOnUiThread(()->{
    stopNow();
    if(!file(n).exists()){say("Unduh dulu audio surah ini");return;}
    try{player=new MediaPlayer();player.setDataSource(file(n).getPath());player.prepare();player.start();say("Memutar audio");}
    catch(Exception e){file(n).delete();say("File rusak, unduh ulang");}
  });}
  @JavascriptInterface public void stop(){runOnUiThread(this::stopNow);}
  void stopNow(){if(player!=null){player.release();player=null;}}
  public void onBackPressed(){web.evaluateJavascript("back()",v->{if(!"true".equals(v))finish();});}
  protected void onDestroy(){stopNow();super.onDestroy();}
}
