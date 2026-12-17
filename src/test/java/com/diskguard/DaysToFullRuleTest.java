// check Average growth, prediction
package com.diskguard;

import com.diskguard.model.Alert;
import com.diskguard.model.AlertRule;
import com.diskguard.model.ServerSnapshot;
import com.diskguard.rules.DaysToFullRule;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DaysToFullRuleTest {
    private final DaysToFullRule rule = new DaysToFullRule();

    private AlertRule rule(int lookback, int maxDaysLeft) {
        AlertRule r = new AlertRule();
        r.setId("3");
        r.setHost("db");
        r.setType("days_to_full");
        r.setLookbackDays(lookback);
        r.setMaxDaysLeft(maxDaysLeft);
        return r;
    }

    private ServerSnapshot snap(String date, double used, double total) {
        return new ServerSnapshot(LocalDate.parse(date), "db", used, total, 10);
    }

    @Test
    void firesOnFirstDayConditionBecomesTrue() {
        // lookback 2 transitions: uses points i-2,i-1,i (3 points)
        // 100->120->140 => avg growth 20/day. on 09-03 remaining 60 => 3 days left <= 5 => fire
        List<ServerSnapshot> snaps = List.of(
                snap("2026-09-01", 100, 200),
                snap("2026-09-02", 120, 200),
                snap("2026-09-03", 140, 200),
                snap("2026-09-04", 160, 200) // still true but should NOT refire
        );
        List<Alert> alerts = rule.evaluate(rule(2, 5), snaps);
        assertEquals(1, alerts.size());
        assertEquals(LocalDate.parse("2026-09-03"), alerts.get(0).getDate());
        assertTrue(alerts.get(0).getMessage().contains("days_to_full <= 5d (2d)"));
    }

    @Test
    void doesNotFireWhenGrowthIsZeroOrNegative() {
        List<ServerSnapshot> snaps = List.of(
                snap("2026-09-01", 100, 200),
                snap("2026-09-02", 100, 200),
                snap("2026-09-03", 100, 200)
        );
        assertTrue(rule.evaluate(rule(2, 5), snaps).isEmpty());

        List<ServerSnapshot> neg = List.of(
                snap("2026-09-01", 150, 200),
                snap("2026-09-02", 140, 200),
                snap("2026-09-03", 130, 200)
        );
        assertTrue(rule.evaluate(rule(2, 5), neg).isEmpty());
    }

    @Test
    void usesLastLookbackTransitionsOnly() {
        // 4 transitions window: last 4 transitions average matters
        // 01:100,02:110,03:120,04:130,05:200(total used 190?) construct clearly
        // Use growth 10/day for first 3 transitions, then jump 60 on last transition => avg over last 4 = (190-100)/4=22.5
        List<ServerSnapshot> snaps = List.of(
                snap("2026-09-01", 100, 300),
                snap("2026-09-02", 110, 300), // +10
                snap("2026-09-03", 120, 300), // +10
                snap("2026-09-04", 130, 300), // +10
                snap("2026-09-05", 190, 300)  // +60, avg over last 4 transitions (01->05) = 22.5, remaining 110 => 4.88 days <=5 fire
        );
        List<Alert> alerts = rule.evaluate(rule(4, 5), snaps);
        assertEquals(1, alerts.size());
        assertEquals(LocalDate.parse("2026-09-05"), alerts.get(0).getDate());
    }

    @Test
    void refiresOnlyAfterConditionBecomesFalseThenTrue() {
        List<ServerSnapshot> snaps = List.of(
                snap("2026-09-01", 100, 200),
                snap("2026-09-02", 120, 200),
                snap("2026-09-03", 140, 200), // true -> fire
                snap("2026-09-04", 130, 200), // growth over last 2 transitions (02->04)= (130-120)/2=5, remaining 70 => 14 days, false (resets)
                snap("2026-09-05", 170, 200)  // avg (03->05)=(170-140)/2=15, remaining 30 => 2 days, true again -> fire
        );
        List<Alert> alerts = rule.evaluate(rule(2, 5), snaps);
        assertEquals(2, alerts.size());
        assertEquals(LocalDate.parse("2026-09-03"), alerts.get(0).getDate());
        assertEquals(LocalDate.parse("2026-09-05"), alerts.get(1).getDate());
    }
}
