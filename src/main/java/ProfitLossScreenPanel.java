import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProfitLossScreenPanel extends JPanel implements ActionListener {

    private static final Color PANEL_BG = Color.WHITE;
    private static final Color SECTION_BORDER_COLOR = Color.LIGHT_GRAY;

    // Input fields
    private JTextField expenseField1;
    private JTextField expenseField2;
    private JTextField expenseField3;
    private JTextField expenseField4;
    private JTextField investedAssetField;
    private JTextField investedAmountField; // This field will now represent the 'buying price' if no asset is found

    // Buttons
    private JButton saveButton;
    private JButton resultButton;

    public ProfitLossScreenPanel() {
        super(new BorderLayout(10, 10));
        setBackground(PANEL_BG);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // --- Title Panel (North) ---
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setBackground(PANEL_BG);
        JLabel titleLabel = new JLabel("Profit/Loss Calculation");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24)); // Larger font
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // --- Main Input Panel (Center) ---
        JPanel mainInputPanel = new JPanel(new GridBagLayout());
        mainInputPanel.setBackground(PANEL_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // --- Expenses Section ---
        TitledBorder expensesBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(SECTION_BORDER_COLOR), "Enter Expenses in USD");
        expensesBorder.setTitleFont(new Font("Arial", Font.BOLD, 14));
        JPanel expensesPanel = new JPanel(new GridBagLayout());
        expensesPanel.setBackground(PANEL_BG);
        expensesPanel.setBorder(expensesBorder);

        GridBagConstraints expGbc = new GridBagConstraints();
        expGbc.insets = new Insets(5, 5, 5, 5);
        expGbc.anchor = GridBagConstraints.WEST;

        expenseField1 = new JTextField(10);
        expenseField2 = new JTextField(10);
        expenseField3 = new JTextField(10);
        expenseField4 = new JTextField(10);

        expGbc.gridx = 0; expGbc.gridy = 0; expensesPanel.add(new JLabel("Expense 1:"), expGbc);
        expGbc.gridx = 1; expGbc.fill = GridBagConstraints.HORIZONTAL; expGbc.weightx = 0.5; expensesPanel.add(expenseField1, expGbc);
        expGbc.gridx = 2; expGbc.fill = GridBagConstraints.NONE; expGbc.weightx = 0; expensesPanel.add(new JLabel("Expense 2:"), expGbc);
        expGbc.gridx = 3; expGbc.fill = GridBagConstraints.HORIZONTAL; expGbc.weightx = 0.5; expensesPanel.add(expenseField2, expGbc);
        expGbc.gridx = 0; expGbc.gridy = 1; expGbc.fill = GridBagConstraints.NONE; expGbc.weightx = 0; expensesPanel.add(new JLabel("Expense 3:"), expGbc);
        expGbc.gridx = 1; expGbc.fill = GridBagConstraints.HORIZONTAL; expGbc.weightx = 0.5; expensesPanel.add(expenseField3, expGbc);
        expGbc.gridx = 2; expGbc.gridy = 1; expGbc.fill = GridBagConstraints.NONE; expGbc.weightx = 0; expensesPanel.add(new JLabel("Expense 4:"), expGbc);
        expGbc.gridx = 3; expGbc.fill = GridBagConstraints.HORIZONTAL; expGbc.weightx = 0.5; expensesPanel.add(expenseField4, expGbc);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        mainInputPanel.add(expensesPanel, gbc);

        // --- Investment Section ---
        gbc.gridy = 1; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainInputPanel.add(new JLabel("Enter invested asset (from your portfolio):"), gbc);

        gbc.gridy = 2;
        investedAssetField = new JTextField(20);
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 0.5;
        mainInputPanel.add(investedAssetField, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainInputPanel.add(new JLabel("Enter invested amount (if not in portfolio):"), gbc);

        gbc.gridy = 2;
        investedAmountField = new JTextField(15);
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 0.5;
        mainInputPanel.add(investedAmountField, gbc);

        // --- Button Panel (South) ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(PANEL_BG);
        saveButton = new JButton("Save");
        resultButton = new JButton("Result");
        saveButton.addActionListener(this);
        resultButton.addActionListener(this);
        buttonPanel.add(saveButton);
        buttonPanel.add(resultButton);

        // Add main input panel and button panel
        add(mainInputPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == saveButton) {
            saveData();
        } else if (e.getSource() == resultButton) {
            showResult();
        }
    }

    private void saveData() {
        // Basic save simulation (no actual persistence)
        String asset = investedAssetField.getText().trim();
        String amountStr = investedAmountField.getText().trim();
        String exp1Str = expenseField1.getText().trim();
        String exp2Str = expenseField2.getText().trim();
        String exp3Str = expenseField3.getText().trim();
        String exp4Str = expenseField4.getText().trim();

        if (asset.isEmpty() && amountStr.isEmpty()) {
             JOptionPane.showMessageDialog(this, "Please enter either an asset name or an invested amount to save.", "Save Error", JOptionPane.WARNING_MESSAGE);
             return;
        }

        System.out.println("Save button clicked. Data:");
        System.out.println("  Asset: " + asset);
        System.out.println("  Amount: " + amountStr);
        System.out.println("  Expense 1: " + exp1Str);
        System.out.println("  Expense 2: " + exp2Str);
        System.out.println("  Expense 3: " + exp3Str);
        System.out.println("  Expense 4: " + exp4Str);
        JOptionPane.showMessageDialog(this, "Data saved (simulated).", "Save Successful", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showResult() {
        String assetName = investedAssetField.getText().trim();
        InvestedAsset originalInvestment = null;
        double buyingPrice = 0.0;
        double quantity = 0.0;

        if (!assetName.isEmpty()) {
            originalInvestment = findInvestedAsset(assetName);
            if (originalInvestment != null) {
                buyingPrice = originalInvestment.buyingPrice();
                quantity = originalInvestment.quantity();
            } else {
                // If asset name is provided but not found in portfolio, try to use investedAmountField as buying price
                try {
                    buyingPrice = Double.parseDouble(investedAmountField.getText().trim());
                    quantity = 1.0; // Assume quantity of 1 if only amount is given for a non-portfolio asset
                    if (buyingPrice <= 0) throw new NumberFormatException();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Asset 	'" + assetName + "' not found in your portfolio. Please enter a valid invested asset name or a positive invested amount.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    investedAssetField.requestFocus();
                    return;
                }
            }
        } else {
            // If no asset name, investedAmountField must be a valid buying price
            try {
                buyingPrice = Double.parseDouble(investedAmountField.getText().trim());
                quantity = 1.0; // Assume quantity of 1
                if (buyingPrice <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter an invested asset name or a positive invested amount.", "Input Error", JOptionPane.ERROR_MESSAGE);
                investedAmountField.requestFocus();
                return;
            }
        }

        List<Double> expenses = new ArrayList<>();
        try {
            expenses.add(parseDouble(expenseField1));
            expenses.add(parseDouble(expenseField2));
            expenses.add(parseDouble(expenseField3));
            expenses.add(parseDouble(expenseField4));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for expenses.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double totalExpenses = expenses.stream().mapToDouble(Double::doubleValue).sum();

        double currentPrice = 0.0;
        if (originalInvestment != null) {
            String assetType = getAssetType(originalInvestment.name());
            if (assetType != null) {
                Map<String, Object> analysisResults = null;
                switch (assetType) {
                    case "commodity":
                        analysisResults = DataManager.analyzeCommodity(originalInvestment.name(), "1 Day");
                        break;
                    case "currency":
                        analysisResults = DataManager.analyzeCurrency(originalInvestment.name(), "1 Day");
                        break;
                    case "index":
                        analysisResults = DataManager.analyzeIndex(originalInvestment.name(), "1 Day");
                        break;
                }

                if (analysisResults != null && !analysisResults.containsKey("error")) {
                    @SuppressWarnings("unchecked")
                    List<Double> graphData = (List<Double>) analysisResults.getOrDefault("graphData", new ArrayList<>());
                    if (!graphData.isEmpty()) {
                        currentPrice = graphData.get(graphData.size() - 1); // Latest price
                    }
                }
            }
        } else {
            // If no original investment found (i.e., user only entered an amount), assume current price is same as buying price
            currentPrice = buyingPrice; 
        }

        // If currentPrice is still 0 (e.g., asset not found or data not available), use buyingPrice as fallback
        if (currentPrice == 0.0) {
            currentPrice = buyingPrice;
        }

        double originalCostBasis = buyingPrice * quantity;
        double currentValue = currentPrice * quantity;
        double profitLossUSD = currentValue - originalCostBasis - totalExpenses;

        System.out.printf("Calculation: Asset=%s, Qty=%.2f, BuyPrice=%.2f, CurrPrice=%.2f, CostBasis=%.2f, CurrValue=%.2f, Expenses=%.2f, P/L=%.2f%n",
                assetName.isEmpty() ? "N/A" : assetName, quantity, buyingPrice, currentPrice, originalCostBasis, currentValue, totalExpenses, profitLossUSD);

        ProfitLossResultDialog resultDialog = new ProfitLossResultDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                assetName.isEmpty() ? "Manual Entry" : assetName,
                originalCostBasis,
                expenses,
                profitLossUSD
        );
        resultDialog.setVisible(true);
    }

    private InvestedAsset findInvestedAsset(String name) {
        List<InvestedAsset> assets = DataManager.getInvestedAssets();
        for (InvestedAsset asset : assets) {
            if (asset.name().equalsIgnoreCase(name)) {
                return asset;
            }
        }
        return null;
    }

    private String getAssetType(String assetName) {
        if (java.util.Arrays.asList(DataManager.getAvailableCommodityNames()).contains(assetName.toLowerCase())) {
            return "commodity";
        } else if (java.util.Arrays.asList(DataManager.getAvailableCurrencyPairs()).contains(assetName.toLowerCase())) {
            return "currency";
        } else if (java.util.Arrays.asList(DataManager.getAvailableIndexNames()).contains(assetName.toLowerCase())) {
            return "index";
        }
        return null;
    }

    private double parseDouble(JTextField field) throws NumberFormatException {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            return 0.0;
        }
        return Double.parseDouble(text);
    }
}


