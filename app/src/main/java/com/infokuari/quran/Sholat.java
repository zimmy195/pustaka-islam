package com.infokuari.quran;
import android.app.*;
import android.content.*;
import java.util.*;
import org.json.*;
public class Sholat{
  static final String[] NAMA={"subuh","dzuhur","ashar","maghrib","isya"};
  static SharedPreferences prefs(Context c){return c.getSharedPreferences("p",0);}
  static String json(Context c){
    SharedPreferences p=prefs(c);if(!p.contains("lat"))return "{}";
    double la=Math.toRadians(p.getFloat("lat",0)),d=Math.toRadians(39.8262-p.getFloat("lng",0));
    double b=Math.toDegrees(Math.atan2(Math.sin(d),Math.cos(la)*Math.tan(Math.toRadians(21.4225))-Math.sin(la)*Math.cos(d)));
    return "{\"qibla\":"+Math.round((b+360)%360)+"}";
  }
  static void schedule(Context c){
    SharedPreferences p=prefs(c);AlarmManager am=c.getSystemService(AlarmManager.class);
    Intent i=new Intent(c,Alarm.class);
    PendingIntent old=PendingIntent.getBroadcast(c,0,i,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);am.cancel(old);
    if(!p.getBoolean("on",false))return;
    try{JSONObject all=new JSONObject(p.getString("jadwal","{}"));
      Calendar d=Calendar.getInstance();long now=System.currentTimeMillis()+60000;
      for(int k=0;k<2;k++,d.add(Calendar.DATE,1)){
        JSONObject h=all.optJSONObject(String.format(Locale.US,"%1$tY-%1$tm-%1$td",d));if(h==null)continue;
        for(String n:NAMA){String[] w=h.getString(n).split(":");Calendar t=(Calendar)d.clone();
          t.set(Calendar.HOUR_OF_DAY,Integer.parseInt(w[0]));t.set(Calendar.MINUTE,Integer.parseInt(w[1]));t.set(Calendar.SECOND,0);
          if(t.getTimeInMillis()>now){
            PendingIntent pi=PendingIntent.getBroadcast(c,0,i.putExtra("n",n),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(t.getTimeInMillis(),pi),pi);return;}
        }
      }
    }catch(JSONException|SecurityException e){}
  }
}
