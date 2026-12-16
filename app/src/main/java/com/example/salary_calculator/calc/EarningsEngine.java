package com.example.salary_calculator.calc;

import java.util.Calendar;

public class EarningsEngine {
    private final SalaryConfig config;

    public EarningsEngine(SalaryConfig config){
        this.config = config;
    }

    /** 有多少秒 */
    public double getWorkSecondsPerMonth(){
        double days = config.getWorkDaysPerMonth();
        double hours = config.getHoursPerDay();
        return days * hours * 3600L;
    }

    /** 每秒值多少钱 */
    private double getSalaryPerSecond(){
        double monthSalary = config.getMonthlySalary();
        double totalSeconds = getWorkSecondsPerMonth();
        return monthSalary / totalSeconds;
    }

    /** 已工作 赚了多少钱 */
    public double getEarnedAmount(long workedSeconds) {
        if (workedSeconds<0){
            return 0;
        }
        double  playSecond = getSalaryPerSecond();
        return workedSeconds * playSecond;
    }


    /** 获取今天工作了多少秒*/
    public long getTodayWorkedSeconds(Calendar now){
        if (!isWorkDay(now))return 0;
        int hour = now.get(Calendar.HOUR_OF_DAY);
        int minute = now.get(Calendar.MINUTE);
        int second = now.get(Calendar.SECOND);
        //当前时刻距离今天0点的总秒
        long currentSec = hour * 3600 + minute * 60 + second;

        //固定基准
        WorkDayRule rule = config.getWorkDayRule();
        long startWork = rule.getStartSecond();
        long lunchStart = rule.getLunchStartSecond();
        long lunchEnd = rule.getLunchEndSecond();
        long endWork = rule.getEndSecond();

        if(currentSec < startWork){
            return 0;
        }
        if(currentSec >= endWork){
            return (lunchStart - startWork) + (endWork - lunchEnd);
        }
        if(currentSec <= lunchStart){
            return currentSec - startWork;
        }
        if(currentSec <lunchEnd){
            return lunchStart - startWork;
        }
        //上午工作时间
        long morningWork = lunchStart - startWork;
        //下午工作时间
        long afternoonWork = currentSec - lunchEnd;
        return morningWork + afternoonWork;
    }

    /** 通用核心：当前时刻到「目标秒数」还差多少秒 */
    private long getSecondsUntil(long targetSecond,Calendar now){
        int hour = now.get(Calendar.HOUR_OF_DAY);
        int minute = now.get(Calendar.MINUTE);
        int second = now.get(Calendar.SECOND);
        long currentSec = hour *3600 + minute * 60 + second;
        long secDiff = targetSecond - currentSec;
        if(secDiff<0){
            return 0;
        }
        return secDiff;
    }
    /** 距下班 */
    public long getClosingTime(Calendar now) {
        long endWork = config.getWorkDayRule().getEndSecond();
        return getSecondsUntil(endWork,now);
    }
    /** 距上班 */
    public long getStartWorkCountdown(Calendar now){
        long startWork = config.getWorkDayRule().getStartSecond();
        return getSecondsUntil(startWork,now);
    }
    /**今天是否上班*/
    public boolean isWorkDay(Calendar day){
        int dayOfWeek = day.get(Calendar.DAY_OF_WEEK);
        switch (config.getScheduleType()){
            case DOUBLE_REST:
                if (dayOfWeek == Calendar.SATURDAY || dayOfWeek ==Calendar.SUNDAY){
                    return false;
                }
                return true;
            case SINGLE_REST:
                if(dayOfWeek == Calendar.SUNDAY){
                    return false;
                }
                return true;
            case BIG_SMALL_WEEK:
                return true;
            default:
                return true;
        }
    }
    //上班时间
    public long getStartWorkSecond(){
        return config.getWorkDayRule().getStartSecond();
    }

    public long getEndWorkSecond(){
        return config.getWorkDayRule().getEndSecond();
    }


}
