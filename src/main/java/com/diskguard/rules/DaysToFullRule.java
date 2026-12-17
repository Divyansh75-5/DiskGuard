// Current growth rate ke according server ki disk kitne din mein full ho sakti hai

package com.diskguard.rules;

import com.diskguard.model.Alert;
import com.diskguard.model.AlertRule;
import com.diskguard.model.ServerSnapshot;

import java.util.ArrayList;
import java.util.List;

public class DaysToFullRule implements RuleEvaluator {
    @Override
    public String type() { return "days_to_full"; }

    @Override
    public List<Alert> evaluate(AlertRule rule, List<ServerSnapshot> hostSnapshots) {
        List<Alert> alerts = new ArrayList<>();
        boolean active = false; // condition has been true; fire only on first day it becomes true
        int lookback = rule.getLookbackDays();
        int maxDaysLeft = rule.getMaxDaysLeft();

        // Need at least lookback transitions => lookback+1 snapshots
        for (int i = 0; i < hostSnapshots.size(); i++) {
            boolean condition = false;
            if (i >= lookback) {
                // average daily GB growth over the last lookback_days transitions
                // transitions are between consecutive available snapshots: (i-lookback)->...->i = lookback transitions
                double startUsed = hostSnapshots.get(i - lookback).getUsedGb();
                double endUsed = hostSnapshots.get(i).getUsedGb();
                double avgDailyGrowth = (endUsed - startUsed) / lookback;
                if (avgDailyGrowth > 0) {
                    double remaining = hostSnapshots.get(i).getTotalGb() - hostSnapshots.get(i).getUsedGb();
                    double daysToFull = remaining / avgDailyGrowth;
                    condition = daysToFull <= maxDaysLeft;
                }
            }

            if (condition) {
                if (!active) {
                    alerts.add(new Alert(hostSnapshots.get(i).getDate(), rule.getId(), rule.getHost(),
                            "days_to_full <= " + maxDaysLeft + "d (" + lookback + "d)"));
                    active = true;
                }
                // remains true -> do not fire again
            } else {
                // condition became false; allow future first-true to fire again
                active = false;
            }
        }
        return alerts;
    }
}
