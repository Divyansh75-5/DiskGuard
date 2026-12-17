//Iska kaam input data ki correctness check karna hai.

package com.diskguard.service;

import com.diskguard.model.AlertRule;
import com.diskguard.model.ServerSnapshot;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DataValidator {
    public void validateSnapshots(List<ServerSnapshot> snapshots) {
        Set<String> seen = new HashSet<>();
        for (ServerSnapshot s : snapshots) {
            if (s.getHost() == null || s.getHost().isBlank()) {
                throw new IllegalArgumentException("Snapshot host is missing for date " + s.getDate());
            }
            if (s.getTotalGb() == 0) {
                throw new IllegalArgumentException("total_gb must not be 0 for host " + s.getHost() + " on " + s.getDate());
            }
            if (s.getUsedGb() < 0 || s.getTotalGb() < 0) {
                throw new IllegalArgumentException("Negative disk value for host " + s.getHost() + " on " + s.getDate());
            }
            if (s.getUsedGb() > s.getTotalGb()) {
                throw new IllegalArgumentException("used_gb exceeds total_gb for host " + s.getHost() + " on " + s.getDate());
            }
            if (s.getInodePct() < 0 || s.getInodePct() > 100) {
                throw new IllegalArgumentException("inode_pct out of range for host " + s.getHost() + " on " + s.getDate());
            }
            String key = s.getHost() + "\0" + s.getDate();
            if (!seen.add(key)) {
                throw new IllegalArgumentException("Duplicate snapshot for host '" + s.getHost() + "' on " + s.getDate());
            }
        }
    }

    public void validateRules(List<AlertRule> rules) {
        if (rules == null) throw new IllegalArgumentException("Rules list is null");
        // detailed checks are performed by JsonReader; this ensures non-null list and IDs present
        Set<String> ids = new HashSet<>();
        for (AlertRule r : rules) {
            if (r.getId() == null || r.getId().isBlank()) throw new IllegalArgumentException("Rule id is required");
            if (!ids.add(r.getId())) throw new IllegalArgumentException("Duplicate rule id: " + r.getId());
        }
    }
}
