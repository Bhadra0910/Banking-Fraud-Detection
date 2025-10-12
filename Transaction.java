package frauddetection;

// File: fraud-detection/java/Transaction.java

public class Transaction {
    private String txnId;
    private String userId;
    private double amount;
    private String location;
    private String merchant;
    private long timestamp;
    private boolean isFraud;
    private int riskScore;

    public Transaction(String txnId, String userId, double amount, String location, String merchant, long timestamp) {
        this.txnId = txnId;
        this.userId = userId;
        this.amount = amount;
        this.location = location;
        this.merchant = merchant;
        this.timestamp = timestamp;
        this.isFraud = false;
        this.riskScore = 0;
    }

    public String getTxnId() { return txnId; }
    public String getUserId() { return userId; }
    public double getAmount() { return amount; }
    public String getLocation() { return location; }
    public String getMerchant() { return merchant; }
    public long getTimestamp() { return timestamp; }
    public boolean isFraud() { return isFraud; }
    public void setIsFraud(boolean isFraud) { this.isFraud = isFraud; }
    public int getRiskScore() { return riskScore; } 
    public void setRiskScore(int riskScore) { this.riskScore = riskScore; }
}
