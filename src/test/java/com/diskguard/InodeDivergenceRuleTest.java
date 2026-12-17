//check Inode gap
package com.diskguard;

import com.diskguard.model.Alert;
import com.diskguard.model.AlertRule;
import com.diskguard.model.ServerSnapshot;
import com.diskguard.rules.InodeDivergenceRule;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InodeDivergenceRuleTest {
    private final InodeDivergenceRule rule = new InodeDivergenceRule();

    private AlertRule rule(double minGap) {
        AlertRule r = new AlertRule();
        r.setId("4");
        r.setHost("app");
        r.setType("inode_divergence");
        r.setMinGapPct(minGap);
        return r;
    }

    private ServerSnapshot snap(String date, double used, double total, double inodePct) {
        return new ServerSnapshot(LocalDate.parse(date), "app", used, total, inodePct);
    }

    @Test
    void firesOnFirstDayAfterBeingBelow() {
        // disk util = used/total*100
        List<ServerSnapshot> snaps = List.of(
                snap("2026-09-01", 50, 100, 60),  // gap 10 < 25 (below)
                snap("2026-09-02", 50, 100, 80),  // gap 30 >= 25 and prev below -> fire
                snap("2026-09-03", 50, 100, 90)   // gap 40 but prev was not below -> no fire
        );
        List<Alert> alerts = rule.evaluate(rule(25), snaps);
        assertEquals(1, alerts.size());
        assertEquals(LocalDate.parse("2026-09-02"), alerts.get(0).getDate());
    }

    @Test
    void doesNotFireOnFirstSnapshotEvenIfAboveThreshold() {
        // Spec says "after being below ... the previous day" - first day has no previous below
        List<ServerSnapshot> snaps = List.of(
                snap("2026-09-01", 50, 100, 90), // gap 40 but no previous day below
                snap("2026-09-02", 50, 100, 90)
        );
        assertTrue(rule.evaluate(rule(25), snaps).isEmpty());
    }

    @Test
    void firesAgainAfterDroppingBelowThenCrossing() {
        List<ServerSnapshot> snaps = List.of(
                snap("2026-09-01", 50, 100, 60),  // below
                snap("2026-09-02", 50, 100, 80),  // fire
                snap("2026-09-03", 50, 100, 60),  // below again
                snap("2026-09-04", 50, 100, 76)   // fire again
        );
        List<Alert> alerts = rule.evaluate(rule(25), snaps);
        assertEquals(2, alerts.size());
        assertEquals(LocalDate.parse("2026-09-02"), alerts.get(0).getDate());
        assertEquals(LocalDate.parse("2026-09-04"), alerts.get(1).getDate());
    }
}
