package com.diskguard;

import com.diskguard.formatter.OutputFormatter;
import com.diskguard.model.Alert;
import com.diskguard.model.AlertRule;
import com.diskguard.model.ServerSnapshot;
import com.diskguard.reader.CsvReader;
import com.diskguard.reader.JsonReader;
import com.diskguard.service.AlertEngine;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        if (args.length != 2) {
            System.err.println("Usage: java -jar DiskGuard.jar <disk_usage.csv> <rules.json>");
            System.err.println("   or: mvn -q -DskipTests exec:java -Dexec.args=\"disk_usage.csv rules.json\"");
            System.exit(2);
        }
        String csvPath = args[0];
        String rulesPath = args[1];
        try {
            List<ServerSnapshot> snapshots = new CsvReader().read(csvPath);
            List<AlertRule> rules = new JsonReader().read(rulesPath);
            List<Alert> alerts = new AlertEngine().evaluate(snapshots, rules);
            new OutputFormatter().print(alerts);
        } catch (IllegalArgumentException e) {
            System.err.println("Input error: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
