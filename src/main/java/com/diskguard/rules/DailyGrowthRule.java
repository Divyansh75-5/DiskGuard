package com.diskguard.rules;

import com.diskguard.model.Alert;
import com.diskguard.model.AlertRule;
import com.diskguard.model.ServerSnapshot;

import java.util.ArrayList;
import java.util.List;

public class DailyGrowthRule implements RuleEvaluator {
    @Override
    public String type() { return "daily_growth_gb"; }

    @Override
    public List<Alert> evaluate(AlertRule rule, List<ServerSnapshot> hostSnapshots) {
        List<Alert> alerts = new ArrayList<>();
        int streak = 0;
        boolean active = false;
        double minDelta = rule.getMinDeltaGb();
        int needed = rule.getStreakDays();

        for (int i = 1; i < hostSnapshots.size(); i++) {
            ServerSnapshot prev = hostSnapshots.get(i - 1);
            ServerSnapshot cur = hostSnapshots.get(i);

            boolean consecutiveDay = prev.getDate().plusDays(1).equals(cur.getDate());
            double delta = cur.getUsedGb() - prev.getUsedGb();

            if (consecutiveDay && delta >= minDelta) {
                streak++;
                if (!active && streak >= needed) {
                    alerts.add(new Alert(cur.getDate(), rule.getId(), rule.getHost(),
                            "daily_growth_gb >= " + fmt(minDelta) + "GB (" + needed + "d)"));
                    active = true;
                }
            } else {
                streak = 0;
                active = false;
            }
        }
        return alerts;
    }

    private static String fmt(double v) {
        if (v == Math.rint(v)) return String.valueOf((long) Math.rint(v));
        return String.valueOf(v);
    }
}
