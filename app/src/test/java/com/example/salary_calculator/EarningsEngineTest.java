package com.example.salary_calculator;

import static org.junit.Assert.assertEquals;

import com.example.salary_calculator.calc.EarningsEngine;
import com.example.salary_calculator.calc.SalaryConfig;
import com.example.salary_calculator.calc.WorkDayRule;
import com.example.salary_calculator.calc.WorkScheduleType;

import org.junit.Test;

import java.util.Calendar;

public class EarningsEngineTest {

    @Test
    public void sunday_singleRest_workedSecondsIsZero() {
        WorkDayRule rule = WorkDayRule.of(8, 30, 12, 0, 13, 30, 18, 0);
        SalaryConfig config = new SalaryConfig(21750, 26, 8, rule, WorkScheduleType.SINGLE_REST);
        EarningsEngine engine = new EarningsEngine(config);

        // 2026年12月13日是周日
        Calendar sunday = Calendar.getInstance();
        sunday.set(2026, Calendar.DECEMBER, 13, 15, 0, 0);

        assertEquals(0L, engine.getTodayWorkedSeconds(sunday));
    }
}
