package com.infokuari.quran;
import android.content.*;
public class Alarm extends BroadcastReceiver{
  public void onReceive(Context c,Intent i){c.startForegroundService(new Intent(c,Adzan.class).putExtra("n",i.getStringExtra("n")));Sholat.schedule(c);}
}
