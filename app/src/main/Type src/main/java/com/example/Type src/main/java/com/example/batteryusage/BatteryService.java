package com.example.batteryusage;
import android.app.Service;
import android.content.Intent;
import android.os.BatteryManager;
import android.os.IBinder;
public class BatteryService extends Service {
@Override
public IBinder onBind(Intent intent) {
return null;
}
@Override
public int onStartCommand(Intent intent, int flags, int startId) {
BatteryManager bm = (BatteryManager) getSystemService(BATTERY_SERVICE);
if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
int level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
}
return START_STICKY;
}
}
