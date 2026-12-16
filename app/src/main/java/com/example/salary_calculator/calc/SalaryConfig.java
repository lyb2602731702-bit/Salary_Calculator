package com.example.salary_calculator.calc;

public class SalaryConfig {
    private final double monthlySalary;   // 月薪，元
    private final double workDaysPerMonth; // 如 21.75
    private final double hoursPerDay;      // 如 8.0
    private final WorkDayRule workDayRule;
    private final WorkScheduleType scheduleType;

    /**
     * 构造薪资配置
     * @param monthlySalary 月薪，单位元
     * @param workDaysPerMonth 每月计薪工作日
     * @param hoursPerDay 每日工作小时
     * @param workDayRule 一天的上下班/午休规则
     * @param scheduleType 单休双休大小周
     */
    public SalaryConfig(double monthlySalary, double workDaysPerMonth, double hoursPerDay,WorkDayRule workDayRule,WorkScheduleType scheduleType) {
        this.monthlySalary = monthlySalary;
        this.workDaysPerMonth = workDaysPerMonth;
        this.hoursPerDay = hoursPerDay;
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
    /** 日工作小时数*/
    public double getHoursPerDay(){
        return hoursPerDay;
    }
    /**工作作息*/
    public WorkDayRule getWorkDayRule(){return workDayRule;}

    /** 周工作制*/
    public WorkScheduleType getScheduleType() {
        return scheduleType;
    }
}
