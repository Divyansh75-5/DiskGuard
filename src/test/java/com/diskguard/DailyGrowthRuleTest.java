// check Growth streak
package com.diskguard;

import com.diskguard.model.Alert;
import com.diskguard.model.AlertRule;
import com.diskguard.model.ServerSnapshot;
import com.diskguard.rules.DailyGrowthRule;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DailyGrowthRuleTest {
    private final DailyGrowthRule rule = new DailyGrowthRule();

    private AlertRule rule(double minDelta, int streakDays) {
        AlertRule r = new AlertRule();
        r.setId("2");
        r.setHost("app");
        r.setType("daily_growth_gb");
        r.setMinDeltaGb(minDelta);
        r.setStreakDays(streakDays);
        return r;
    }

    private ServerSnapshot snap(String date, double used) {
        return new ServerSnapshot(LocalDate.parse(date), "app", used, 1000, 50);
    }

    @Test
    void firesOnDayStreakCompletes() {
        List<ServerSnapshot> snaps = List.of(
                snap("2026-09-01", 100),
                snap("2026-09-02", 140), // +40 (day1 of streak)
                snap("2026-09-03", 180)  // +40 (day2) -> fire here
        );
        List<Alert> alerts = rule.evaluate(rule(40, 2), snaps);
        assertEquals(1, alerts.size());
        assertEquals(LocalDate.parse("2026-09-03"), alerts.get(0).getDate());
        assertTrue(alerts.get(0).getMessage().contains("daily_growth_gb >= 40GB (2d)"));
    }

    @Test
    void doesNotRefireWhileStreakRemainsActive() {
        List<ServerSnapshot> snaps = List.of(
                snap("2026-09-01", 100),
                snap("2026-09-02", 140),
                snap("2026-09-03", 180), // fire
                snap("2026-09-04", 220), // still qualifying, but must NOT refire
                snap("2026-09-05", 260)  // still qualifying
        );
        List<Alert> alerts = rule.evaluate(rule(40, 2), snaps);
        assertEquals(1, alerts.size());
        assertEquals(LocalDate.parse("2026-09-03"), alerts.get(0).getDate());
    }

    @Test
    void brokenStreakResetsAndCanFireAgain() {
        List<ServerSnapshot> snaps = List.of(
                snap("2026-09-01", 100),
                snap("2026-09-02", 140),
                snap("2026-09-03", 180), // fire
                snap("2026-09-04", 190), // +10 break
                snap("2026-09-05", 230), // +40 (new streak day1)
                snap("2026-09-06", 270)  // +40 (new streak day2) -> fire again
        );
        List<Alert> alerts = rule.evaluate(rule(40, 2), snaps);
        assertEquals(2, alerts.size());
        assertEquals(LocalDate.parse("2026-09-03"), alerts.get(0).getDate());
        assertEquals(LocalDate.parse("2026-09-06"), alerts.get(1).getDate());
    }

    @Test
    void negativeGrowthBreaksStreak() {
        List<ServerSnapshot> snaps = List.of(
                snap("2026-09-01", 100),
                snap("2026-09-02", 140),
                snap("2026-09-03", 120), // negative growth
                snap("2026-09-04", 160)
        );
        assertTrue(rule.evaluate(rule(40, 2), snaps).isEmpty());
    }

    @Test
    void nonConsecutiveCalendarDayBreaksStreak() {
        List<ServerSnapshot> snaps = List.of(
                snap("2026-09-01", 100),
                snap("2026-09-02", 140), // +40 day1
                // missing 2026-09-03
                snap("2026-09-04", 180)  // +40 but not consecutive day from 09-02
        );
        // streak should not complete because of missing day
        assertTrue(rule.evaluate(rule(40, 2), snaps).isEmpty());
    }
}
