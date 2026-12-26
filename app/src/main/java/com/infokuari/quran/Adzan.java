package com.infokuari.quran;
import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.os.IBinder;
public class Adzan extends Service{
  MediaPlayer p;
  public IBinder onBind(Intent i){return null;}
  public int onStartCommand(Intent i,int f,int id){
    if(i==null||"stop".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
    getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("a","Adzan",NotificationManager.IMPORTANCE_HIGH));
    PendingIntent stop=PendingIntent.getService(this,9,new Intent(this,Adzan.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
    startForeground(1,new Notification.Builder(this,"a").setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("Waktu "+i.getStringExtra("n")).setContentText("Ketuk untuk berhenti").setContentIntent(stop).build());
    if(p!=null)p.release();
    String s=Sholat.prefs(this).getString("sound",null);
    Uri u=s!=null?Uri.parse(s):RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
    try{p=new MediaPlayer();p.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());android.content.res.AssetFileDescriptor afd=null;
      if(s==null)try{afd=getAssets().openFd("adzan.mp3");}catch(java.io.IOException x){}
      if(afd!=null){p.setDataSource(afd.getFileDescriptor(),afd.getStartOffset(),afd.getLength());afd.close();}else p.setDataSource(this,u);p.setOnCompletionListener(x->stopSelf());p.prepare();p.start();}catch(Exception e){stopSelf();}
    return START_NOT_STICKY;
  }
  public void onDestroy(){if(p!=null)p.release();}
}