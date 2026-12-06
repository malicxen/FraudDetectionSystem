
public class Transaction {
	String transactionID;
	double amount;
	String location;
	String time;
	String device;
	String status;


	public Transaction(String transactionID, double amount, String location, String time, String device) {
		this.transactionID = transactionID;
		this.amount = amount;
		this.location = location;
		this.time = time;
		this.device = device;
		this.status = "Needs Review";
	}
	
	public int calRiskScore() {
		int riskScore = 0;
		
		if (amount > 1000) {
			riskScore = riskScore + 30;
		}
		
		if (device.equals("Unknown")) {
			riskScore = riskScore + 20;
		}
		
		if (location.equals("Unknown")) {
			riskScore = riskScore + 20;
		}
		
		if (time.equals("3:14 AM")) {
			riskScore = riskScore + 15;
		}
		return riskScore;
	}
	
	public String getRiskLevel() {
		int riskScore = calRiskScore();
		
		if (riskScore >= 70) {
			return "High Risk";
		}
		else if (riskScore >= 40) {
			return "Medium Risk";
		}
		else {
			return "Low Risk";
		}
	}
	
	public String getRiskReason() {
		
		String reasons = "";
		
		if (amount > 1000) {
			reasons = reasons + "Unusually high transaction amount (+30) ";
		}
		
		if (device.equals("Unknown")) {
			reasons = reasons + "Unknown device (+20) ";
		}
		
		if (location.equals("Unknown")) {
			reasons = reasons + "Unknown location (+20) ";
		}
		
		if (time.equals("3:14 AM")) {
			reasons = reasons + "Unusual transaction time (+15) ";
		}
		
		if (reasons.equals("")) {
			reasons = "No major risk factors detected";
		}
		
		return reasons;
	}
	
	public void setStatus(String newstatus) {
		status = newstatus;
		
	}

}
