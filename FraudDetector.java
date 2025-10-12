package frauddetection;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class FraudDetector {
    
    private RuleEngine ruleEngine = new RuleEngine();

    // --- Core Detection Method (Combines all rules) ---
    public FraudResult checkTransaction(Transaction txn, List<Transaction> recentTxns) {
        List<String> reasons = new ArrayList<>();
        int riskScore = 0;
        
        // --- 1. Rule 1: High Amount (Amount > ₹50,000) ---
        if (txn.getAmount() > 50000) {
            reasons.add("High amount transaction");
            riskScore += 30; 
        }
        
        // --- 2. Rule 4: Unusual Time (11 PM to 5 AM) ---
        int hour = getHour(txn.getTimestamp()); 
        if (hour >= 23 || hour <= 5) {
            reasons.add("Transaction at unusual time");
            riskScore += 20; 
        }
        
        // --- 3. Rules 2 & 3 from RuleEngine ---
        FraudResult complexResult = ruleEngine.runComplexRules(txn, recentTxns);
        
        // Merge results:
        riskScore += complexResult.getRiskScore();
        reasons.addAll(complexResult.getReasons());
        
        // Final threshold check 
        boolean isFraud = riskScore >= 50;
        
        return new FraudResult(isFraud, riskScore, reasons); 
    }

    // --- Helper Function for Rule 4 (Converts milliseconds to hour) ---
    private int getHour(long timestamp) {
        Instant instant = Instant.ofEpochMilli(timestamp);
        ZonedDateTime zdt = instant.atZone(ZoneId.of("Z"));
        return zdt.getHour(); 
    }

    // --- Quick Test Method (for you to run and verify all 4 rules) ---
    public static void main(String[] args) {
        FraudDetector detector = new FraudDetector();

        // --- Mock Data Setup (Simulates DB output) ---
        long now = Instant.now().toEpochMilli();
        List<Transaction> recentTxns = new ArrayList<>();
        
        // 1. Transaction 1: Kochi location (for Location Mismatch check)
        Transaction prevTxn = new Transaction("T000", "U101", 1000.0, "Kochi", "ShopX", now - 600000L); // 10 min ago
        recentTxns.add(prevTxn);

        // 2. Transactions 2-7: 6 rapid transactions in 3 seconds (for Rapid check)
        for (int i = 0; i < 7; i++) {
            // 6 transactions happening 0.5 second apart
            recentTxns.add(new Transaction("T" + (i+1), "U101", 100.0, "OldLocation", "Merchant" + i, now - (3000L - i * 500)));
        }
        
        // --- Test Case 1: EXTREME RISK (Triggers Rules 1, 3, & 2) ---
        // Rule 1: 75,000 (High Amt)
        // Rule 4: 3:30 AM (Unusual Time)
        // Rule 3: Delhi (Location Mismatch from Kochi in < 1 hr)
        // Rule 2: 6 rapid transactions in history
        
        long highRiskTimestamp = Instant.parse("2025-10-12T03:30:00.00Z").toEpochMilli();
        Transaction txn1 = new Transaction("T007", "U101", 75000.0, "Delhi", "MegaMall", highRiskTimestamp);
        
        FraudResult result1 = detector.checkTransaction(txn1, recentTxns);
        
        System.out.println("--- Test T007 (EXTREME RISK) ---");
        System.out.println("Is Fraud: " + result1.isFraud());
        // Expected Score: Rule 1(30) + Rule 4(20) + Rule 2(40) + Rule 3(60) = 150
        System.out.println("Risk Score: " + result1.getRiskScore()); 
        System.out.println("Reasons: " + result1.getReasons()); 
    }
}