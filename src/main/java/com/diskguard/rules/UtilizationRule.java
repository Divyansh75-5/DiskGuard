package com.diskguard.rules;

import com.diskguard.model.Alert;
import com.diskguard.model.AlertRule;
import com.diskguard.model.ServerSnapshot;

import java.util.ArrayList;
import java.util.List;

public class UtilizationRule implements RuleEvaluator {
    @Override
    public String type() { return "utilization_pct"; }

    @Override
    public List<Alert> evaluate(AlertRule rule, List<ServerSnapshot> hostSnapshots) {
        List<Alert> alerts = new ArrayList<>();
        boolean active = false; // has fired and not yet reset by hysteresis
        double threshold = rule.getThresholdPct();
        double hysteresis = rule.getHysteresisPct();
        double resetBelow = threshold - hysteresis; // reset when strictly below this

        for (ServerSnapshot s : hostSnapshots) {
            double util = s.diskUtilPct();
            if (active) {
                // Reset only when utilization drops strictly below (threshold - hysteresis)
                if (util < resetBelow) {
                    active = false;
                }
                // while active, do not fire again
            }
            if (!active && util >= threshold) {
                alerts.add(new Alert(s.getDate(), rule.getId(), rule.getHost(),
                        "utilization_pct >= " + fmt(threshold) + "%"));
                active = true;
            }
        }
        return alerts;
    }

    private static String fmt(double v) {
        if (v == Math.rint(v)) return String.valueOf((long) Math.rint(v));
        return String.valueOf(v);
    }
}
