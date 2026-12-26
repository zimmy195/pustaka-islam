package com.infokuari.quran;
import android.content.*;
public class Boot extends BroadcastReceiver{
  public void onReceive(Context c,Intent i){Sholat.schedule(c);}
}
