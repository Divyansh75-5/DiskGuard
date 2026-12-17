// check Threshold, hysteresis
package com.diskguard;

import com.diskguard.model.Alert;
import com.diskguard.model.AlertRule;
import com.diskguard.model.ServerSnapshot;
import com.diskguard.rules.UtilizationRule;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UtilizationRuleTest {
    private final UtilizationRule rule = new UtilizationRule();

    private AlertRule rule(double threshold, double hysteresis) {
        AlertRule r = new AlertRule();
        r.setId("1");
        r.setHost("h1");
        r.setType("utilization_pct");
        r.setThresholdPct(threshold);
        r.setHysteresisPct(hysteresis);
        return r;
    }

    private ServerSnapshot snap(String date, double used, double total) {
        return new ServerSnapshot(LocalDate.parse(date), "h1", used, total, 0);
    }

    @Test
    void firesWhenAtOrAboveThreshold() {
        List<ServerSnapshot> snaps = List.of(
                snap("2026-09-01", 84, 100),
                snap("2026-09-02", 85, 100),
                snap("2026-09-03", 90, 100)
        );
        List<Alert> alerts = rule.evaluate(rule(85, 3), snaps);
        assertEquals(1, alerts.size());
        assertEquals(LocalDate.parse("2026-09-02"), alerts.get(0).getDate());
    }

    @Test
    void doesNotRefireWhileActiveAndResetsOnlyStrictlyBelow() {
        // threshold 85, hysteresis 3 => reset only when < 82
        List<ServerSnapshot> snaps = List.of(
                snap("2026-09-01", 86, 100), // fire
                snap("2026-09-02", 83, 100), // still active (not strictly below 82)
                snap("2026-09-03", 82, 100), // still active (equal to 82, NOT strictly below)
                snap("2026-09-04", 81.9, 100), // resets (strictly below 82)
                snap("2026-09-05", 85, 100)  // fires again
        );
        List<Alert> alerts = rule.evaluate(rule(85, 3), snaps);
        assertEquals(2, alerts.size());
        assertEquals(LocalDate.parse("2026-09-01"), alerts.get(0).getDate());
        assertEquals(LocalDate.parse("2026-09-05"), alerts.get(1).getDate());
    }

    @Test
    void noAlertWhenNeverReachesThreshold() {
        List<ServerSnapshot> snaps = List.of(snap("2026-09-01", 10, 100), snap("2026-09-02", 84.9, 100));
        assertTrue(rule.evaluate(rule(85, 3), snaps).isEmpty());
    }
}
