package frauddetection;

import java.util.List;

public class FraudResult {
	private final boolean isFraud;
	private final int riskScore;
	private final List<String> reasons;

	public FraudResult(boolean isFraud, int riskScore, List<String> reasons) {
		this.isFraud = isFraud;
		this.riskScore = riskScore;
		this.reasons = reasons;
	}

	public boolean isFraud() { return isFraud; }
	public int getRiskScore() { return riskScore; }
	public List<String> getReasons() { return reasons; }
}
