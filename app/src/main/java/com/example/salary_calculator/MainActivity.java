package com.example.salary_calculator;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.salary_calculator.calc.EarningsEngine;
import com.example.salary_calculator.calc.SalaryConfig;
import com.example.salary_calculator.calc.WorkDayRule;
import com.example.salary_calculator.calc.WorkScheduleType;
import com.example.salary_calculator.databinding.ActivityMainBinding;

import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private EarningsEngine engine;
    //工作时间
    private long workedSeconds = 0;
    private  final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        startTicking();
        init();

    }

    private void init(){
        binding.btnSettings.setOnClickListener(v ->{
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
        Intent serviceIntent = new Intent(this,SalaryService.class);
        androidx.core.content.ContextCompat.startForegroundService(this,serviceIntent);
    }

    /**
     * 从 SharedPreferences 读出最新上下班时间，重建 EarningsEngine。
     * <p>
     * 调用时机：放在 {@link #onResume()}。
     * 首次打开顺序是 onCreate → onResume，所以冷启动也会在这里加载配置；
     * 从设置页返回时不会再走 onCreate，但会再走 onResume，因此能立刻用上新时间。
     * 不要在这里调用 startTicking()，否则会开多个每秒循环。
     */
    private void reloadEngine(){
        SharedPreferences sp = getSharedPreferences("salary_settings", MODE_PRIVATE);

        String start = sp.getString("start", "8:30");
        String lunchStart = sp.getString("lunch_start", "12:00");
        String lunchEnd = sp.getString("lunch_end", "13:30");
        String end = sp.getString("end", "18:00");
        String pay = sp.getString("pay","8000");
        String work = sp.getString("work","26");

        String typeStr = sp.getString("schedule_type", "SINGLE_REST");
        WorkScheduleType scheduleType = WorkScheduleType.valueOf(typeStr);

        double monthlySalary = Double.parseDouble(pay);
        double workDaysPerMonth = Double.parseDouble(work);

        int[] startHM = parseHourMinute(start);
        int[] lunchStartHM = parseHourMinute(lunchStart);
        int[] lunchEndHM = parseHourMinute(lunchEnd);
        int[] endHM = parseHourMinute(end);

        WorkDayRule rule = WorkDayRule.of(
                startHM[0], startHM[1],
                lunchStartHM[0], lunchStartHM[1],
                lunchEndHM[0], lunchEndHM[1],
                endHM[0], endHM[1]
        );
        //把配置交给引擎
        SalaryConfig config = new SalaryConfig(monthlySalary,workDaysPerMonth,rule, scheduleType);
        engine = new EarningsEngine(config);
    }

    /** 刷新今日已赚金额和倒计时显示 */
    private void updateEarnedText(){
        //更新收入
        double money = engine.getEarnedAmount(workedSeconds);
        String moneyText = String.format(Locale.CHINA,"¥%.2f",money);
        binding.tvEarned.setText(moneyText);
        // 更新倒计时
        Calendar now = Calendar.getInstance();
        int hour = now.get(Calendar.HOUR_OF_DAY);  // 0~23
        int minute = now.get(Calendar.MINUTE);
        int second = now.get(Calendar.SECOND);
        long currentSec = hour * 3600 + minute * 60 + second;

        long start = engine.getStartWorkSecond();
        long end = engine.getEndWorkSecond();
        long totalSeconds;
        if (start > currentSec){
            binding.tvCountdownLabel.setText("距离上班");
            totalSeconds = engine.getStartWorkCountdown(now);
        }
        else if (currentSec < end){
            binding.tvCountdownLabel.setText("距离下班");
            totalSeconds = engine.getClosingTime(now);
        }
        else {
            binding.tvCountdownLabel.setText("下班咯");
            totalSeconds = 0;
        }
        int h = (int)(totalSeconds /3600);
        int m = (int)((totalSeconds % 3600) / 60);
        int s = (int)(totalSeconds % 60);
        String closingText = String.format(Locale.CHINA,"%02d:%02d:%02d",h,m,s);
        binding.tvCountdown.setText(closingText);
    }

    /** 文字循环*/
    private void startTicking(){
        handler.post(new Runnable() {
            @Override
            public void run() {
                //1.秒数 +1
                Calendar now = Calendar.getInstance();
                workedSeconds = engine.getTodayWorkedSeconds(now);
                //2.更新ui文字
                updateEarnedText();
                //3.执行1000ms，循环
                handler.postDelayed(this,1000);
            }
        });
    }
    /**
    * 将sp中的时间用分割成小时和分钟位
    */
    private int[] parseHourMinute(String text){
        String[] parts = text.split(":");
        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);
        return new int[]{hour,minute};
    }
    @Override
    protected void onResume(){
        super.onResume();
        reloadEngine();
    }

    @Override
    protected void onDestroy(){
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
