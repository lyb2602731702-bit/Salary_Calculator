package com.example.salary_calculator;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.IBinder;

public class SalaryService extends Service {
    @Override
    public IBinder onBind(Intent intent){
        return null;// 咱们用"启动式服务"，不需要和 Activity 绑定通信
    }
    @Override
    public int onStartCommand(Intent intent,int flags,int startId){
        String channelId = "salary_channel";
        // 安卓 8.0（API 26）以后，必须先注册通知渠道
//        "如果这台手机的系统 ≥ 安卓 8.0，左边 Build.VERSION.SDK_INT：当前这台手机运行的安卓版本号，Build.VERSION_CODES.O：谷歌定义好的常量，值就是 26（O 代表安卓 8.0 的代号 Oreo 奥利奥）
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "薪资实时计算",
                    NotificationManager.IMPORTANCE_LOW // 低重要性：不弹窗、不响铃，只在通知栏安静挂着
            );
            // 从系统拿到通知管家，注册渠道
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
        // 3.构造一条通知
        Notification notification = new Notification.Builder(this,channelId)
                .setContentTitle("今日已赚") //通知大标题
                .setContentText("计算中...") //通知内容
                // 通知小图标必须是透明底的单色剪影，不能用彩色大图
                .setSmallIcon(R.drawable.ic_stat_salary)
                // 下拉通知左侧大图可以用彩色硬币
                .setLargeIcon(BitmapFactory.decodeResource(getResources(), R.drawable.app_icon))
                .build();
        //4.关键一步：告诉系统“我要转为前台服务”
        startForeground(1,notification);
        return START_STICKY;
    }


}
