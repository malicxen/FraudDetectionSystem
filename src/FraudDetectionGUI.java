import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;
import java.awt.Component;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class FraudDetectionGUI {
	private static ArrayList<Transaction> transactions = new ArrayList<>();
	private static DefaultTableModel tableModel;
	private static JLabel highLabel;
	private static JLabel mediumLabel;
	private static JLabel lowLabel;
	private static JLabel totalLabel;
	private static JComboBox<String> filterBox;
	private static JTextField searchField;
	
	
	public static void main(String[] args) {
		JFrame frame = new JFrame("Fraud Transaction Detection System");
		frame.setSize(900, 600);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setLocationRelativeTo(null);
		frame.getContentPane().setBackground(new Color(30, 30, 30));
		
		// Dash board Title
		JLabel title = new JLabel("FRAUD TRANSACTION DASHBOARD");
		title.setForeground(Color.WHITE);
		title.setFont(new Font("Arial", Font.BOLD, 26));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		frame.add(title, BorderLayout.NORTH);
		
		// Content (main) Panel
		JPanel mainPanel = new JPanel();
		mainPanel.setBackground(new Color(40, 40, 40));
		mainPanel.setLayout(new BorderLayout());
		mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
		frame.add(mainPanel, BorderLayout.CENTER);
		
		// Table
		String[] columns = { "Transaction ID", "Amount", "Location", "Time", "Device", "Risk Score", "Risk Level", "Status" };
		tableModel = new DefaultTableModel(new Object[0][columns.length], columns);
		JTable transactionTable = new JTable(tableModel);
		transactionTable.setDefaultEditor(Object.class, null);
		transactionTable.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				if (e.getClickCount() == 2) {
					int selectedRow = transactionTable.getSelectedRow();
					if (selectedRow != -1) {
						String transactionID = tableModel.getValueAt(selectedRow, 0).toString();
						for (Transaction transaction : transactions) {
							if (transaction.transactionID.equals(transactionID)) {
								String details = "Transaction ID: " + transaction.transactionID + "\n\nRisk Score: " + transaction.calRiskScore() + "\nRisk Level: " + transaction.getRiskLevel() + "\n\nRisk Score Breakdown:\n" + transaction.getRiskReason();
								JOptionPane.showMessageDialog(null, details, "Transaction Risk Details", JOptionPane.INFORMATION_MESSAGE);
								break;
							}
						}
					}
				}
			}
		});
		
		DefaultTableCellRenderer riskRenderer = new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hadFocus, int row, int column) {
				Component cell = super.getTableCellRendererComponent(table, value, isSelected, hadFocus, row, column);
				if (!isSelected) {
					if ("High Risk".equals(value)) {
						cell.setForeground(new Color(255, 90, 90));
					} else if ("Medium Risk".equals(value)) {
						cell.setForeground(new Color(255, 190, 70));
					} else if ("Low Risk".equals(value)) {
						cell.setForeground(new Color(100, 200, 130));
					}
				}
				return cell;
			}
		};
		transactionTable.getColumnModel().getColumn(6).setCellRenderer(riskRenderer);
		transactionTable.setBackground(new Color(45, 45, 45));
		transactionTable.setForeground(Color.WHITE);
		transactionTable.setGridColor(new Color(75, 75, 75));
		transactionTable.setRowHeight(30);
		transactionTable.setFont(new Font("Arial", Font.PLAIN, 13));
		transactionTable.getTableHeader().setBackground(new Color(150, 25, 35));
		transactionTable.getTableHeader().setForeground(Color.WHITE);
		transactionTable.getTableHeader().setFont(new Font ("Arial", Font.BOLD, 13));
		JScrollPane scrollPane = new JScrollPane(transactionTable);
		scrollPane.getViewport().setBackground(new Color (45, 45, 45));
		mainPanel.add(scrollPane, BorderLayout.CENTER);
		
		//Dashboard Controls (Filter Panel)
		JPanel filterPanel = new JPanel();
		filterPanel.setBackground(new Color(40, 40, 40));
		filterPanel.setLayout(new BorderLayout());
		JLabel filterLabel = new JLabel ("Filter by Risk Level:");
		filterLabel.setForeground(Color.WHITE);
		filterLabel.setFont(new Font("Arial", Font.BOLD, 14));
		String[] filterOptions = {"All Transactions", "High", "Medium", "Low"};
		filterBox = new JComboBox<>(filterOptions);
		filterBox.setBackground(new Color(55, 55, 55));
		filterBox.setForeground(Color.WHITE);
		filterBox.setFont(new Font("Arial", Font.PLAIN, 13));
		filterBox.setBorder(BorderFactory.createLineBorder(new Color(180, 35, 45)));
		filterBox.setFocusable(false);
		
		mainPanel.add(filterPanel, BorderLayout.NORTH);
		
		JPanel leftPanel = new JPanel();
		leftPanel.setBackground(new Color(40, 40, 40));
		leftPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
		leftPanel.add(filterLabel);
		leftPanel.add(filterBox);
		leftPanel.add(new JLabel("Search:"));
		searchField = new JTextField(12);
		searchField.setBackground(new Color(55, 55, 55));
		searchField.setForeground(Color.WHITE);
		searchField.setCaretColor(Color.WHITE);
		searchField.setBorder(BorderFactory.createLineBorder(new Color(180, 35, 45)));
		leftPanel.add(searchField);
		searchField.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				filterTransactions();
			}
			@Override
			public void removeUpdate(DocumentEvent e) {
				filterTransactions();
			}
			@Override
			public void changedUpdate(DocumentEvent e) {
				filterTransactions();
			}
		});
		filterBox.addActionListener(e -> filterTransactions());
		filterPanel.add(leftPanel, BorderLayout.WEST);
		
		// Refresh Button
		JButton refreshButton = new JButton("Refresh Transactions");
		refreshButton.addActionListener(e -> { loadTransactions(); displayTransactions(); filterTransactions(); });
		refreshButton.setBackground(new Color(160, 30, 40));
		refreshButton.setForeground(Color.WHITE);
		refreshButton.setFont(new Font("Arial", Font.BOLD, 13));
		refreshButton.setFocusPainted(false);
		refreshButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
		filterPanel.add(refreshButton, BorderLayout.EAST);
		JButton statusButton = new JButton("Update Status");
		statusButton.addActionListener(e -> {
			int selectedRow = transactionTable.getSelectedRow();
			if (selectedRow == -1) {
				JOptionPane.showMessageDialog(frame, "Please select a transaction first.");
				return;
			}
			String[] statuses = {
					"Needs Review", "Under Investigation", "Cleared"
			};
			String currentStatus = tableModel.getValueAt(selectedRow, 7).toString();
			String newStatus = (String) JOptionPane.showInputDialog(frame, "Select the new transaction status:", "Update Transaction Status", JOptionPane.QUESTION_MESSAGE, null, statuses, currentStatus);
			if (newStatus != null) {
				String transactionID = tableModel.getValueAt(selectedRow, 0).toString();
				for (Transaction transaction : transactions) {
					if (transaction.transactionID.equals(transactionID)) {
						transaction.setStatus(newStatus);
						break;
					}
				}
				filterTransactions();
			}
		});
		statusButton.setBackground(new Color(160, 92, 100));
		statusButton.setForeground(Color.WHITE);
		statusButton.setFont(new Font("Arial", Font.BOLD, 13));
		statusButton.setFocusable(false);
		statusButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
		filterPanel.add(statusButton, BorderLayout.SOUTH);
		
		// Transaction Summary Area
		JPanel summaryPanel = new JPanel();
		summaryPanel.setBackground(new Color(40, 40, 40));
		summaryPanel.setLayout(new GridLayout(1, 4, 15, 0));
		highLabel = new JLabel("HIGH RISK: 0", SwingConstants.CENTER);
		mediumLabel = new JLabel("MEDIUM RISK: 0", SwingConstants.CENTER);
		lowLabel = new JLabel("LOW RISK: 0", SwingConstants.CENTER);
		totalLabel = new JLabel("TOTAL: 0", SwingConstants.CENTER);
		totalLabel.setForeground(Color.WHITE);
		highLabel.setForeground(new Color(255, 90, 90));
		mediumLabel.setForeground(new Color(255, 190, 70));
		lowLabel.setForeground(new Color(100, 200, 130));
		JLabel[] summaryLabels = {totalLabel, highLabel, mediumLabel, lowLabel};
		for (JLabel label : summaryLabels) {
			label.setFont(new Font("Arial", Font.BOLD, 16));
			label.setOpaque(true);
			label.setBackground(new Color(50, 50, 50));
			label.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 5));
		}
		summaryPanel.add(totalLabel);
		summaryPanel.add(highLabel);
		summaryPanel.add(mediumLabel);
		summaryPanel.add(lowLabel);
		mainPanel.add(summaryPanel, BorderLayout.SOUTH);
		
		loadTransactions();
		displayTransactions();
		frame.setVisible(true);

	}
	
	// Load Transactions Method
	private static void loadTransactions() {
		transactions.clear();
		tableModel.setRowCount(0);
		try {
			File file = new File("transactions.csv");
			Scanner scanner = new Scanner(file);
			
			if (scanner.hasNextLine()) {
				scanner.nextLine();
			}
			
		while (scanner.hasNextLine()) {
			String line = scanner.nextLine();
			String[] data = line.split(",", -1);
			
			if (data.length != 5) {
				continue;
			}
			try {
				double amount = Double.parseDouble(data[1]);
				
				if (amount < 0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
					continue;
				}
				
				Transaction transaction = new Transaction(data[0], amount, data[2], data[3], data[4]);
				transaction.setStatus("Needs Review");
				transactions.add(transaction);
				
			} catch (NumberFormatException e) {
				continue;
			}
		}
		
		scanner.close();
	} catch (Exception e) {
		JOptionPane.showMessageDialog(null, "Could not load transactions.csv", "File Error", JOptionPane.ERROR_MESSAGE);
	}
		
	}
	
	// Display Loaded Transactions
	private static void displayTransactions() {
		tableModel.setRowCount(0);
		int highCount = 0;
		int mediumCount =0;
		int lowCount = 0;
		
		for(Transaction transaction : transactions) {
			String riskLevel = transaction.getRiskLevel();
			if (riskLevel.equals("High Risk")) {
				highCount++;
			} else if (riskLevel.equals("Medium Risk")) {
				mediumCount++;
			} else if (riskLevel.equals("Low Risk")) {
				lowCount++;
			}
			
			Object[] row = {
					transaction.transactionID, transaction.amount, transaction.location, transaction.time, transaction.device, transaction.calRiskScore(), riskLevel, transaction.status
			};
			tableModel.addRow(row);
		}
		totalLabel.setText("TOTAL: " + transactions.size());
		highLabel.setText("HIGH RISK: " + highCount);
		mediumLabel.setText("MEDIUM RISK: " + mediumCount);
		lowLabel.setText("LOW RISK: " + lowCount);
	}
	
	// Filtering Method
	private static void filterTransactions() {
		String selectedFilter = (String) filterBox.getSelectedItem();
		String searchText = searchField.getText().trim().toLowerCase();
		tableModel.setRowCount(0);
		for (Transaction transaction : transactions) {
			String riskLevel = transaction.getRiskLevel();
			boolean matchesRisk = selectedFilter.equals("All Transactions") || selectedFilter.equals(riskLevel.replace(" Risk", ""));
			boolean matchesSearch = transaction.transactionID.toLowerCase().contains(searchText) || transaction.location.toLowerCase().contains(searchText);
			
			if (matchesRisk && matchesSearch) {
				Object[] row = {
						transaction.transactionID, transaction.amount, transaction.location, transaction.time, transaction.device, transaction.calRiskScore(), riskLevel, transaction.status
				};
				tableModel.addRow(row);
			}
		}
	}

}
