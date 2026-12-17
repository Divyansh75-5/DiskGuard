package com.diskguard.rules;

import com.diskguard.model.Alert;
import com.diskguard.model.AlertRule;
import com.diskguard.model.ServerSnapshot;

import java.util.List;

public interface RuleEvaluator {
    String type();
    List<Alert> evaluate(AlertRule rule, List<ServerSnapshot> hostSnapshots);
}
