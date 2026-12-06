import java.io.File;
import java.util.Scanner;
import java.util.ArrayList;

public class FraudDetection {

	public static void main(String[] args) throws Exception {
		
		File file = new File("transactions.csv");
		Scanner fileScanner = new Scanner(file);
		
		ArrayList<Transaction> transactions = new ArrayList<Transaction>();
		
		String header = fileScanner.nextLine();
		
		
		
		while (fileScanner.hasNextLine()) {
			String line = fileScanner.nextLine();
			String[] data = line.split(",", -1);
			
			if (data.length != 5) {
				System.out.println("Skipping invalid transaction: incorrect number of fields.");
				continue;
			}
			
			try {
				double amount = Double.parseDouble(data[1]);
				if (amount < 0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
					System.out.println("Skipping invalid transaction: amount must be a valid, non-negative number.");
					continue;
				}
				
				Transaction csvTransaction = new Transaction(data[0], amount, data[2], data[3], data[4]);
				transactions.add(csvTransaction);
				
			} catch (NumberFormatException e) {
				System.out.println("Skipping invaild transaction: amount is not a valid number.");
			}
			
		}
		
		Scanner inputScanner = new Scanner(System.in);
		System.out.println("\nFILTER TRANSACTIONS");
		System.out.println("1. All Transactions");
		System.out.println("2. High Risk");
		System.out.println("3. Medium Risk");
		System.out.println("4. Low Risk");
		System.out.println("Choose a filter (1-4): ");
		
		int filterChoice = inputScanner.nextInt();
		int displayedCount = 0;
		if (filterChoice < 1 || filterChoice > 4) {
			System.out.println("Invalid choice. Please run the program again and select 1-4.");
			inputScanner.close();
			fileScanner.close();
			return;
		}
		
		System.out.println("\nTRANSACTION RISK REPORT");
		System.out.println("Total Transactions: " + transactions.size());
		
		int lowRiskCount = 0;
		int mediumRiskCount = 0;
		int highRiskCount = 0;
		int needsReviewCount = 0;
		int underInvestigationCount = 0;
		
		for (Transaction csvTransaction : transactions) {
			if (csvTransaction.getRiskLevel().equals("Low Risk")) {
				lowRiskCount++;
			}
			else if (csvTransaction.getRiskLevel().equals("Medium Risk")) {
				mediumRiskCount++;
			}
			else if (csvTransaction.getRiskLevel().equals("High Risk")) {
				highRiskCount++;
			}
			if (csvTransaction.getRiskLevel().equals("High Risk")) {
				csvTransaction.setStatus("Under Investigation");
			}
			if (csvTransaction.status.equals("Needs Review")) {
				needsReviewCount++;
			}
			else if (csvTransaction.status.equals("Under Investigation")) {
				underInvestigationCount++;
			}
		}
		
		System.out.println("RISK SUMMARY");
		System.out.println("Low Risk: " + lowRiskCount);
		System.out.println("Medium Risk: " + mediumRiskCount);
		System.out.println("High Risk: " + highRiskCount);
		System.out.println("Needs Review: " + needsReviewCount);
		System.out.println("Under Investigation: " + underInvestigationCount);
			
		System.out.println("--------------------------------------------------------------------------------------------------------");
		
		
		
		transactions.sort((t1,t2) -> t2.calRiskScore() - t1.calRiskScore());
		
		for (Transaction csvTransaction : transactions) {
			if (filterChoice == 2 && !csvTransaction.getRiskLevel().equals("High Risk")) {
				continue;
			}
			if (filterChoice == 3 && !csvTransaction.getRiskLevel().equals("Medium Risk")) {
				continue;
			}
			if (filterChoice == 4 && !csvTransaction.getRiskLevel().equals("Low Risk")) {
				continue;
			}
			displayedCount++;
			
			System.out.println("Transaction ID: " + csvTransaction.transactionID);
			System.out.printf("Amount: $%.2f%n", csvTransaction.amount);
			System.out.println("Location: " + csvTransaction.location);
			System.out.println("Time: " + csvTransaction.time);
			System.out.println("Device: " + csvTransaction.device);
			
			System.out.println("Risk Score: " + csvTransaction.calRiskScore());
			
			
			
			System.out.println("Risk Level: " + csvTransaction.getRiskLevel());
			System.out.println("Risk Reason: " + csvTransaction.getRiskReason());
			
			
			if (csvTransaction.getRiskLevel().equals("High Risk")) {
				csvTransaction.setStatus("Under Investigation");
			}
			
			System.out.println("Status: " + csvTransaction.status);
			
			System.out.println("--------------------------------------------------------------------------------------------------------");
			
			System.out.println();
			
			
		}
		
		System.out.println("Transactions Displayed: " + displayedCount);
		if (displayedCount == 0) {
			System.out.println("No transactions found for the selected risk level.");
		}

	}

}
