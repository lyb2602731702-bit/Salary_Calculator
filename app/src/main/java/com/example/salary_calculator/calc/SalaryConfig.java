package com.example.salary_calculator.calc;

public class SalaryConfig {
    private final double monthlySalary;   // 月薪，元
    private final double workDaysPerMonth; // 如 21.75
    private final WorkDayRule workDayRule;
    private final WorkScheduleType scheduleType;

    /**
     * 构造薪资配置
     * @param monthlySalary 月薪，单位元
     * @param workDaysPerMonth 每月计薪工作日
     * @param workDayRule 一天的上下班/午休规则
     * @param scheduleType 单休双休大小周
     */
    public SalaryConfig(double monthlySalary, double workDaysPerMonth, WorkDayRule workDayRule,WorkScheduleType scheduleType) {
        this.monthlySalary = monthlySalary;
        this.workDaysPerMonth = workDaysPerMonth;
        this.workDayRule = workDayRule;
        this.scheduleType = scheduleType;
    }

    /** 月薪*/
    public double getMonthlySalary(){
        return monthlySalary;
    }
    /** 月工作天数*/
    public double getWorkDaysPerMonth(){
        return workDaysPerMonth;
    }
    /** 日工作小时数：由作息规则自动算出（如 8.0），不再单独手填，避免和上下班时间不一致 */
    public double getHoursPerDay(){
        return workDayRule.getWorkSecondsPerDay() / 3600.0;
    }
    /**工作作息*/
    public WorkDayRule getWorkDayRule(){return workDayRule;}

    /** 周工作制*/
    public WorkScheduleType getScheduleType() {
        return scheduleType;
    }
}
