// Ye saare rule classes ko manage karta hai.
// Iska constructor 4 evaluators register karta hai:
// Ye unko ek HashMap mein store karta hai.

package com.diskguard.service;

import com.diskguard.model.Alert;
import com.diskguard.model.AlertRule;
import com.diskguard.model.ServerSnapshot;
import com.diskguard.rules.*;

import java.util.*;
import java.util.stream.Collectors;

public class AlertEngine {
    private final Map<String, RuleEvaluator> evaluators;

    public AlertEngine() {
        this.evaluators = new HashMap<>();
        for (RuleEvaluator e : List.of(
                new UtilizationRule(),
                new DailyGrowthRule(),
                new DaysToFullRule(),
                new InodeDivergenceRule())) {
            evaluators.put(e.type(), e);
        }
    }

    public List<Alert> evaluate(List<ServerSnapshot> snapshots, List<AlertRule> rules) {
        // Group snapshots by host; keep chronological order per host.
        Map<String, List<ServerSnapshot>> byHost = snapshots.stream()
                .collect(Collectors.groupingBy(ServerSnapshot::getHost, LinkedHashMap::new, Collectors.toList()));
        for (List<ServerSnapshot> list : byHost.values()) {
            list.sort(Comparator.comparing(ServerSnapshot::getDate));
        }

        List<Alert> all = new ArrayList<>();
        for (AlertRule rule : rules) {
            RuleEvaluator evaluator = evaluators.get(rule.getType());
            if (evaluator == null) {
                throw new IllegalArgumentException("Unsupported rule type: " + rule.getType());
            }
            List<ServerSnapshot> hostSnaps = byHost.getOrDefault(rule.getHost(), Collections.emptyList());
            all.addAll(evaluator.evaluate(rule, hostSnaps));
        }

        all.sort(Comparator.comparing(Alert::getDate)
                .thenComparing(a -> parseRuleId(a.getRuleId()))
                .thenComparing(Alert::getRuleId));
        return all;
    }

    private static int parseRuleId(String id) {
        try {
            return Integer.parseInt(id.trim());
        } catch (Exception e) {
            // fallback for non-numeric ids: keep stable ordering via string secondary key
            return Integer.MAX_VALUE;
        }
    }
}
