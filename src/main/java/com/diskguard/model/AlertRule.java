package com.diskguard.model;

public class AlertRule {
    private String id;
    private String host;
    private String type;
    private Double thresholdPct;
    private Double hysteresisPct;
    private Double minDeltaGb;
    private Integer streakDays;
    private Integer lookbackDays;
    private Integer maxDaysLeft;
    private Double minGapPct;

    public AlertRule() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Double getThresholdPct() { return thresholdPct; }
    public void setThresholdPct(Double thresholdPct) { this.thresholdPct = thresholdPct; }
    public Double getHysteresisPct() { return hysteresisPct; }
    public void setHysteresisPct(Double hysteresisPct) { this.hysteresisPct = hysteresisPct; }
    public Double getMinDeltaGb() { return minDeltaGb; }
    public void setMinDeltaGb(Double minDeltaGb) { this.minDeltaGb = minDeltaGb; }
    public Integer getStreakDays() { return streakDays; }
    public void setStreakDays(Integer streakDays) { this.streakDays = streakDays; }
    public Integer getLookbackDays() { return lookbackDays; }
    public void setLookbackDays(Integer lookbackDays) { this.lookbackDays = lookbackDays; }
    public Integer getMaxDaysLeft() { return maxDaysLeft; }
    public void setMaxDaysLeft(Integer maxDaysLeft) { this.maxDaysLeft = maxDaysLeft; }
    public Double getMinGapPct() { return minGapPct; }
    public void setMinGapPct(Double minGapPct) { this.minGapPct = minGapPct; }
}
