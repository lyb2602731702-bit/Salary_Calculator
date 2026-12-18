package com.example.salary_calculator;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.salary_calculator.calc.WorkScheduleType;
import com.example.salary_calculator.databinding.ActivitySettingsBinding;

public class SettingsActivity extends AppCompatActivity {
    private ActivitySettingsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        EdgeToEdge.enable(this);
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        loadSettings();
        setupSaveButton();
        setupTimePicker(binding.tvStart);
        setupTimePicker(binding.tvLunchStart);
        setupTimePicker(binding.tvLunchEnd);
        setupTimePicker(binding.tvEnd);
        setupSchedulePicker(binding.tvSchedule);
    }

    /**进设置页时*/
    private void loadSettings() {
        SharedPreferences sp = getSharedPreferences("salary_settings", MODE_PRIVATE);
        String start = sp.getString("start", "8:30");
        String lunchStart = sp.getString("lunch_start", "12:00");
        String lunchEnd = sp.getString("lunch_end", "13:30");
        String end = sp.getString("end", "18:00");
        String pay = sp.getString("pay", "8000");
        String work = sp.getString("work", "26");
        binding.tvStart.setText(start);
        binding.tvLunchStart.setText(lunchStart);
        binding.tvLunchEnd.setText(lunchEnd);
        binding.tvEnd.setText(end);
        binding.etMonthSalary.setText(pay);
        binding.etMonthWorking.setText(work);
        refreshDailyHours();

        String typeStr = sp.getString("schedule_type","SINGLE_REST");
        WorkScheduleType type = WorkScheduleType.valueOf(typeStr);
        //英文转枚举
        if (type == WorkScheduleType.DOUBLE_REST) {
            binding.tvSchedule.setText("双休");
        } else if (type == WorkScheduleType.BIG_SMALL_WEEK) {
            binding.tvSchedule.setText("大小周");
        } else {
            binding.tvSchedule.setText("单休");
        }
    }

    /**
     * 点击弹出时间选择器
     */
    private void setupTimePicker(TextView target) {
        target.setOnClickListener(v -> {
                    // 1) 先读当前显示的 "8:30"，拆成小时、分钟，当作滚轮初始位置
                    String text = target.getText().toString().trim();
                    String[] parts = text.split(":");
                    int hour = Integer.parseInt(parts[0]);
                    int minute = Integer.parseInt(parts[1]);
                    // 2) 弹出系统时间选择器
                    new android.app.TimePickerDialog(
                            this,

                            //(view,hourOfDay,minute1) -> {}：Lambda，时间选中回调
                            (view, hourOfDay, minute1) -> {

                                // 3) 用户选完：拼回 "8:30" 显示到 TextView
                                String newText = hourOfDay + ":" + String.format("%02d", minute1);

                                // 上面分钟用了补零；小时你也可以同样补零，先能跑即可
                                target.setText(newText);
                                // 任何时间改动后，重新计算每日工作小时
                                refreshDailyHours();
                            },
                            hour,
                            minute,
                            true// true = 24 小时制
                    ).show();
                }
        );
    }

    /**
     * 点击弹出选择框
     */
    private void setupSchedulePicker(TextView target) {
        target.setOnClickListener(v -> {
                    String[] names = {"双休", "单休", "大小周"};
                    WorkScheduleType[] types = {
                            WorkScheduleType.DOUBLE_REST,
                            WorkScheduleType.SINGLE_REST,
                            WorkScheduleType.BIG_SMALL_WEEK,
                    };
                        String current = target.getText().toString().trim();
                        // 先找出当前文字对应下标：如果等于 names[i] 就记住 i，找不到默认 1（单休）
                        int checked = 1;
                        for (int i = 0; i < names.length;i++){
                            if (names[i].equals(current)){
                                checked = i;
                            }
                        }
                        new android.app.AlertDialog.Builder(this)
                                .setTitle("选择工作制度")
                                //① 选项列表② 默认选中第几项（下标）③ 用户点选项后的回调接口；
                                .setSingleChoiceItems(names,checked,(dialog,which) ->{
                                    target.setText(names[which]);
                                    // 切换工作制时，自动填入推荐的月工作天数（仍允许手动改）
                                    if (types[which] == WorkScheduleType.DOUBLE_REST) {
                                        binding.etMonthWorking.setText("21.75");
                                    } else if (types[which] == WorkScheduleType.BIG_SMALL_WEEK) {
                                        binding.etMonthWorking.setText("24");
                                    } else {
                                        binding.etMonthWorking.setText("26");
                                    }
                                    dialog.dismiss();
                                }).show();
                }
        );
    }

    /**保存按钮*/
    private void setupSaveButton() {
        SharedPreferences sp = getSharedPreferences("salary_settings", MODE_PRIVATE);
        binding.btnSave.setOnClickListener(v -> {
                    String start = binding.tvStart.getText().toString().trim();
                    String lunchStart = binding.tvLunchStart.getText().toString().trim();
                    String lunchEnd = binding.tvLunchEnd.getText().toString().trim();
                    String end = binding.tvEnd.getText().toString().trim();
                    String pay = binding.etMonthSalary.getText().toString().trim();
                    String work = binding.etMonthWorking.getText().toString().trim();
                    //将中文翻译成键值
                    String currentName = binding.tvSchedule.getText().toString().trim();
                    String[] names = {"双休","单休","大小周"};
                    WorkScheduleType[] types = {WorkScheduleType.DOUBLE_REST,WorkScheduleType.SINGLE_REST,WorkScheduleType.BIG_SMALL_WEEK};
                    //默认单休
                    WorkScheduleType scheduleType = WorkScheduleType.SINGLE_REST;
                    for (int i = 0;i < names.length; i++){
                        if(names[i].equals(currentName)){
                            scheduleType = types[i];
                            break;
                        }
                    }

                    if (!isValidTime(start)
                            || !isValidTime(lunchStart)
                            || !isValidTime(lunchEnd)
                            || !isValidTime(end)
                    ) {
                        Toast.makeText(this, "时间格式请用 8:30", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    // 拿到SP编辑器，批量存入6组键值
                    sp.edit()
                            .putString("start", start)
                            .putString("lunch_start", lunchStart)
                            .putString("lunch_end", lunchEnd)
                            .putString("end", end)
                            .putString("pay", pay)
                            .putString("work", work)
                            .putString("schedule_type",scheduleType.name())
                            .apply();   // 异步写入，常用这个
                    finish();
                }
        );
    }

    /** 根据当前选择的四个时间点，计算每天实际工作小时并显示（下班-上班-午休） */
    private void refreshDailyHours() {
        int startSec = parseTimeToSecond(binding.tvStart.getText().toString().trim());
        int lunchStartSec = parseTimeToSecond(binding.tvLunchStart.getText().toString().trim());
        int lunchEndSec = parseTimeToSecond(binding.tvLunchEnd.getText().toString().trim());
        int endSec = parseTimeToSecond(binding.tvEnd.getText().toString().trim());
        double hours = ((lunchStartSec - startSec) + (endSec - lunchEndSec)) / 3600.0;
        // 去掉多余的 0：例如 8.0 显示为 8，7.5 显示为 7.5
        binding.etDayWorking.setText(new java.text.DecimalFormat("0.##").format(hours));
    }

    private int parseTimeToSecond(String text) {
        String[] parts = text.split(":");
        int h = Integer.parseInt(parts[0]);
        int m = Integer.parseInt(parts[1]);
        return h * 3600 + m * 60;
    }

    private boolean isValidTime(String text) {
        String[] parts = text.split(":");
        if (parts.length != 2) return false;
        try {
            int h = Integer.parseInt(parts[0]);
            int m = Integer.parseInt(parts[1]);
            return h >= 0 && h <= 23 && m >= 0 && m <= 59;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
