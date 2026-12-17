# DiskGuard – Server Disk Capacity Monitor

## 1. Project Overview

DiskGuard is a Java-based command-line application that monitors daily disk and inode usage across multiple production servers.

It reads server usage snapshots from a CSV file and monitoring rules from a JSON configuration file. It evaluates the configured conditions and generates alerts when disk capacity or inode usage reaches critical conditions.

The application is designed to detect storage exhaustion risks, continuous disk growth, and inode-related issues.

## 2. Features

- Reads daily disk usage records from CSV files.
- Loads configurable monitoring rules from JSON.
- Supports multiple servers and multiple monitoring rules.
- Handles input records whose dates are not in chronological order.
- Validates input data and rule configurations.
- Generates alerts based on four monitoring conditions.
- Prevents repeated alerts using hysteresis and state tracking.
- Sorts alerts by date and rule ID.
- Includes automated unit tests using JUnit 5.

## 3. Tech Stack

- **Language:** Java 17
- **Build Tool:** Apache Maven
- **CSV Processing:** OpenCSV
- **JSON Processing:** Jackson
- **Testing:** JUnit 5

## 4. Project Structure

```text
DiskGuard/
├── src/
│   ├── main/
│   │   └── java/com/diskguard/
│   │       ├── Main.java
│   │       ├── model/
│   │       ├── reader/
│   │       ├── rules/
│   │       ├── service/
│   │       └── formatter/
│   └── test/
│       └── java/com/diskguard/
├── disk_usage.csv
├── rules.json
├── pom.xml
└── README.md
```

## 5. Input Format

The application requires two input files.

### CSV – Disk Usage Data

Each row represents one server's daily usage snapshot.

```csv
date,host,used_gb,total_gb,inode_pct
2026-09-01,db-prod-01,740,1000,62.0
2026-09-01,app-node-02,310,500,78.5
2026-09-02,db-prod-01,790,1000,64.0
```

### JSON – Monitoring Rules

Monitoring rules are configurable without modifying the Java source code.

Example:

```json
[
  {
    "id": "1",
    "host": "db-prod-01",
    "type": "utilization_pct",
    "threshold_pct": 85,
    "hysteresis_pct": 3
  }
]
```

## 6. Monitoring Rules

DiskGuard supports four monitoring rules.

### 1. Utilization Percentage

Detects when disk utilization reaches the configured threshold.

Formula:

`(used_gb / total_gb) * 100`

Includes hysteresis to prevent repeated alerts.

### 2. Daily Growth

Detects continuous increases in disk usage.

Parameters:
- `min_delta_gb`: Minimum daily increase.
- `streak_days`: Required consecutive qualifying daily transitions.

### 3. Days To Full

Estimates how many days remain before the disk becomes full based on average daily growth.

Formulas:

`remaining_gb = total_gb - used_gb`

`avg_daily_growth = (last_used - first_used) / lookback_days`

`days_to_full = remaining_gb / avg_daily_growth`

An alert is generated when the estimated days to full are within the configured limit.

### 4. Inode Divergence

Detects a significant difference between inode utilization and disk utilization.

Formula:

`gap = inode_pct - disk_utilization_pct`

An alert is generated when the gap crosses the configured threshold from below.

## 7. Application Architecture

The application follows a modular architecture.

```text
Main.java
   |
   v
CsvReader + JsonReader
   |
   v
Input Models
   |
   v
AlertEngine
   |
   v
Rule Evaluators
   |
   +-- UtilizationRule
   +-- DailyGrowthRule
   +-- DaysToFullRule
   +-- InodeDivergenceRule
   |
   v
OutputFormatter
   |
   v
Generated Alerts
```

Each rule implements a common RuleEvaluator interface, making the monitoring logic modular and easier to extend.

## 8. Setup and Execution

### Requirements
- Java 17 or compatible JDK
- Apache Maven

### Build the Project

```bash
mvn clean package
```

### Run the Application

```bash
java -jar target/DiskGuard.jar disk_usage.csv rules.json
```

The application accepts two command-line arguments:
1. Path to the CSV input file.
2. Path to the JSON rules file.

## 9. Testing

The project uses JUnit 5 for automated testing.

Test coverage includes:

- Disk utilization threshold conditions.
- Hysteresis and alert reset behaviour.
- Consecutive daily growth detection.
- Days-to-full calculations.
- Inode divergence detection.
- Input validation and invalid records.
- Host-wise evaluation and alert ordering.

Run tests using:

```bash
mvn test
```
Run for OUTPUT : 
java -jar target/DiskGuard.jar disk_usage.csv rules.json

## 10. Edge Cases and Validation

The application handles or validates cases such as:

- Missing required CSV columns.
- Invalid dates and numeric values.
- Negative storage values.
- Zero total capacity.
- Used storage exceeding total capacity.
- Invalid inode percentages.
- Duplicate host-date records.
- Unsupported rule types.
- Duplicate rule IDs.
- Out-of-order input dates.
- Insufficient historical snapshots for lookback calculations.

## 11. Tools and AI Assistance

During the development of DiskGuard, I used the following tools:

- **Perplexity AI:** Used for researching technical concepts, understanding disk capacity monitoring approaches, exploring rule logic, and finding relevant implementation ideas.

- **OpenCode:** Used as a coding assistant for debugging, identifying potential errors, understanding code issues, and improving the implementation.

All important application behaviours were reviewed against the assessment requirements and verified using sample inputs and test cases.

## What the Assistant Got Wrong and What I Changed

- **Daily Growth:** Corrected streak handling so missing dates do not count as consecutive days.
- **Days to Full:** Corrected the lookback calculation to use the required number of snapshots.
- **Inode Divergence:** Corrected first-snapshot handling to avoid false alerts.

These changes helped ensure accurate alert generation and better handling of edge cases.

## 12. Verification

The application was verified using sample CSV and JSON input files.

Expected alert conditions were calculated manually and compared with the program output.

JUnit tests were used to validate individual monitoring rules, boundary conditions and error handling.

## 13. Limitations and Future Improvements

- Currently operates on CSV snapshots rather than directly collecting live server metrics.
- Generates command-line alerts instead of sending notifications.
- Does not currently provide a graphical monitoring dashboard.
- Future improvements could include real-time monitoring, email notifications, historical alert storage and a web-based dashboard.

## 14. Author

Developed as part of the Wissen Technology Campus Assessment.

