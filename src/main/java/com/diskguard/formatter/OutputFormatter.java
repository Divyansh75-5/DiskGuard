package com.diskguard.formatter;

import com.diskguard.model.Alert;

import java.util.List;

public class OutputFormatter {
    public void print(List<Alert> alerts) {
        for (Alert a : alerts) {
            // Format: YYYY-MM-DD  <id>  <host>   <message>
            System.out.println(a.getDate() + "  " + a.getRuleId() + "  " + a.getHost() + "   " + a.getMessage());
        }
    }
}
