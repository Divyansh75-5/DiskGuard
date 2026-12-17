package com.diskguard.reader;

import com.diskguard.model.AlertRule;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

public class JsonReader {
    private static final Set<String> SUPPORTED_TYPES = Set.of(
            "utilization_pct", "daily_growth_gb", "days_to_full", "inode_divergence");

    public List<AlertRule> read(String path) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.setPropertyNamingStrategy(com.fasterxml.jackson.databind.PropertyNamingStrategies.SNAKE_CASE);
        List<AlertRule> rules = mapper.readValue(Path.of(path).toFile(), new TypeReference<List<AlertRule>>() {});
        if (rules == null) {
            throw new IllegalArgumentException("Rules JSON is null");
        }
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < rules.size(); i++) {
            AlertRule r = rules.get(i);
            String ctx = "Rule[" + i + "]";
            if (r.getId() == null || r.getId().isBlank()) throw new IllegalArgumentException(ctx + ": id is required");
            if (!ids.add(r.getId())) throw new IllegalArgumentException(ctx + ": duplicate rule id '" + r.getId() + "'");
            if (r.getHost() == null || r.getHost().isBlank()) throw new IllegalArgumentException(ctx + " (id=" + r.getId() + "): host is required");
            if (r.getType() == null || r.getType().isBlank()) throw new IllegalArgumentException(ctx + " (id=" + r.getId() + "): type is required");
            if (!SUPPORTED_TYPES.contains(r.getType())) {
                throw new IllegalArgumentException(ctx + " (id=" + r.getId() + "): unsupported rule type '" + r.getType() + "'");
            }
            validateByType(r);
        }
        return rules;
    }

    private void validateByType(AlertRule r) {
        String ctx = "Rule id=" + r.getId() + " (" + r.getType() + ")";
        switch (r.getType()) {
            case "utilization_pct" -> {
                require(r.getThresholdPct(), "threshold_pct", ctx);
                require(r.getHysteresisPct(), "hysteresis_pct", ctx);
                if (r.getThresholdPct() < 0 || r.getThresholdPct() > 100)
                    throw new IllegalArgumentException(ctx + ": threshold_pct must be between 0 and 100");
                if (r.getHysteresisPct() < 0)
                    throw new IllegalArgumentException(ctx + ": hysteresis_pct must not be negative");
                if (r.getThresholdPct() - r.getHysteresisPct() < 0)
                    throw new IllegalArgumentException(ctx + ": threshold_pct - hysteresis_pct must not be negative");
            }
            case "daily_growth_gb" -> {
                require(r.getMinDeltaGb(), "min_delta_gb", ctx);
                requireInt(r.getStreakDays(), "streak_days", ctx);
                if (r.getStreakDays() <= 0)
                    throw new IllegalArgumentException(ctx + ": streak_days must be > 0");
            }
            case "days_to_full" -> {
                requireInt(r.getLookbackDays(), "lookback_days", ctx);
                requireInt(r.getMaxDaysLeft(), "max_days_left", ctx);
                if (r.getLookbackDays() <= 0)
                    throw new IllegalArgumentException(ctx + ": lookback_days must be > 0");
                if (r.getMaxDaysLeft() < 0)
                    throw new IllegalArgumentException(ctx + ": max_days_left must not be negative");
            }
            case "inode_divergence" -> {
                require(r.getMinGapPct(), "min_gap_pct", ctx);
            }
            default -> throw new IllegalArgumentException(ctx + ": unsupported rule type");
        }
    }

    private void require(Double v, String name, String ctx) {
        if (v == null) throw new IllegalArgumentException(ctx + ": missing required parameter '" + name + "'");
        if (v.isNaN() || v.isInfinite()) throw new IllegalArgumentException(ctx + ": " + name + " must be a finite number");
    }

    private void requireInt(Integer v, String name, String ctx) {
        if (v == null) throw new IllegalArgumentException(ctx + ": missing required parameter '" + name + "'");
    }
}
