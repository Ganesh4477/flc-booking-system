package com.flc.util;

import com.flc.ui.AppContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataSeederIntegrationTest {

    @Test
    void seededContextMeetsSpecificationMinimums() {
        AppContext ctx = AppContext.seeded();

        assertTrue(ctx.exerciseRepository().count() >= 4,
                "Spec requires at least 4 exercise types");
        assertTrue(ctx.memberRepository().count() >= 10,
                "Spec requires at least 10 members");
        assertEquals(48, ctx.lessonRepository().count(),
                "Spec requires 8 weekends of 6 lessons = 48 lessons");
        assertTrue(ctx.reviewRepository().count() >= 20,
                "Spec requires at least 20 reviews");
    }

    @Test
    void highestIncomeReportRunsOnSeededData() {
        AppContext ctx = AppContext.seeded();
        var top = ctx.reportService().findMonthlyHighestIncomeExercise(1);
        assertTrue(top.isPresent(), "Expected an income leader for Month 1");
        assertTrue(top.get().totalIncome() > 0);
    }

    @Test
    void attendanceReportRunsOnSeededData() {
        AppContext ctx = AppContext.seeded();
        var rows = ctx.reportService().buildMonthlyAttendanceReport(1);
        assertFalse(rows.isEmpty());
    }
}
