//Sorting, host isolation check krti h
package com.diskguard;

import com.diskguard.model.Alert;
import com.diskguard.model.AlertRule;
import com.diskguard.model.ServerSnapshot;
import com.diskguard.service.AlertEngine;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AlertEngineTest {
    @Test
    void sortsByDateThenRuleIdAndIsolatesHosts() {
        ServerSnapshot a1 = new ServerSnapshot(LocalDate.parse("2026-09-02"), "hostA", 90, 100, 10);
        ServerSnapshot a0 = new ServerSnapshot(LocalDate.parse("2026-09-01"), "hostA", 10, 100, 10);
        ServerSnapshot b1 = new ServerSnapshot(LocalDate.parse("2026-09-02"), "hostB", 95, 100, 10);

        AlertRule r2 = rule("2", "hostA", "utilization_pct", 85.0, 3.0);
        AlertRule r1 = rule("1", "hostB", "utilization_pct", 85.0, 3.0);

        List<Alert> alerts = new AlertEngine().evaluate(List.of(a1, a0, b1), List.of(r2, r1));
        assertEquals(2, alerts.size());
        // same date 2026-09-02 -> rule id 1 then 2
        assertEquals("1", alerts.get(0).getRuleId());
        assertEquals("hostB", alerts.get(0).getHost());
        assertEquals("2", alerts.get(1).getRuleId());
        assertEquals("hostA", alerts.get(1).getHost());
    }

    @Test
    void noAlertsWhenNoRuleFires() {
        ServerSnapshot s = new ServerSnapshot(LocalDate.parse("2026-09-01"), "hostA", 10, 100, 10);
        AlertRule r = rule("1", "hostA", "utilization_pct", 85.0, 3.0);
        assertTrue(new AlertEngine().evaluate(List.of(s), List.of(r)).isEmpty());
    }

    @Test
    void ruleForMissingHostProducesNothing() {
        ServerSnapshot s = new ServerSnapshot(LocalDate.parse("2026-09-01"), "hostA", 90, 100, 10);
        AlertRule r = rule("1", "hostB", "utilization_pct", 85.0, 3.0);
        assertTrue(new AlertEngine().evaluate(List.of(s), List.of(r)).isEmpty());
    }

    @Test
    void unsortedSnapshotsAreHandled() {
        // give engine unsorted input; it should sort per host
        ServerSnapshot d3 = new ServerSnapshot(LocalDate.parse("2026-09-03"), "h", 90, 100, 0);
        ServerSnapshot d1 = new ServerSnapshot(LocalDate.parse("2026-09-01"), "h", 90, 100, 0);
        ServerSnapshot d2 = new ServerSnapshot(LocalDate.parse("2026-09-02"), "h", 50, 100, 0); // drops below reset
        AlertRule r = rule("1", "h", "utilization_pct", 85.0, 3.0);
        List<Alert> alerts = new AlertEngine().evaluate(List.of(d3, d1, d2), List.of(r));
        // chronological: d1 fires, d2 resets (50 < 82), d3 fires again
        assertEquals(2, alerts.size());
        assertEquals(LocalDate.parse("2026-09-01"), alerts.get(0).getDate());
        assertEquals(LocalDate.parse("2026-09-03"), alerts.get(1).getDate());
    }

    private AlertRule rule(String id, String host, String type, Double threshold, Double hysteresis) {
        AlertRule r = new AlertRule();
        r.setId(id); r.setHost(host); r.setType(type);
        r.setThresholdPct(threshold); r.setHysteresisPct(hysteresis);
        return r;
    }
}
