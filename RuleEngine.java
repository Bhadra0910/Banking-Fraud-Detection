package frauddetection;

import java.util.ArrayList;
import java.util.List;

public class RuleEngine {

    // Core rule runner
    public FraudResult runComplexRules(Transaction currentTxn, List<Transaction> recentTxns) {
        List<String> reasons = new ArrayList<>();
        int riskScore = 0;

        // Rule: Rapid Transactions (5+ in 1 min)
        if (checkRapidTransactions(recentTxns)) {
            reasons.add("Rapid Transactions (5+ in 1 min)");
            riskScore += 40;
        }

        // Rule: Location Mismatch against the most recent prior txn
        if (recentTxns != null && !recentTxns.isEmpty()) {
            Transaction lastTxn = recentTxns.get(recentTxns.size() - 1);
            if (lastTxn != null && currentTxn != null && lastTxn.getLocation() != null && currentTxn.getLocation() != null) {
                if (!currentTxn.getLocation().equals(lastTxn.getLocation())) {
                    reasons.add("Location Mismatch");
                    riskScore += 60;
                }
            }
        }

        boolean isFraud = riskScore >= 50;
        return new FraudResult(isFraud, riskScore, reasons);
    }

    // Check rapid transactions rule: returns true if more than 5 transactions happened within 1 minute
    public boolean checkRapidTransactions(List<Transaction> recentTxns) {
        if (recentTxns == null || recentTxns.isEmpty()) return false;
        long now = System.currentTimeMillis();
    long oneMinute = 60_000L;
    int count = 0;

    for (Transaction txn : recentTxns) {
        if (now - txn.getTimestamp() <= oneMinute) {
            count++;
        }
    }

    return count >= 5; // triggers Rule 2 if ≥5 txns in last 1 min
}
    

    // Location mismatch rule: returns true if two locations differ and time between them is less than 1 hour
    public boolean checkLocationMismatch(Transaction currentTxn, Transaction previousTxn) {
        if (currentTxn == null || previousTxn == null) return false;
        if (currentTxn.getLocation() == null || previousTxn.getLocation() == null) return false;

        long oneHour = 3_600_000L;
        long diff = currentTxn.getTimestamp() - previousTxn.getTimestamp();
        if (diff >= oneHour) return false;

        return !currentTxn.getLocation().equals(previousTxn.getLocation());
    }

}

