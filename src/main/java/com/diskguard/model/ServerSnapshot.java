package com.diskguard.model;

import java.time.LocalDate;
import java.util.Objects;

public class ServerSnapshot {
    private final LocalDate date;
    private final String host;
    private final double usedGb;
    private final double totalGb;
    private final double inodePct;

    public ServerSnapshot(LocalDate date, String host, double usedGb, double totalGb, double inodePct) {
        this.date = date;
        this.host = host;
        this.usedGb = usedGb;
        this.totalGb = totalGb;
        this.inodePct = inodePct;
    }

    public LocalDate getDate() { return date; }
    public String getHost() { return host; }
    public double getUsedGb() { return usedGb; }
    public double getTotalGb() { return totalGb; }
    public double getInodePct() { return inodePct; }

    public double diskUtilPct() {
        return (usedGb / totalGb) * 100.0;
    }

    @Override
    public String toString() {
        return "ServerSnapshot{" + date + "," + host + ",used=" + usedGb + ",total=" + totalGb + ",inode=" + inodePct + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServerSnapshot that)) return false;
        return Objects.equals(date, that.date) && Objects.equals(host, that.host);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, host);
    }
}
