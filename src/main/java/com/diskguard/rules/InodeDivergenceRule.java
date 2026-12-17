//Gap=InodePct−DiskUtilPct  {"min_gap_pct": 25} agr  gap 30 ho gaya. Isliye alert generate hoga.

package com.diskguard.rules;

import com.diskguard.model.Alert;
import com.diskguard.model.AlertRule;
import com.diskguard.model.ServerSnapshot;

import java.util.ArrayList;
import java.util.List;

public class InodeDivergenceRule implements RuleEvaluator {
    @Override
    public String type() { return "inode_divergence"; }

    @Override
    public List<Alert> evaluate(AlertRule rule, List<ServerSnapshot> hostSnapshots) {
        List<Alert> alerts = new ArrayList<>();
        Boolean prevBelow = null; // unknown before first snapshot
        double minGap = rule.getMinGapPct();

        for (ServerSnapshot s : hostSnapshots) {
            double gap = s.getInodePct() - s.diskUtilPct();
            boolean isAboveOrEqual = gap >= minGap;
            boolean isBelow = gap < minGap;

            // Fire on the first day condition becomes true after previously being below the threshold.
            if (isAboveOrEqual && Boolean.TRUE.equals(prevBelow)) {
                alerts.add(new Alert(s.getDate(), rule.getId(), rule.getHost(),
                        "inode_divergence >= " + fmt(minGap) + "%"));
            }
            prevBelow = isBelow;
        }
        return alerts;
    }

    private static String fmt(double v) {
        if (v == Math.rint(v)) return String.valueOf((long) Math.rint(v));
        return String.valueOf(v);
    }
}
