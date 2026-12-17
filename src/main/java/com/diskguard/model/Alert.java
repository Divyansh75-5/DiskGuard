package com.diskguard.model;

import java.time.LocalDate;

public class Alert {
    private final LocalDate date;
    private final String ruleId;
    private final String host;
    private final String message;

    public Alert(LocalDate date, String ruleId, String host, String message) {
        this.date = date;
        this.ruleId = ruleId;
        this.host = host;
        this.message = message;
    }

    public LocalDate getDate() { return date; }
    public String getRuleId() { return ruleId; }
    public String getHost() { return host; }
    public String getMessage() { return message; }
}
