package com.infokuari.quran;
import android.app.Activity;
import android.content.Intent;
import android.hardware.*;
import android.location.*;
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
  static final String[] Q={"server8.mp3quran.net/afs/","server11.mp3quran.net/sds/","server7.mp3quran.net/basit/","server13.mp3quran.net/husr/","server10.mp3quran.net/minsh/"};
  File file(int q,int n){return new File(getFilesDir(),q+"_"+n+".mp3");}
  void say(String s){runOnUiThread(()->web.evaluateJavascript("status('"+s+"')",null));}
  void fetch(int q,int n) throws Exception{
    if(file(q,n).exists())return;
    HttpURLConnection c=(HttpURLConnection)new URL("https://"+Q[q]+String.format(java.util.Locale.US,"%03d.mp3",n)).openConnection();
    c.setConnectTimeout(20000); c.setReadTimeout(30000);
    if(c.getResponseCode()!=200)throw new IOException("server");
    File t=new File(getFilesDir(),q+"_"+n+".part");
    try(InputStream in=c.getInputStream();OutputStream out=new FileOutputStream(t)){
      byte[] buf=new byte[65536];int r;while((r=in.read(buf))>0)out.write(buf,0,r);
    }
    if(!t.renameTo(file(q,n)))throw new IOException("simpan");
  }
  @JavascriptInterface public void download(int q,int from,int to){
    if(busy){say("Masih mengunduh, tunggu selesai");return;}
    busy=true;
    new Thread(()->{
      try{for(int n=from;n<=to;n++){say("Mengunduh surah "+n);fetch(q,n);}say("Unduhan selesai");}
      catch(Exception e){say("Unduhan gagal. Cek internet dan ruang penyimpanan");}
      busy=false;
    }).start();
  }
  @JavascriptInterface public void play(int q,int n){runOnUiThread(()->{
    stopNow();
    if(!file(q,n).exists()){say("Unduh dulu audio surah ini");return;}
    try{player=new MediaPlayer();player.setDataSource(file(q,n).getPath());player.prepare();player.start();say("Memutar audio");}
    catch(Exception e){file(q,n).delete();say("File rusak, unduh ulang");}
  });}
  @JavascriptInterface public void stop(){runOnUiThread(this::stopNow);}
  void stopNow(){if(player!=null){player.release();player=null;}}
  @JavascriptInterface public String times(){return Sholat.json(this);}
  @JavascriptInterface public void save(String s){Sholat.prefs(this).edit().putString("jadwal",s).apply();Sholat.schedule(this);}
  @JavascriptInterface public String get(String u){
    if(!u.startsWith("https://equran.id/api/"))return "";
    try{HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection();c.setConnectTimeout(15000);c.setReadTimeout(15000);
      try(InputStream in=c.getInputStream()){ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] b=new byte[8192];int r;while((r=in.read(b))>0)o.write(b,0,r);return o.toString("UTF-8");}
    }catch(Exception e){return "";}
  }
  @JavascriptInterface public void locate(){runOnUiThread(()->{
    if(checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION")!=0){requestPermissions(new String[]{"android.permission.ACCESS_COARSE_LOCATION","android.permission.POST_NOTIFICATIONS"},1);return;}
    LocationManager lm=(LocationManager)getSystemService(LOCATION_SERVICE);
    try{Location l=lm.getLastKnownLocation("network");
      if(l!=null)got(l); else {say("Mencari lokasi");lm.requestSingleUpdate("network",new LocationListener(){
        public void onLocationChanged(Location x){got(x);}
        public void onStatusChanged(String p,int s,Bundle b){}
        public void onProviderEnabled(String p){}
        public void onProviderDisabled(String p){}
      },null);}
    }catch(Exception e){say("Aktifkan lokasi HP");}
  });}
  void got(Location l){Sholat.prefs(this).edit().putFloat("lat",(float)l.getLatitude()).putFloat("lng",(float)l.getLongitude()).apply();web.evaluateJavascript("sholat()",null);}
  @JavascriptInterface public void alarm(boolean on){if(on&&android.os.Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},3);Sholat.prefs(this).edit().putBoolean("on",on).apply();Sholat.schedule(this);say(on?"Alarm aktif":"Alarm mati");}
  @JavascriptInterface public void pick(){startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("audio/*"),2);}
  protected void onActivityResult(int r,int c,Intent i){if(r==2&&i!=null){getContentResolver().takePersistableUriPermission(i.getData(),Intent.FLAG_GRANT_READ_URI_PERMISSION);Sholat.prefs(this).edit().putString("sound",i.getData().toString()).apply();say("Audio adzan dipilih");}}
  SensorEventListener sensor=new SensorEventListener(){long last;
    public void onSensorChanged(SensorEvent e){if(System.currentTimeMillis()-last<200)return;last=System.currentTimeMillis();
      float[] r=new float[9],o=new float[3];SensorManager.getRotationMatrixFromVector(r,e.values);SensorManager.getOrientation(r,o);
      var p=Sholat.prefs(MainActivity.this);float dec=new GeomagneticField(p.getFloat("lat",0),p.getFloat("lng",0),0,last).getDeclination();
      web.evaluateJavascript("kompas("+((Math.toDegrees(o[0])+dec+360)%360)+")",null);}
    public void onAccuracyChanged(Sensor s,int a){}};
  @JavascriptInterface public void compass(){SensorManager sm=(SensorManager)getSystemService(SENSOR_SERVICE);sm.unregisterListener(sensor);Sensor v=sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);if(v!=null)sm.registerListener(sensor,v,SensorManager.SENSOR_DELAY_UI);}
  protected void onPause(){((SensorManager)getSystemService(SENSOR_SERVICE)).unregisterListener(sensor);super.onPause();}
  public void onBackPressed(){web.evaluateJavascript("back()",v->{if(!"true".equals(v))finish();});}
  protected void onDestroy(){stopNow();super.onDestroy();}
}
